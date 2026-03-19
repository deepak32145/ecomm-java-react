import { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import api from '../services/api';

export default function CartPage() {
  const queryClient = useQueryClient();

  const { data: cart, isLoading, isError } = useQuery(['cart'], async () => {
    const response = await api.get('/cart');
    return response.data;
  });

  const updateQty = async (productId, quantity) => {
    await api.put('/cart/items', null, { params: { productId, quantity } });
    queryClient.invalidateQueries(['cart']);
  };

  const removeItem = async (productId) => {
    await api.delete('/cart/items', { params: { productId } });
    queryClient.invalidateQueries(['cart']);
  };

  const checkout = async () => {
    await api.post('/orders');
    queryClient.invalidateQueries(['cart']);
    alert('Order placed!');
  };

  if (isLoading) {
    return <p>Loading cart…</p>;
  }

  if (isError) {
    return (
      <div>
        <h1>Your Cart</h1>
        <p>Unable to load cart. Sign in or use guest checkout.</p>
        <GuestCheckoutForm />
      </div>
    );
  }

  return (
    <div>
      <h1>Your Cart</h1>
      {cart?.items?.length === 0 ? (
        <p>Your cart is empty. Start shopping to add items.</p>
      ) : (
        <div>
          {cart.items.map((item) => (
            <div
              key={item.productId}
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                padding: 12,
                background: 'white',
                marginBottom: 12,
                borderRadius: 10,
              }}
            >
              <div>
                <p style={{ margin: 0, fontWeight: 600 }}>{item.productId}</p>
                <p style={{ margin: 0, color: '#555' }}>Quantity: {item.quantity}</p>
              </div>
              <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
                <button onClick={() => updateQty(item.productId, item.quantity - 1)}>-</button>
                <span>{item.quantity}</span>
                <button onClick={() => updateQty(item.productId, item.quantity + 1)}>+</button>
                <button onClick={() => removeItem(item.productId)}>Remove</button>
              </div>
            </div>
          ))}

          <div style={{ marginTop: 16, padding: 16, background: 'white', borderRadius: 10 }}>
            <p>Subtotal: ₹{cart.subtotal?.toFixed(2)}</p>
            <p>Total: ₹{cart.total?.toFixed(2)}</p>
            <button
              onClick={checkout}
              style={{
                padding: '12px 20px',
                background: '#111',
                color: 'white',
                border: 'none',
                borderRadius: 8,
                cursor: 'pointer',
                marginTop: 12,
              }}
            >
              Place Order
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

function GuestCheckoutForm() {
  const [email, setEmail] = useState('');
  const [name, setName] = useState('');
  const [itemText, setItemText] = useState('');
  const [loading, setLoading] = useState(false);

  const checkout = async () => {
    try {
      setLoading(true);
      const items = itemText
        .split('\n')
        .map((line) => line.trim())
        .filter(Boolean)
        .map((line) => {
          const [productId, qty] = line.split(',').map((v) => v.trim());
          return { productId, quantity: parseInt(qty, 10) || 1, price: 0, mrp: 0 };
        });

      await api.post('/orders/guest', {
        email,
        name,
        items,
        paymentMethod: 'CARD',
      });
      alert('Guest order placed!');
    } catch {
      alert('Failed to place guest order.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: 500, background: 'white', padding: 16, borderRadius: 12 }}>
      <h2>Guest Checkout</h2>
      <p>Enter email/name and a simple list of items to place a guest order.</p>
      <div style={{ display: 'grid', gap: 12 }}>
        <label>
          Email
          <input value={email} onChange={(e) => setEmail(e.target.value)} type="email" />
        </label>
        <label>
          Name
          <input value={name} onChange={(e) => setName(e.target.value)} />
        </label>
        <label>
          Items (one per line, format: productId,quantity)
          <textarea value={itemText} onChange={(e) => setItemText(e.target.value)} rows={4} />
        </label>
        <button onClick={checkout} disabled={loading}>
          {loading ? 'Placing order…' : 'Place Guest Order'}
        </button>
      </div>
    </div>
  );
}
