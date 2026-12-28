import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Heart, MessageSquare, Trash2, CornerDownRight } from 'lucide-react';
import { interactionApi, postApi } from '../api/services';
import { useAuth } from '../context/AuthContext';

export default function PostCard({ post, onDeleted }) {
  const { user } = useAuth();
  const [liked, setLiked] = useState(false);
  const [likeCount, setLikeCount] = useState(0);
  const [commentCount, setCommentCount] = useState(0);
  const [showComments, setShowComments] = useState(false);
  const [comments, setComments] = useState([]);
  const [repliesByParent, setRepliesByParent] = useState({});
  const [commentText, setCommentText] = useState('');
  const [replyingTo, setReplyingTo] = useState(null);
  const [replyText, setReplyText] = useState('');
  const [loadingComments, setLoadingComments] = useState(false);

  useEffect(() => {
    if (!post?.id || !user?.id) return;
    interactionApi.getLikeCount(post.id).then((r) => setLikeCount(r.data)).catch(() => {});
    interactionApi.getCommentCount(post.id).then((r) => setCommentCount(r.data)).catch(() => {});
    interactionApi.checkLike(user.id, post.id).then((r) => setLiked(Boolean(r.data))).catch(() => {});
  }, [post?.id, user?.id]);

  const toggleLike = async () => {
    try {
      if (liked) {
        await interactionApi.unlike(user.id, post.id);
        setLiked(false);
        setLikeCount((c) => Math.max(0, c - 1));
      } else {
        await interactionApi.like(user.id, post.id);
        setLiked(true);
        setLikeCount((c) => c + 1);
      }
    } catch {
      // ignore transient error
    }
  };

  const loadComments = async () => {
    setLoadingComments(true);
    try {
      const { data } = await interactionApi.getComments(post.id);
      setComments(data || []);
    } finally {
      setLoadingComments(false);
    }
  };

  const toggleComments = () => {
    const next = !showComments;
    setShowComments(next);
    if (next) loadComments();
  };

  const handleAddComment = async (e) => {
    e.preventDefault();
    if (!commentText.trim()) return;
    await interactionApi.createComment({
      userId: user.id,
      postId: post.id,
      content: commentText.trim(),
    });
    setCommentText('');
    setCommentCount((c) => c + 1);
    loadComments();
  };

  const loadReplies = async (commentId) => {
    const { data } = await interactionApi.getReplies(commentId);
    setRepliesByParent((prev) => ({ ...prev, [commentId]: data || [] }));
  };

  const handleAddReply = async (parentId) => {
    if (!replyText.trim()) return;
    await interactionApi.createComment({
      userId: user.id,
      postId: post.id,
      parentCommentId: parentId,
      content: replyText.trim(),
    });
    setReplyText('');
    setReplyingTo(null);
    setCommentCount((c) => c + 1);
    loadReplies(parentId);
  };

  const handleDeletePost = async () => {
    await postApi.delete(post.id);
    if (onDeleted) onDeleted(post.id);
  };

  return (
    <div className="card">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 10 }}>
        <Link to={`/profile/${post.authorId}`} style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
          <div className="avatar">U{post.authorId}</div>
          <div>
            <div style={{ fontWeight: 600, fontSize: 14 }}>User #{post.authorId}</div>
            <div style={{ fontSize: 12, color: 'var(--text-muted)' }}>
              {post.createdAt ? new Date(post.createdAt).toLocaleString() : 'Just now'}
            </div>
          </div>
        </Link>
        {user?.id === post.authorId && (
          <button onClick={handleDeletePost} title="Delete post" style={{ color: 'var(--text-muted)' }}>
            <Trash2 size={16} />
          </button>
        )}
      </div>

      <p style={{ whiteSpace: 'pre-wrap', marginBottom: post.imageUrl ? 12 : 14 }}>{post.content}</p>

      {post.imageUrl && (
        <img
          src={post.imageUrl}
          alt="Post attachment"
          style={{ width: '100%', maxHeight: 380, objectFit: 'cover', borderRadius: 12, marginBottom: 14 }}
        />
      )}

      <div style={{ display: 'flex', gap: 20, color: 'var(--text-muted)', fontSize: 14 }}>
        <button
          onClick={toggleLike}
          style={{ display: 'flex', alignItems: 'center', gap: 6, color: liked ? 'var(--like)' : 'inherit' }}
        >
          <Heart size={18} fill={liked ? 'currentColor' : 'none'} />
          <span>{likeCount}</span>
        </button>

        <button onClick={toggleComments} style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
          <MessageSquare size={18} />
          <span>{commentCount}</span>
        </button>
      </div>

      {showComments && (
        <div style={{ marginTop: 14, paddingTop: 14, borderTop: '1px solid var(--border)' }}>
          <form onSubmit={handleAddComment} style={{ display: 'flex', gap: 8, marginBottom: 12 }}>
            <input
              type="text"
              placeholder="Write a comment..."
              value={commentText}
              onChange={(e) => setCommentText(e.target.value)}
              style={{ flex: 1 }}
            />
            <button type="submit" className="btn-primary" disabled={!commentText.trim()}>
              Reply
            </button>
          </form>

          {loadingComments ? (
            <div style={{ color: 'var(--text-muted)', fontSize: 13 }}>Loading comments...</div>
          ) : comments.length === 0 ? (
            <div style={{ color: 'var(--text-muted)', fontSize: 13 }}>No comments yet.</div>
          ) : (
            comments.map((c) => (
              <div key={c.id} style={{ padding: '8px 0', borderBottom: '1px solid var(--border)' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 13 }}>
                  <strong>User #{c.userId}</strong>
                  <div style={{ display: 'flex', gap: 10, color: 'var(--text-muted)' }}>
                    <button onClick={() => loadReplies(c.id)}>View replies</button>
                    <button onClick={() => setReplyingTo(replyingTo === c.id ? null : c.id)}>Reply</button>
                  </div>
                </div>
                <div style={{ fontSize: 14, marginTop: 4 }}>{c.content}</div>

                {replyingTo === c.id && (
                  <div style={{ display: 'flex', gap: 8, marginTop: 8 }}>
                    <input
                      type="text"
                      placeholder="Write a reply..."
                      value={replyText}
                      onChange={(e) => setReplyText(e.target.value)}
                      style={{ flex: 1 }}
                    />
                    <button type="button" className="btn-primary" onClick={() => handleAddReply(c.id)}>
                      Send
                    </button>
                  </div>
                )}

                {repliesByParent[c.id]?.map((r) => (
                  <div
                    key={r.id}
                    style={{
                      marginLeft: 20,
                      marginTop: 8,
                      paddingLeft: 10,
                      borderLeft: '2px solid var(--border)',
                      fontSize: 13,
                    }}
                  >
                    <div style={{ display: 'flex', alignItems: 'center', gap: 6, color: 'var(--text-muted)' }}>
                      <CornerDownRight size={13} />
                      <strong>User #{r.userId}</strong>
                    </div>
                    <div>{r.content}</div>
                  </div>
                ))}
              </div>
            ))
          )}
        </div>
      )}
    </div>
  );
}
