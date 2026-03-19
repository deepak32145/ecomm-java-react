import { useQuery } from '@tanstack/react-query';
import api from '../services/api';
import ProductCard from '../components/ProductCard';

export default function WishlistPage() {
  const { data: products = [], isLoading, isError } = useQuery(['wishlist'], async () => {
    const response = await api.get('/users/me/wishlist');
    return response.data;
  });

  if (isLoading) return <p>Loading wishlist…</p>;
  if (isError) return <p>Unable to load wishlist. Please sign in.</p>;

  return (
    <div>
      <h1>Wishlist</h1>
      {products.length === 0 ? (
        <p>Your wishlist is empty.</p>
      ) : (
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
      )}
    </div>
  );
}
