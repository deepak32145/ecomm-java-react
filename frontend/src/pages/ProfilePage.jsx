import { useState } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { toast } from 'react-toastify';
import api from '../services/api';
import { logout } from '../services/auth';

export default function ProfilePage() {
  const queryClient = useQueryClient();
  const { data: user, isLoading, isError } = useQuery(['me'], async () => {
    const response = await api.get('/users/me');
    return response.data;
  });

  const [name, setName] = useState('');
  const [dob, setDob] = useState('');
  const [gender, setGender] = useState('');

  const updateProfile = async () => {
    await api.put('/users/me', { name, dateOfBirth: dob || null, gender });
    toast.success('Profile updated');
    queryClient.invalidateQueries(['me']);
  };

  const handleLogout = () => {
    logout();
    window.location.reload();
  };

  const handleDelete = async () => {
    if (!window.confirm('Are you sure you want to delete your account?')) return;
    await api.delete('/users/me');
    toast.info('Account deleted');
    handleLogout();
  };

  if (isLoading) return <p>Loading profile…</p>;
  if (isError) return <p>Please log in to view your profile.</p>;

  return (
    <div style={{ maxWidth: 600, margin: '0 auto' }}>
      <h1>My Profile</h1>
      <div style={{ background: 'white', padding: 16, borderRadius: 12 }}>
        <p>
          <strong>Name:</strong> {user.name || '-'}
        </p>
        <p>
          <strong>Email:</strong> {user.email}
        </p>
        <p>
          <strong>Phone:</strong> {user.phone || '-'}
        </p>
        <p>
          <strong>Membership points:</strong> {user.rewardWallet?.points ?? 0}
        </p>
      </div>

      <section style={{ marginTop: 24 }}>
        <h2>Edit profile</h2>
        <div style={{ display: 'grid', gap: 12, maxWidth: 400 }}>
          <label>
            Full name
            <input value={name} onChange={(e) => setName(e.target.value)} placeholder={user.name} />
          </label>
          <label>
            Date of birth
            <input type="date" value={dob} onChange={(e) => setDob(e.target.value)} />
          </label>
          <label>
            Gender
            <select value={gender} onChange={(e) => setGender(e.target.value)}>
              <option value="">Select</option>
              <option value="Male">Male</option>
              <option value="Female">Female</option>
              <option value="Other">Other</option>
            </select>
          </label>

          <button onClick={updateProfile}>Save</button>
        </div>
      </section>

      <section style={{ marginTop: 32 }}>
        <h2>Account actions</h2>
        <button onClick={handleLogout} style={{ marginRight: 12 }}>
          Log out
        </button>
        <button onClick={handleDelete} style={{ color: '#d32f2f' }}>
          Delete account (GDPR)
        </button>
      </section>
    </div>
  );
}
