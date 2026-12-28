import { useEffect, useState } from 'react';
import { feedApi, postApi } from '../api/services';
import { useAuth } from '../context/AuthContext';
import CreatePostBox from '../components/CreatePostBox';
import PostCard from '../components/PostCard';

export default function HomeFeedPage() {
  const { user } = useAuth();
  const [tab, setTab] = useState('all'); // 'all' | 'for-you' | 'following'
  const [posts, setPosts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadPosts = async (activeTab) => {
    setLoading(true);
    setError('');
    try {
      if (activeTab === 'for-you' && user?.id) {
        const { data } = await feedApi.getForYou(user.id, 0, 20);
        setPosts(data.posts || []);
      } else if (activeTab === 'following' && user?.id) {
        const { data } = await feedApi.getFollowing(user.id, 0, 20);
        setPosts(data.posts || []);
      } else {
        const { data } = await postApi.getAll(0, 20);
        setPosts(data.content || []);
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load feed. Check that backend services are running.');
      setPosts([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadPosts(tab);
  }, [tab, user?.id]);

  return (
    <div>
      <div className="tabs">
        <button className={`tab-btn ${tab === 'all' ? 'active' : ''}`} onClick={() => setTab('all')}>
          All Threads
        </button>
        <button className={`tab-btn ${tab === 'for-you' ? 'active' : ''}`} onClick={() => setTab('for-you')}>
          For You
        </button>
        <button className={`tab-btn ${tab === 'following' ? 'active' : ''}`} onClick={() => setTab('following')}>
          Following
        </button>
      </div>

      <CreatePostBox onCreated={(newPost) => setPosts((prev) => [newPost, ...prev])} />

      {error && <div className="error-banner">{error}</div>}

      {loading ? (
        <div className="status-box">Loading threads...</div>
      ) : posts.length === 0 ? (
        <div className="status-box">No threads found yet. Create the first thread above!</div>
      ) : (
        posts.map((post) => (
          <PostCard
            key={post.id}
            post={post}
            onDeleted={(id) => setPosts((prev) => prev.filter((p) => p.id !== id))}
          />
        ))
      )}
    </div>
  );
}
