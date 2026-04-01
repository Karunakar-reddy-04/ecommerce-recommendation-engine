import React from 'react';

interface Product {
  id: string;
  name: string;
  description: string;
  category: string;
  price: number;
  imageUrl: string;
}

interface Props {
  products: Product[];
  onView: (id: string) => void;
  onCartAdd: (id: string) => void;
}

const ProductCatalog: React.FC<Props> = ({ products, onView, onCartAdd }) => {
  return (
    <div className="product-grid">
      {products.map(product => (
        <div
          key={product.id}
          className="product-card"
          onMouseEnter={() => onView(product.id)}
        >
          <img src={product.imageUrl} alt={product.name} className="product-img" />
          <div className="product-info">
            <span className="product-category">{product.category}</span>
            <h3 className="product-name">{product.name}</h3>
            <p className="product-desc">{product.description.slice(0, 80)}...</p>
            <div className="product-footer">
              <span className="product-price">${product.price.toFixed(2)}</span>
              <button
                className="add-cart-btn"
                onClick={() => onCartAdd(product.id)}
              >
                + Add to Cart
              </button>
            </div>
          </div>
        </div>
      ))}
    </div>
  );
};

export default ProductCatalog;
