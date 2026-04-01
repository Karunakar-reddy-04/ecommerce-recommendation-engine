import React, { useState, useEffect } from 'react';
import axios from 'axios';
import ProductCatalog from '../components/ProductCatalog';
import RecommendationPanel from '../components/RecommendationPanel';

interface Product {
  id: string;
  name: string;
  description: string;
  category: string;
  price: number;
  imageUrl: string;
  tags: string[];
}

interface Recommendation {
  productId: string;
  name: string;
  price: number;
  imageUrl: string;
  category: string;
  similarityScore: number;
  reasoning: string;
}

interface ShopPageProps {
  userId: string;
}

const ShopPage: React.FC<ShopPageProps> = ({ userId }) => {
  const [products, setProducts] = useState<Product[]>([]);
  const [recommendations, setRecommendations] = useState<Recommendation[]>([]);
  const [loading, setLoading] = useState(true);
  const [recsLoading, setRecsLoading] = useState(false);

  useEffect(() => {
    fetchProducts();
    fetchRecommendations();
  }, []);

  const fetchProducts = async () => {
    try {
      const { data } = await axios.get('/api/products');
      setProducts(data.products || []);
    } catch (err) {
      console.error('Failed to fetch products:', err);
    } finally {
      setLoading(false);
    }
  };

  const fetchRecommendations = async () => {
    setRecsLoading(true);
    try {
      const { data } = await axios.get(`/api/recommendations/${userId}?limit=6`);
      setRecommendations(data.recommendations || []);
    } catch (err) {
      console.error('Failed to fetch recommendations:', err);
    } finally {
      setRecsLoading(false);
    }
  };

  const trackEvent = async (eventType: string, productId: string, extra?: object) => {
    try {
      await axios.post('/api/events/track', {
        userId,
        eventType,
        productId,
        dwellTimeMs: Math.floor(Math.random() * 5000) + 1000,
        ...extra
      });
      // Refresh recommendations after significant events
      if (['CART_ADD', 'SEARCH'].includes(eventType)) {
        setTimeout(fetchRecommendations, 2000);
      }
    } catch (err) {
      console.error('Failed to track event:', err);
    }
  };

  return (
    <div className="shop-layout">
      <div className="catalog-section">
        <h2 className="section-title">Product Catalog</h2>
        {loading ? (
          <div className="loading">Loading products...</div>
        ) : (
          <ProductCatalog
            products={products}
            onView={(id) => trackEvent('VIEW', id)}
            onCartAdd={(id) => trackEvent('CART_ADD', id)}
          />
        )}
      </div>
      <div className="recommendations-section">
        <RecommendationPanel
          recommendations={recommendations}
          isLoading={recsLoading}
          onRefresh={fetchRecommendations}
          onCartAdd={(id) => trackEvent('CART_ADD', id)}
        />
      </div>
    </div>
  );
};

export default ShopPage;
