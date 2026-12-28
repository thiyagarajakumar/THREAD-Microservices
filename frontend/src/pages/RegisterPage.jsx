import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { AtSign } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    setSuccess('');
    try {
      const msg = await register(username, email, password);
      if (typeof msg === 'string' && msg.toLowerCase().includes('already exists')) {
        setError(msg);
      } else {
        setSuccess(typeof msg === 'string' ? msg : 'Registration successful!');
        setTimeout(() => navigate('/login'), 1000);
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-wrapper">
      <form className="auth-card" onSubmit={handleSubmit}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 20 }}>
          <AtSign size={28} />
          <h1 style={{ fontSize: 22 }}>Create your account</h1>
        </div>
        {error && <div className="error-banner">{error}</div>}
        {success && (
          <div style={{ background: 'rgba(82,196,26,0.15)', border: '1px solid #52c41a', padding: 10, borderRadius: 10, marginBottom: 14, fontSize: 14 }}>
            {success}
          </div>
        )}
        <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          <input
            type="text"
            placeholder="Username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
          />
          <input
            type="email"
            placeholder="Email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
          <input
            type="password"
            placeholder="Password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
          <button type="submit" className="btn-primary" disabled={loading}>
            {loading ? 'Creating account...' : 'Register'}
          </button>
        </div>
        <p style={{ marginTop: 18, fontSize: 14, color: 'var(--text-muted)', textAlign: 'center' }}>
          Already have an account? <Link to="/login" style={{ color: 'var(--text)', fontWeight: 600 }}>Sign in</Link>
        </p>
      </form>
    </div>
  );
}
