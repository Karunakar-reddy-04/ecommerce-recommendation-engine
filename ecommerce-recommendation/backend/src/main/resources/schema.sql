-- Enable extensions
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Products table
CREATE TABLE products (
  id VARCHAR(50) PRIMARY KEY,
  name VARCHAR(500) NOT NULL,
  description TEXT,
  category VARCHAR(100),
  price DECIMAL(10,2),
  image_url VARCHAR(500),
  tags TEXT[],
  embedding vector(1536),
  created_at TIMESTAMP DEFAULT NOW()
);

-- Index for fast vector similarity search
CREATE INDEX ON products USING ivfflat (embedding vector_cosine_ops) WITH (lists = 100);
CREATE INDEX idx_products_category ON products(category);

-- User preference profiles
CREATE TABLE user_preferences (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id VARCHAR(100) UNIQUE NOT NULL,
  viewed_categories TEXT[] DEFAULT '{}',
  cart_categories TEXT[] DEFAULT '{}',
  search_queries TEXT[] DEFAULT '{}',
  viewed_product_ids TEXT[] DEFAULT '{}',
  purchased_product_ids TEXT[] DEFAULT '{}',
  price_range_min DECIMAL(10,2),
  price_range_max DECIMAL(10,2),
  preference_embedding vector(1536),
  updated_at TIMESTAMP DEFAULT NOW(),
  created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_user_preferences_user ON user_preferences(user_id);

-- User behavior events log
CREATE TABLE behavior_events (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id VARCHAR(100) NOT NULL,
  event_type VARCHAR(50) NOT NULL,
  product_id VARCHAR(50) REFERENCES products(id),
  search_query VARCHAR(500),
  dwell_time_ms INTEGER,
  metadata JSONB,
  created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_behavior_events_user ON behavior_events(user_id);
CREATE INDEX idx_behavior_events_created ON behavior_events(created_at DESC);

-- Seed product catalog
INSERT INTO products (id, name, description, category, price, image_url, tags) VALUES
('prod-001', 'Ergonomic Office Chair', 'Premium lumbar support chair with adjustable armrests and breathable mesh back. Designed for all-day comfort and posture support.', 'Office Furniture', 299.99, 'https://placehold.co/400x300?text=Ergonomic+Chair', ARRAY['ergonomic', 'office', 'chair', 'lumbar support', 'posture']),
('prod-002', 'Standing Desk Converter', 'Sit-stand desk converter with smooth height adjustment. Fits on existing desks, holds dual monitors.', 'Office Furniture', 449.00, 'https://placehold.co/400x300?text=Standing+Desk', ARRAY['standing desk', 'ergonomic', 'office', 'productivity', 'health']),
('prod-003', 'Lumbar Support Cushion', 'Memory foam lumbar support cushion for office chairs and car seats. Reduces lower back pain.', 'Office Accessories', 49.99, 'https://placehold.co/400x300?text=Lumbar+Cushion', ARRAY['lumbar', 'back pain', 'cushion', 'ergonomic', 'comfort']),
('prod-004', 'Monitor Arm Dual Mount', 'Heavy-duty dual monitor arm with full articulation. Clamp mount, holds monitors up to 32 inches.', 'Office Accessories', 89.99, 'https://placehold.co/400x300?text=Monitor+Arm', ARRAY['monitor arm', 'dual monitor', 'desk setup', 'ergonomic', 'office']),
('prod-005', '4K Gaming Monitor 27"', 'ASUS 27-inch 4K IPS gaming monitor with 144Hz refresh rate and 1ms response time. HDR600.', 'Electronics', 599.00, 'https://placehold.co/400x300?text=Gaming+Monitor', ARRAY['gaming', 'monitor', '4K', 'high refresh', 'HDR']),
('prod-006', 'Mechanical Gaming Keyboard', 'RGB mechanical keyboard with Cherry MX switches. N-key rollover, detachable USB-C cable.', 'Electronics', 149.99, 'https://placehold.co/400x300?text=Keyboard', ARRAY['gaming', 'keyboard', 'mechanical', 'RGB', 'cherry mx']),
('prod-007', 'Noise Cancelling Headphones', 'Sony WH-1000XM5 wireless headphones with industry-leading ANC and 30hr battery life.', 'Electronics', 349.99, 'https://placehold.co/400x300?text=Headphones', ARRAY['headphones', 'noise cancelling', 'wireless', 'sony', 'music']),
('prod-008', 'USB-C Hub 10-in-1', 'Compact USB-C hub with 4K HDMI, 100W PD, SD card, 3x USB-A, Ethernet and audio jack.', 'Electronics', 59.99, 'https://placehold.co/400x300?text=USB+Hub', ARRAY['usb hub', 'usb-c', 'laptop accessories', 'connectivity', 'HDMI']),
('prod-009', 'Laptop Stand Adjustable', 'Aluminum adjustable laptop stand with cooling ventilation. Compatible with 10-17 inch laptops.', 'Office Accessories', 39.99, 'https://placehold.co/400x300?text=Laptop+Stand', ARRAY['laptop stand', 'ergonomic', 'aluminum', 'portable', 'office']),
('prod-010', 'Wireless Charging Pad', 'Qi-certified 15W fast wireless charging pad compatible with all Qi-enabled devices.', 'Electronics', 29.99, 'https://placehold.co/400x300?text=Wireless+Charger', ARRAY['wireless charging', 'qi', 'charger', 'desk accessories', 'fast charge']),
('prod-011', 'Blue Light Glasses', 'Anti-blue light blocking glasses for screen time protection. Reduces eye strain and improves sleep.', 'Health & Wellness', 34.99, 'https://placehold.co/400x300?text=Blue+Light+Glasses', ARRAY['blue light', 'glasses', 'eye strain', 'health', 'computer glasses']),
('prod-012', 'Desk Cable Management Kit', 'Complete cable management kit with cable box, clips, and velcro ties. Keeps desk clean and organized.', 'Office Accessories', 24.99, 'https://placehold.co/400x300?text=Cable+Management', ARRAY['cable management', 'desk organization', 'office', 'clean setup', 'cables']),
('prod-013', 'Ergonomic Vertical Mouse', 'Vertical ergonomic mouse that reduces wrist strain. 6 programmable buttons, wireless 2.4GHz.', 'Office Accessories', 44.99, 'https://placehold.co/400x300?text=Vertical+Mouse', ARRAY['ergonomic mouse', 'vertical mouse', 'wrist pain', 'wireless', 'office']),
('prod-014', 'Desk Lamp with USB Charging', 'LED desk lamp with adjustable color temperature, brightness, and built-in USB-A charging port.', 'Office Accessories', 54.99, 'https://placehold.co/400x300?text=Desk+Lamp', ARRAY['desk lamp', 'LED', 'USB charging', 'office lighting', 'adjustable']),
('prod-015', 'Foam Roller Muscle Recovery', 'High-density foam roller for muscle recovery, myofascial release and stretching.', 'Health & Wellness', 29.99, 'https://placehold.co/400x300?text=Foam+Roller', ARRAY['foam roller', 'recovery', 'muscle', 'health', 'stretching', 'fitness']);
