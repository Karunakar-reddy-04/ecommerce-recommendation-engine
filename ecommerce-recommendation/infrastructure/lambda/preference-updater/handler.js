/**
 * AWS Lambda Function: User Preference Updater
 *
 * Triggered by: Amazon MSK (Managed Kafka) - user-behavior-events topic
 * Purpose: Processes user behavior events and updates preference profiles
 * in the database, which are then used for LLM embedding generation.
 *
 * Deploy: zip -r function.zip . && aws lambda update-function-code \
 *   --function-name preference-updater --zip-file fileb://function.zip
 */

const { Pool } = require('pg');
const OpenAI = require('openai');

const db = new Pool({ connectionString: process.env.DATABASE_URL });
const openai = new OpenAI({ apiKey: process.env.OPENAI_API_KEY });

exports.handler = async (event) => {
  console.log(`Processing ${event.records?.['user-behavior-events']?.length || 0} Kafka records`);

  const records = event.records?.['user-behavior-events'] || [];
  const results = { processed: 0, failed: 0, errors: [] };

  for (const record of records) {
    try {
      const behaviorEvent = JSON.parse(
        Buffer.from(record.value, 'base64').toString('utf-8')
      );

      await processEvent(behaviorEvent);
      results.processed++;
    } catch (err) {
      results.failed++;
      results.errors.push(err.message);
      console.error('Failed to process record:', err);
    }
  }

  console.log(`Results: ${results.processed} processed, ${results.failed} failed`);
  return results;
};

async function processEvent(event) {
  const { userId, eventType, productId, searchQuery, dwellTimeMs } = event;

  // Log the raw event
  await db.query(
    `INSERT INTO behavior_events (user_id, event_type, product_id, search_query, dwell_time_ms)
     VALUES ($1, $2, $3, $4, $5)`,
    [userId, eventType, productId, searchQuery, dwellTimeMs]
  );

  // Get product category for preference update
  let productCategory = null;
  if (productId) {
    const result = await db.query('SELECT category FROM products WHERE id = $1', [productId]);
    productCategory = result.rows[0]?.category;
  }

  // Update user preference profile based on event type
  switch (eventType) {
    case 'VIEW':
      if (productCategory) {
        await db.query(
          `INSERT INTO user_preferences (user_id, viewed_categories, viewed_product_ids)
           VALUES ($1, ARRAY[$2], ARRAY[$3])
           ON CONFLICT (user_id) DO UPDATE SET
             viewed_categories = array_append(
               CASE WHEN $2 = ANY(user_preferences.viewed_categories)
                 THEN user_preferences.viewed_categories
                 ELSE user_preferences.viewed_categories END, $2),
             viewed_product_ids = array_append(user_preferences.viewed_product_ids, $3),
             updated_at = NOW()`,
          [userId, productCategory, productId]
        );
      }
      break;

    case 'CART_ADD':
      if (productCategory) {
        await db.query(
          `INSERT INTO user_preferences (user_id, cart_categories)
           VALUES ($1, ARRAY[$2])
           ON CONFLICT (user_id) DO UPDATE SET
             cart_categories = array_append(user_preferences.cart_categories, $2),
             updated_at = NOW()`,
          [userId, productCategory]
        );
      }
      break;

    case 'SEARCH':
      if (searchQuery) {
        await db.query(
          `INSERT INTO user_preferences (user_id, search_queries)
           VALUES ($1, ARRAY[$2])
           ON CONFLICT (user_id) DO UPDATE SET
             search_queries = array_append(user_preferences.search_queries, $2),
             updated_at = NOW()`,
          [userId, searchQuery]
        );
      }
      break;

    case 'PURCHASE':
      if (productId) {
        await db.query(
          `INSERT INTO user_preferences (user_id, purchased_product_ids)
           VALUES ($1, ARRAY[$2])
           ON CONFLICT (user_id) DO UPDATE SET
             purchased_product_ids = array_append(user_preferences.purchased_product_ids, $2),
             updated_at = NOW()`,
          [userId, productId]
        );
      }
      break;
  }

  // After significant events (cart add, purchase), regenerate preference embedding
  if (['CART_ADD', 'PURCHASE', 'SEARCH'].includes(eventType)) {
    await updatePreferenceEmbedding(userId);
  }
}

async function updatePreferenceEmbedding(userId) {
  const result = await db.query(
    'SELECT viewed_categories, cart_categories, search_queries FROM user_preferences WHERE user_id = $1',
    [userId]
  );

  if (!result.rows.length) return;

  const pref = result.rows[0];
  const preferenceText = buildPreferenceText(pref);

  // Generate new embedding via OpenAI
  const response = await openai.embeddings.create({
    model: 'text-embedding-ada-002',
    input: preferenceText
  });

  const embedding = response.data[0].embedding;
  const embeddingStr = `[${embedding.join(',')}]`;

  await db.query(
    'UPDATE user_preferences SET preference_embedding = $1::vector, updated_at = NOW() WHERE user_id = $2',
    [embeddingStr, userId]
  );

  console.log(`Updated preference embedding for user: ${userId}`);
}

function buildPreferenceText(pref) {
  const parts = [];
  if (pref.viewed_categories?.length)
    parts.push(`Interested in: ${pref.viewed_categories.slice(-10).join(', ')}`);
  if (pref.cart_categories?.length)
    parts.push(`Added to cart from: ${pref.cart_categories.slice(-5).join(', ')}`);
  if (pref.search_queries?.length)
    parts.push(`Searched for: ${pref.search_queries.slice(-5).join(', ')}`);
  return parts.join('. ') || 'General shopper';
}
