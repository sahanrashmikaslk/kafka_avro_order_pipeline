import { useCallback, useEffect, useMemo, useState } from 'react';
import './App.css';

const producerBaseUrl = import.meta.env.VITE_PRODUCER_URL ?? 'http://localhost:8081';
const consumerBaseUrl = import.meta.env.VITE_CONSUMER_URL ?? 'http://localhost:8082';

const initialOrder = {
  orderId: '',
  product: '',
  price: '',
};

function App() {
  const [order, setOrder] = useState(initialOrder);
  const [recentOrders, setRecentOrders] = useState([]);
  const [stats, setStats] = useState(null);
  const [dlqEntries, setDlqEntries] = useState([]);
  const [status, setStatus] = useState('');
  const [loading, setLoading] = useState(false);

  const producerApi = useMemo(() => `${producerBaseUrl}/api/orders`, []);
  const consumerApi = useMemo(() => `${consumerBaseUrl}/api`, []);

  const fetchJson = useCallback(async (url) => {
    const response = await fetch(url);
    if (!response.ok) {
      throw new Error(`Failed to fetch ${url}: ${response.status}`);
    }
    return response.json();
  }, []);

  const loadDashboardData = useCallback(async () => {
    try {
      const [recent, statsData, dlq] = await Promise.all([
        fetchJson(`${producerApi}/recent`),
        fetchJson(`${consumerApi}/stats`),
        fetchJson(`${consumerApi}/dlq`),
      ]);
      setRecentOrders(recent ?? []);
      setStats(statsData);
      setDlqEntries(dlq ?? []);
    } catch (error) {
      console.error(error);
      setStatus('Unable to load dashboard data. Ensure services are running.');
    }
  }, [consumerApi, fetchJson, producerApi]);

  useEffect(() => {
    loadDashboardData();
    const interval = setInterval(loadDashboardData, 5000);
    return () => clearInterval(interval);
  }, [loadDashboardData]);

  const handleChange = (event) => {
    const { name, value } = event.target;
    setOrder((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setLoading(true);
    setStatus('');
    try {
      const response = await fetch(producerApi, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ...order,
          price: parseFloat(order.price),
        }),
      });
      if (!response.ok) {
        throw new Error('Failed to send order');
      }
      setOrder(initialOrder);
      setStatus('Order sent successfully!');
      await loadDashboardData();
    } catch (error) {
      console.error(error);
      setStatus('Failed to send order. Check backend services.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="app-shell">
      <header>
        <h1>Kafka Avro Order Pipeline</h1>
        <p>Send demo orders, monitor stats, and inspect the DLQ.</p>
      </header>

      <section className="panel">
        <h2>Create Order</h2>
        <form onSubmit={handleSubmit} className="order-form">
          <label>
            Order ID
            <input
              type="text"
              name="orderId"
              value={order.orderId}
              onChange={handleChange}
              required
            />
          </label>
          <label>
            Product
            <input
              type="text"
              name="product"
              value={order.product}
              onChange={handleChange}
              required
            />
          </label>
          <label>
            Price
            <input
              type="number"
              step="0.01"
              name="price"
              value={order.price}
              onChange={handleChange}
              required
            />
          </label>
          <button type="submit" disabled={loading}>
            {loading ? 'Sending…' : 'Send Order'}
          </button>
        </form>
        {status && <p className="status">{status}</p>}
      </section>

      <section className="panel">
        <h2>Producer – Recent Orders</h2>
        {recentOrders.length === 0 ? (
          <p>No orders sent yet.</p>
        ) : (
          <ul className="orders-list">
            {recentOrders.map((item) => (
              <li key={item.orderId}>
                <span className="order-id">{item.orderId}</span>
                <span>{item.product}</span>
                <span>${item.price?.toFixed?.(2) ?? item.price}</span>
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className="panel stats-panel">
        <div>
          <h2>Consumer Stats</h2>
          {stats ? (
            <ul className="stats">
              <li>
                <strong>Processed:</strong> {stats.processedCount}
              </li>
              <li>
                <strong>Total Price:</strong> ${stats.totalPrice.toFixed(2)}
              </li>
              <li>
                <strong>Average Price:</strong> ${stats.averagePrice.toFixed(2)}
              </li>
              <li>
                <strong>DLQ Count:</strong> {stats.dlqCount}
              </li>
            </ul>
          ) : (
            <p>Stats unavailable.</p>
          )}
        </div>

        <div>
          <h2>Dead Letter Queue</h2>
          {dlqEntries.length === 0 ? (
            <p>No DLQ entries.</p>
          ) : (
            <ul className="dlq-list">
              {dlqEntries.map((item) => (
                <li key={`${item.orderId}-${item.timestamp}`}>
                  <div>
                    <span className="order-id">{item.orderId}</span> {item.product} (${item.price.toFixed(2)})
                  </div>
                  <div className="dlq-meta">
                    <span>{new Date(item.timestamp).toLocaleTimeString()}</span>
                    <span>{item.reason}</span>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </div>
      </section>
    </div>
  );
}

export default App;
