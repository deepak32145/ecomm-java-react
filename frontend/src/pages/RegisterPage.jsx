import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import api from '../services/api';
import { setToken } from '../services/auth';

export default function RegisterPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: '', email: '', password: '' });
  const [loading, setLoading] = useState(false);

  const handleChange = (field) => (event) => {
    setForm((prev) => ({ ...prev, [field]: event.target.value }));
  };

  const handleSubmit = async (ev) => {
    ev.preventDefault();
    setLoading(true);
    try {
      const response = await api.post('/auth/signup', form);
      setToken(response.data.token);
      toast.success('Account created');
      navigate('/');
    } catch (err) {
      toast.error(err?.response?.data?.message || 'Unable to register');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: 400, margin: '0 auto' }}>
      <h1>Create account</h1>
      <form onSubmit={handleSubmit} style={{ display: 'grid', gap: 12 }}>
        <label>
          Full name
          <input value={form.name} onChange={handleChange('name')} required />
        </label>
        <label>
          Email
          <input value={form.email} onChange={handleChange('email')} type="email" required />
        </label>
        <label>
          Password
          <input value={form.password} onChange={handleChange('password')} type="password" required />
        </label>
        <button type="submit" disabled={loading}>
          {loading ? 'Creating…' : 'Create account'}
        </button>
      </form>
    </div>
  );
}
