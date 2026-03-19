import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import ProductCard from '../components/ProductCard';

export default function HomePage() {
  const [feed, setFeed] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    api
      .get('/home')
      .then((res) => setFeed(res.data))
      .catch(() => setError('Unable to load home feed'));
  }, []);

  if (error) {
    return <p>{error}</p>;
  }

  if (!feed) {
    return <p>Loading home feed…</p>;
  }

  return (
    <div>
      <header style={{ padding: '2rem 0' }}>
        <h1>Welcome to Myntra Clone</h1>
        <p>Shop the latest fashion across categories, personalised for you.</p>
        <Link to="/products" style={{ fontWeight: 600 }}>
          Start Shopping
        </Link>
      </header>

      <Section title="Trending now">
        {feed.trending.map((product) => (
          <ProductCard key={product.id} product={product} />
        ))}
      </Section>

      <Section title="New arrivals">
        {feed.newArrivals.map((product) => (
          <ProductCard key={product.id} product={product} />
        ))}
      </Section>

      {feed.recentlyViewed?.length ? (
        <Section title="Recently viewed">
          {feed.recentlyViewed.map((product) => (
            <ProductCard key={product.id} product={product} />
          ))}
        </Section>
      ) : null}

      <Section title="Recommended for you">
        {feed.recommended.map((product) => (
          <ProductCard key={product.id} product={product} />
        ))}
      </Section>
    </div>
  );
}

function Section({ title, children }) {
  return (
    <section style={{ marginTop: '2rem' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h2>{title}</h2>
        <Link to="/products" style={{ fontSize: '0.9rem' }}>
          View all
        </Link>
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill,minmax(220px,1fr))', gap: 16, marginTop: 12 }}>
        {children}
      </div>
    </section>
  );
}
