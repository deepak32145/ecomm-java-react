import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { toast } from 'react-toastify';
import api from '../services/api';

export default function ProductPage() {
  const { id } = useParams();
  const [isWishlisted, setIsWishlisted] = useState(false);

  const { data: product, isLoading, isError } = useQuery(
    ['product', id],
    async () => {
      const response = await api.get(`/products/${id}`);
      return response.data;
    },
    {
      enabled: Boolean(id),
      onSuccess: () => {
        if (id) {
          api.post('/users/me/recently-viewed', null, { params: { productId: id } }).catch(() => {});
        }
      },
    }
  );

  useEffect(() => {
    const checkWishlist = async () => {
      if (!id) return;
      try {
        const response = await api.get('/users/me');
        setIsWishlisted(response.data.wishlistProductIds?.includes(id));
      } catch {
        setIsWishlisted(false);
      }
    };
    checkWishlist();
  }, [id]);

  if (isLoading) {
    return <p>Loading product…</p>;
  }

  if (isError || !product) {
    return <p>Product not found.</p>;
  }

  const toggleWishlist = async () => {
    try {
      if (isWishlisted) {
        await api.delete('/users/me/wishlist', { params: { productId: id } });
      } else {
        await api.post('/users/me/wishlist', null, { params: { productId: id } });
      }
      setIsWishlisted(!isWishlisted);
      toast.success(isWishlisted ? 'Removed from wishlist' : 'Added to wishlist');
    } catch {
      toast.error('Unable to update wishlist');
    }
  };

  return (
    <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 24 }}>
      <div>
        <img
          src={product.imageUrls?.[0] || 'https://via.placeholder.com/450'}
          alt={product.name}
          style={{ width: '100%', borderRadius: 12 }}
        />
      </div>
      <div>
        <h1>{product.name}</h1>
        <p style={{ color: '#555', marginBottom: 16 }}>{product.brand}</p>
        <div style={{ display: 'flex', gap: 12, alignItems: 'baseline' }}>
          <h2>₹{product.price?.toFixed(2)}</h2>
          <span style={{ textDecoration: 'line-through', color: '#888' }}>₹{product.mrp?.toFixed(2)}</span>
          {product.discountPercent ? <span style={{ color: '#d32f2f' }}>{product.discountPercent}% off</span> : null}
        </div>
        <p style={{ marginTop: 16 }}>{product.description}</p>

        <div style={{ marginTop: 24, display: 'flex', gap: 12, alignItems: 'center' }}>
          <button
            style={{
              padding: '12px 20px',
              background: '#111',
              color: 'white',
              border: 'none',
              borderRadius: 8,
              cursor: 'pointer',
            }}
            onClick={async () => {
              await api.post('/cart/items', null, { params: { productId: id, quantity: 1 } });
              toast.success('Added to cart');
            }}
          >
            Add to Cart
          </button>
          <button
            style={{
              padding: '12px 20px',
              background: isWishlisted ? '#d32f2f' : '#4a90e2',
              color: 'white',
              border: 'none',
              borderRadius: 8,
              cursor: 'pointer',
            }}
            onClick={toggleWishlist}
          >
            {isWishlisted ? 'Remove from wishlist' : 'Add to wishlist'}
          </button>
        </div>
      </div>
    </div>
  );
}
