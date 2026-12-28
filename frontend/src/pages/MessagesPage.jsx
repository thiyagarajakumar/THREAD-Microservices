import { useEffect, useState } from 'react';
import { Send, Trash2 } from 'lucide-react';
import { interactionApi } from '../api/services';
import { useAuth } from '../context/AuthContext';

export default function MessagesPage() {
  const { user } = useAuth();
  const [partnerId, setPartnerId] = useState('');
  const [activePartner, setActivePartner] = useState(null);
  const [inbox, setInbox] = useState([]);
  const [messages, setMessages] = useState([]);
  const [text, setText] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!user?.id) return;
    setLoading(true);
    interactionApi
      .getInbox(user.id)
      .then(({ data }) => setInbox(data || []))
      .catch(() => setError('Unable to load inbox'))
      .finally(() => setLoading(false));
  }, [user?.id]);

  const openConversation = async (otherId) => {
    const id = Number(otherId);
    if (!id) return;
    setActivePartner(id);
    setError('');
    try {
      const { data } = await interactionApi.getConversation(user.id, id);
      setMessages(data || []);
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load conversation');
    }
  };

  const handleSend = async (e) => {
    e.preventDefault();
    if (!text.trim() || !activePartner) return;
    try {
      const { data } = await interactionApi.sendMessage({
        senderId: user.id,
        receiverId: activePartner,
        content: text.trim(),
      });
      setMessages((prev) => [...prev, data]);
      setText('');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to send message');
    }
  };

  const handleDelete = async (msgId) => {
    await interactionApi.deleteMessage(msgId, user.id);
    setMessages((prev) => prev.filter((m) => m.id !== msgId));
  };

  return (
    <div>
      <h2 style={{ marginBottom: 14 }}>Messages</h2>
      {error && <div className="error-banner">{error}</div>}

      <div className="card" style={{ display: 'flex', gap: 8 }}>
        <input
          type="number"
          min="1"
          placeholder="Enter User ID to chat with..."
          value={partnerId}
          onChange={(e) => setPartnerId(e.target.value)}
          style={{ flex: 1 }}
        />
        <button className="btn-primary" onClick={() => openConversation(partnerId)}>
          Open Chat
        </button>
      </div>

      {activePartner ? (
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 12 }}>
            <strong>Conversation with User #{activePartner}</strong>
            <button className="btn-outline" onClick={() => setActivePartner(null)}>
              Back to Inbox
            </button>
          </div>

          <div style={{ maxHeight: 340, overflowY: 'auto', marginBottom: 12 }}>
            {messages.length === 0 ? (
              <div className="status-box">No messages yet. Say hello!</div>
            ) : (
              messages.map((m) => {
                const isMine = m.senderId === user.id;
                return (
                  <div
                    key={m.id}
                    style={{
                      display: 'flex',
                      justifyContent: isMine ? 'flex-end' : 'flex-start',
                      marginBottom: 8,
                    }}
                  >
                    <div
                      style={{
                        background: isMine ? '#262626' : '#1b1b1b',
                        border: '1px solid var(--border)',
                        padding: '8px 12px',
                        borderRadius: 12,
                        maxWidth: '75%',
                        display: 'flex',
                        alignItems: 'center',
                        gap: 8,
                      }}
                    >
                      <span>{m.content}</span>
                      {isMine && (
                        <button onClick={() => handleDelete(m.id)} style={{ color: 'var(--text-muted)' }}>
                          <Trash2 size={13} />
                        </button>
                      )}
                    </div>
                  </div>
                );
              })
            )}
          </div>

          <form onSubmit={handleSend} style={{ display: 'flex', gap: 8 }}>
            <input
              type="text"
              placeholder="Write a message..."
              value={text}
              onChange={(e) => setText(e.target.value)}
              style={{ flex: 1 }}
            />
            <button type="submit" className="btn-primary" style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
              <Send size={15} />
              <span>Send</span>
            </button>
          </form>
        </div>
      ) : loading ? (
        <div className="status-box">Loading inbox...</div>
      ) : inbox.length === 0 ? (
        <div className="status-box">Your inbox is empty. Enter a User ID above to start a chat.</div>
      ) : (
        inbox.map((m) => {
          const other = m.senderId === user.id ? m.receiverId : m.senderId;
          return (
            <div
              key={m.id}
              className="card"
              onClick={() => openConversation(other)}
              style={{ cursor: 'pointer', display: 'flex', justifyContent: 'space-between' }}
            >
              <div>
                <strong>User #{other}</strong>
                <div style={{ fontSize: 14, color: 'var(--text-muted)' }}>{m.content}</div>
              </div>
              <span style={{ fontSize: 12, color: 'var(--text-muted)' }}>
                {m.createdAt ? new Date(m.createdAt).toLocaleDateString() : ''}
              </span>
            </div>
          );
        })
      )}
    </div>
  );
}
