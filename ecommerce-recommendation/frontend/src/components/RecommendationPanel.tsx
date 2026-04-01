import React from 'react';

interface Recommendation {
  productId: string;
  name: string;
  price: number;
  imageUrl: string;
  category: string;
  similarityScore: number;
  reasoning: string;
}

interface Props {
  recommendations: Recommendation[];
  isLoading: boolean;
  onRefresh: () => void;
  onCartAdd: (id: string) => void;
}

const RecommendationPanel: React.FC<Props> = ({ recommendations, isLoading, onRefresh, onCartAdd }) => {
  return (
    <div className="rec-panel">
      <div className="rec-header">
        <div>
          <h2 className="section-title">🤖 Recommended For You</h2>
          <p className="rec-subtitle">Updates as you browse • Powered by LLM embeddings</p>
        </div>
        <button onClick={onRefresh} className="refresh-btn" disabled={isLoading}>
          {isLoading ? '...' : '↻ Refresh'}
        </button>
      </div>

      {isLoading ? (
        <div className="rec-loading">
          <div className="spinner" />
          <p>Generating personalized recommendations...</p>
        </div>
      ) : recommendations.length === 0 ? (
        <div className="rec-empty">
          <p>Browse products to get personalized recommendations!</p>
          <p className="rec-empty-hint">We analyze your behavior in real-time using Kafka and LLM embeddings.</p>
        </div>
      ) : (
        <div className="rec-list">
          {recommendations.map((rec, i) => (
            <div key={rec.productId} className="rec-card">
              <div className="rec-rank">#{i + 1}</div>
              <img src={rec.imageUrl} alt={rec.name} className="rec-img" />
              <div className="rec-info">
                <span className="rec-category">{rec.category}</span>
                <h4 className="rec-name">{rec.name}</h4>
                <p className="rec-reasoning">💡 {rec.reasoning}</p>
                <div className="rec-footer">
                  <span className="rec-price">${rec.price.toFixed(2)}</span>
                  <span className="rec-score">Match: {(rec.similarityScore * 100).toFixed(0)}%</span>
                  <button className="rec-cart-btn" onClick={() => onCartAdd(rec.productId)}>
                    Add to Cart
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      <div className="rec-tech-note">
        <p>⚡ How it works: Your browsing events are streamed via <strong>Kafka</strong> → processed by <strong>AWS Lambda</strong> → converted to <strong>LLM embeddings</strong> → matched against product catalog via <strong>vector similarity search</strong></p>
      </div>
    </div>
  );
};

export default RecommendationPanel;
