import { useEffect, useState } from 'react';
import { checkBackendHealth } from './services/apiClient';

function App() {
  const [health, setHealth] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    checkBackendHealth()
      .then((data) => setHealth(data))
      .catch((err) => setError(err.message));
  }, []);

  return (
    <main className="welcome-container">
      <h1>DecorLoop</h1>
      <p>DIY Home Celebration Decoration Rental Marketplace</p>

      <div style={{ marginTop: '1.5rem', fontSize: '0.95rem' }}>
        {health && (
          <span style={{ color: '#15803d', fontWeight: 600 }}>
            ● Backend Connected: {health.service} ({health.status})
          </span>
        )}
        {error && (
          <span style={{ color: '#b91c1c', fontWeight: 600 }}>
            ● Backend Offline: {error}
          </span>
        )}
      </div>
    </main>
  );
}

export default App;