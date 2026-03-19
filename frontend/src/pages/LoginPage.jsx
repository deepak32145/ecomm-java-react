import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import api from '../services/api';
import { setToken } from '../services/auth';

export default function LoginPage() {
  const navigate = useNavigate();
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');
  const [otp, setOtp] = useState('');
  const [useOtp, setUseOtp] = useState(false);
  const [step, setStep] = useState('start');
  const [loading, setLoading] = useState(false);

  const handlePasswordLogin = async (ev) => {
    ev.preventDefault();
    setLoading(true);
    try {
      const response = await api.post('/auth/login', { email: identifier, password });
      setToken(response.data.token);
      toast.success('Logged in successfully');
      navigate('/');
    } catch (err) {
      toast.error(err?.response?.data?.message || 'Login failed');
    } finally {
      setLoading(false);
    }
  };

  const handleRequestOtp = async (ev) => {
    ev.preventDefault();
    setLoading(true);
    try {
      await api.post('/auth/otp/request', { identifier });
      toast.success('OTP sent (check server log in dev)');
      setStep('otpSent');
    } catch (err) {
      toast.error(err?.response?.data?.message || 'Could not send OTP');
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyOtp = async (ev) => {
    ev.preventDefault();
    setLoading(true);
    try {
      const response = await api.post('/auth/otp/verify', { identifier, otp });
      setToken(response.data.token);
      toast.success('Logged in successfully');
      navigate('/');
    } catch (err) {
      toast.error(err?.response?.data?.message || 'Invalid OTP');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: 400, margin: '0 auto' }}>
      <h1>Login</h1>
      <div style={{ marginBottom: 16 }}>
        <label style={{ display: 'flex', flexDirection: 'column' }}>
          Email or Phone
          <input value={identifier} onChange={(e) => setIdentifier(e.target.value)} type="text" required />
        </label>
      </div>

      <div style={{ marginBottom: 16 }}>
        <label>
          <input type="checkbox" checked={useOtp} onChange={(e) => setUseOtp(e.target.checked)} />
          {' '}Use OTP (passwordless)
        </label>
      </div>

      {useOtp ? (
        <form onSubmit={step === 'otpSent' ? handleVerifyOtp : handleRequestOtp} style={{ display: 'grid', gap: 12 }}>
          {step === 'otpSent' ? (
            <label>
              Enter OTP
              <input value={otp} onChange={(e) => setOtp(e.target.value)} required />
            </label>
          ) : null}
          <button type="submit" disabled={loading}>
            {loading ? 'Processing…' : step === 'otpSent' ? 'Verify OTP' : 'Send OTP'}
          </button>
        </form>
      ) : (
        <form onSubmit={handlePasswordLogin} style={{ display: 'grid', gap: 12 }}>
          <label>
            Password
            <input value={password} onChange={(e) => setPassword(e.target.value)} type="password" required />
          </label>
          <button type="submit" disabled={loading}>
            {loading ? 'Signing in…' : 'Sign in'}
          </button>
        </form>
      )}
    </div>
  );
}
