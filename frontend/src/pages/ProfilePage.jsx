import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { followApi, postApi, userApi } from '../api/services';
import { useAuth } from '../context/AuthContext';
import PostCard from '../components/PostCard';

export default function ProfilePage() {
  const { userId } = useParams();
  const { user } = useAuth();
  const targetId = Number(userId || user?.id);
  const isOwnProfile = targetId === user?.id;

  const [profile, setProfile] = useState(null);
  const [posts, setPosts] = useState([]);
  const [followersCount, setFollowersCount] = useState(0);
  const [followingCount, setFollowingCount] = useState(0);
  const [editing, setEditing] = useState(false);
  const [displayName, setDisplayName] = useState('');
  const [bio, setBio] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!targetId) return;
    setLoading(true);
    Promise.allSettled([
      userApi.getById(targetId),
      postApi.getByUser(targetId, 0, 20),
      followApi.getFollowersCount(targetId),
      followApi.getFollowingCount(targetId),
    ])
      .then(([profRes, postsRes, flwRes, flgRes]) => {
        if (profRes.status === 'fulfilled') {
          setProfile(profRes.value.data);
          setDisplayName(profRes.value.data.displayName || '');
          setBio(profRes.value.data.bio || '');
        } else {
          setProfile({ userId: targetId, username: isOwnProfile ? user?.username : `user_${targetId}` });
        }
        if (postsRes.status === 'fulfilled') {
          setPosts(postsRes.value.data.content || []);
        }
        if (flwRes.status === 'fulfilled') setFollowersCount(flwRes.value.data);
        if (flgRes.status === 'fulfilled') setFollowingCount(flgRes.value.data);
      })
      .finally(() => setLoading(false));
  }, [targetId, isOwnProfile, user?.username]);

  const handleSaveProfile = async (e) => {
    e.preventDefault();
    const { data } = await userApi.upsertProfile(targetId, {
      userId: targetId,
      username: profile?.username || user?.username,
      displayName,
      bio,
    });
    setProfile(data);
    setEditing(false);
  };

  const handleFollow = async () => {
    await followApi.follow(targetId);
    setFollowersCount((c) => c + 1);
  };

  const handleUnfollow = async () => {
    await followApi.unfollow(targetId);
    setFollowersCount((c) => Math.max(0, c - 1));
  };

  if (loading) return <div className="status-box">Loading profile...</div>;

  return (
    <div>
      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
          <div>
            <h2>{profile?.displayName || profile?.username || `User #${targetId}`}</h2>
            <div style={{ color: 'var(--text-muted)', fontSize: 14 }}>@{profile?.username || `user_${targetId}`}</div>
            {profile?.bio && <p style={{ marginTop: 10 }}>{profile.bio}</p>}
            <div style={{ display: 'flex', gap: 16, marginTop: 12, fontSize: 14, color: 'var(--text-muted)' }}>
              <span><strong style={{ color: 'var(--text)' }}>{followersCount}</strong> followers</span>
              <span><strong style={{ color: 'var(--text)' }}>{followingCount}</strong> following</span>
            </div>
          </div>

          {isOwnProfile ? (
            <button className="btn-outline" onClick={() => setEditing(!editing)}>
              {editing ? 'Cancel' : 'Edit Profile'}
            </button>
          ) : (
            <div style={{ display: 'flex', gap: 8 }}>
              <button className="btn-primary" onClick={handleFollow}>Follow</button>
              <button className="btn-outline" onClick={handleUnfollow}>Unfollow</button>
            </div>
          )}
        </div>

        {editing && (
          <form onSubmit={handleSaveProfile} style={{ marginTop: 16, display: 'flex', flexDirection: 'column', gap: 10 }}>
            <input
              type="text"
              placeholder="Display name"
              value={displayName}
              onChange={(e) => setDisplayName(e.target.value)}
            />
            <textarea
              rows={2}
              placeholder="Bio"
              value={bio}
              onChange={(e) => setBio(e.target.value)}
            />
            <button type="submit" className="btn-primary" style={{ alignSelf: 'flex-end' }}>
              Save
            </button>
          </form>
        )}
      </div>

      <h3 style={{ margin: '18px 0 12px' }}>Threads</h3>
      {posts.length === 0 ? (
        <div className="status-box">No threads posted yet.</div>
      ) : (
        posts.map((p) => (
          <PostCard
            key={p.id}
            post={p}
            onDeleted={(id) => setPosts((prev) => prev.filter((x) => x.id !== id))}
          />
        ))
      )}
    </div>
  );
}
