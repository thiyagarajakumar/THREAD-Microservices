import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Search as SearchIcon } from 'lucide-react';
import { postApi, searchApi, userApi, followApi } from '../api/services';
import PostCard from '../components/PostCard';

export default function SearchPage() {
  const [query, setQuery] = useState('');
  const [mode, setMode] = useState('posts'); // 'posts' | 'users'
  const [posts, setPosts] = useState([]);
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!query.trim()) return;
    setLoading(true);
    setError('');
    try {
      if (mode === 'users') {
        const { data } = await userApi.search(query.trim());
        setUsers(data || []);
      } else {
        try {
          const { data } = await searchApi.searchPosts(query.trim());
          setPosts(data.content || []);
        } catch {
          const { data } = await postApi.search(query.trim());
          setPosts(data.content || []);
        }
      }
    } catch (err) {
      setError(err.response?.data?.error || 'Search failed');
    } finally {
      setLoading(false);
    }
  };

  const handleFollow = async (userId) => {
    try {
      await followApi.follow(userId);
      alert(`Followed user #${userId}`);
    } catch (err) {
      alert(err.response?.data?.message || 'Unable to follow user');
    }
  };

  return (
    <div>
      <h2 style={{ marginBottom: 14 }}>Search</h2>
      <div className="tabs">
        <button className={`tab-btn ${mode === 'posts' ? 'active' : ''}`} onClick={() => setMode('posts')}>
          Posts
        </button>
        <button className={`tab-btn ${mode === 'users' ? 'active' : ''}`} onClick={() => setMode('users')}>
          Users
        </button>
      </div>

      <form onSubmit={handleSearch} style={{ display: 'flex', gap: 8, marginBottom: 16 }}>
        <input
          type="text"
          placeholder={mode === 'users' ? 'Search users by username...' : 'Search threads...'}
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          style={{ flex: 1 }}
        />
        <button type="submit" className="btn-primary" style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
          <SearchIcon size={16} />
          <span>Search</span>
        </button>
      </form>

      {error && <div className="error-banner">{error}</div>}

      {loading ? (
        <div className="status-box">Searching...</div>
      ) : mode === 'users' ? (
        users.length === 0 ? (
          <div className="status-box">No users found.</div>
        ) : (
          users.map((u) => (
            <div key={u.id || u.userId} className="card" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <Link to={`/profile/${u.userId}`} style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                <div className="avatar">{(u.username || 'U')[0].toUpperCase()}</div>
                <div>
                  <div style={{ fontWeight: 600 }}>{u.displayName || u.username}</div>
                  <div style={{ fontSize: 13, color: 'var(--text-muted)' }}>@{u.username}</div>
                </div>
              </Link>
              <button className="btn-outline" onClick={() => handleFollow(u.userId)}>
                Follow
              </button>
            </div>
          ))
        )
      ) : posts.length === 0 ? (
        <div className="status-box">Enter a keyword to search posts.</div>
      ) : (
        posts.map((p) => <PostCard key={p.id || p.postId} post={{ ...p, id: p.id || p.postId }} />)
      )}
    </div>
  );
}
