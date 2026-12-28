import { useEffect, useState } from 'react';
import { Check, Trash2 } from 'lucide-react';
import { notificationApi } from '../api/services';
import { useAuth } from '../context/AuthContext';

export default function NotificationsPage() {
  const { user } = useAuth();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadNotifications = async () => {
    if (!user?.id) return;
    setLoading(true);
    setError('');
    try {
      const { data } = await notificationApi.getAll(user.id);
      setItems(data || []);
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load notifications');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadNotifications();
  }, [user?.id]);

  const markRead = async (id) => {
    await notificationApi.markAsRead(id, user.id);
    setItems((prev) => prev.map((n) => (n.id === id ? { ...n, read: true } : n)));
  };

  const markAllRead = async () => {
    await notificationApi.markAllAsRead(user.id);
    setItems((prev) => prev.map((n) => ({ ...n, read: true })));
  };

  const deleteItem = async (id) => {
    await notificationApi.delete(id, user.id);
    setItems((prev) => prev.filter((n) => n.id !== id));
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <h2>Notifications</h2>
        {items.length > 0 && (
          <button className="btn-outline" onClick={markAllRead}>
            Mark all as read
          </button>
        )}
      </div>

      {error && <div className="error-banner">{error}</div>}

      {loading ? (
        <div className="status-box">Loading notifications...</div>
      ) : items.length === 0 ? (
        <div className="status-box">You have no notifications yet.</div>
      ) : (
        items.map((n) => (
          <div
            key={n.id}
            className="card"
            style={{
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'center',
              opacity: n.read ? 0.65 : 1,
            }}
          >
            <div>
              <div style={{ fontWeight: n.read ? 400 : 600 }}>{n.message || n.type || 'Notification'}</div>
              <div style={{ fontSize: 12, color: 'var(--text-muted)' }}>
                {n.createdAt ? new Date(n.createdAt).toLocaleString() : ''}
              </div>
            </div>
            <div style={{ display: 'flex', gap: 10 }}>
              {!n.read && (
                <button onClick={() => markRead(n.id)} title="Mark as read">
                  <Check size={16} />
                </button>
              )}
              <button onClick={() => deleteItem(n.id)} title="Delete">
                <Trash2 size={16} />
              </button>
            </div>
          </div>
        ))
      )}
    </div>
  );
}
