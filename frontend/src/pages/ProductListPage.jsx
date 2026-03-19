import { useMemo, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import api from '../services/api';
import ProductCard from '../components/ProductCard';

export default function ProductListPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [query, setQuery] = useState(searchParams.get('q') || '');

  const filters = useMemo(() => ({
    q: searchParams.get('q') || undefined,
    category: searchParams.get('category') || undefined,
    brand: searchParams.get('brand') || undefined,
    sort: searchParams.get('sort') || undefined,
  }), [searchParams]);

  const { data: products = [], isLoading, isError } = useQuery(
    ['products', filters],
    async () => {
      const response = await api.get('/products/search', {
        params: {
          ...filters,
        },
      });
      return response.data;
    },
    {
      keepPreviousData: true,
      enabled: true,
    }
  );

  const applySearch = (ev) => {
    ev.preventDefault();
    setSearchParams((prev) => {
      const next = new URLSearchParams(prev.toString());
      if (query) {
        next.set('q', query);
      } else {
        next.delete('q');
      }
      return next;
    });
  };

  return (
    <div>
      <h1>Shop</h1>
      <form onSubmit={applySearch} style={{ display: 'flex', gap: 8, marginBottom: 16 }}>
        <input
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Search products..."
          style={{ flex: 1, padding: 8, borderRadius: 8, border: '1px solid #ddd' }}
        />
        <button type="submit" style={{ padding: '8px 16px' }}>
          Search
        </button>
      </form>

      {isLoading && <p>Loading products…</p>}
      {isError && <p>Unable to load products. Try again later.</p>}

      <div
        style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fill,minmax(220px,1fr))',
          gap: 16,
          marginTop: 16,
        }}
      >
        {products.map((product) => (
          <ProductCard key={product.id} product={product} />
        ))}
      </div>
    </div>
  );
}
