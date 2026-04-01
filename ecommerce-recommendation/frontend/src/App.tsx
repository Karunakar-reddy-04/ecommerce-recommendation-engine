import React, { useState } from 'react';
import ShopPage from './pages/ShopPage';
import './App.css';

const USER_ID = 'demo-user-' + Math.random().toString(36).slice(2, 8);

const App: React.FC = () => {
  return (
    <div className="app">
      <header className="app-header">
        <div className="header-inner">
          <div className="logo">🛒 <span>ShopSmart</span></div>
          <p className="tagline">Powered by LLM-driven recommendations</p>
          <div className="header-badges">
            <span className="badge">⚡ Real-time</span>
            <span className="badge">🧠 LLM Embeddings</span>
            <span className="badge">📡 Kafka Events</span>
          </div>
        </div>
      </header>
      <main>
        <ShopPage userId={USER_ID} />
      </main>
    </div>
  );
};

export default App;
