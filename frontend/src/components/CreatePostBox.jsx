import { useState } from 'react';
import { Image as ImageIcon, X } from 'lucide-react';
import { postApi } from '../api/services';
import { useAuth } from '../context/AuthContext';

export default function CreatePostBox({ onCreated }) {
  const { user } = useAuth();
  const [content, setContent] = useState('');
  const [imageFile, setImageFile] = useState(null);
  const [preview, setPreview] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const handleFileChange = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setImageFile(file);
    setPreview(URL.createObjectURL(file));
  };

  const clearImage = () => {
    setImageFile(null);
    setPreview(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!content.trim()) return;
    setSubmitting(true);
    setError('');
    try {
      const { data: created } = await postApi.create({
        authorId: user.id,
        content: content.trim(),
      });
      let finalPost = created;
      if (imageFile && created?.id) {
        const { data: updated } = await postApi.uploadImage(created.id, imageFile);
        finalPost = updated;
      }
      setContent('');
      clearImage();
      if (onCreated) onCreated(finalPost);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to publish post');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form className="card" onSubmit={handleSubmit}>
      {error && <div className="error-banner">{error}</div>}
      <div style={{ display: 'flex', gap: 12 }}>
        <div className="avatar">{(user?.username || 'U')[0].toUpperCase()}</div>
        <div style={{ flex: 1 }}>
          <textarea
            rows={3}
            placeholder="Start a thread..."
            value={content}
            onChange={(e) => setContent(e.target.value)}
            style={{ width: '100%', resize: 'vertical', marginBottom: 10 }}
          />
          {preview && (
            <div style={{ position: 'relative', marginBottom: 10 }}>
              <img
                src={preview}
                alt="Preview"
                style={{ maxWidth: '100%', maxHeight: 260, borderRadius: 12, objectFit: 'cover' }}
              />
              <button
                type="button"
                onClick={clearImage}
                style={{
                  position: 'absolute',
                  top: 8,
                  right: 8,
                  background: 'rgba(0,0,0,0.7)',
                  borderRadius: '50%',
                  padding: 6,
                }}
              >
                <X size={16} />
              </button>
            </div>
          )}
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <label style={{ display: 'flex', alignItems: 'center', gap: 6, color: 'var(--text-muted)', cursor: 'pointer', fontSize: 14 }}>
              <ImageIcon size={18} />
              <span>Add image</span>
              <input type="file" accept="image/*" onChange={handleFileChange} hidden />
            </label>
            <button type="submit" className="btn-primary" disabled={submitting || !content.trim()}>
              {submitting ? 'Posting...' : 'Post'}
            </button>
          </div>
        </div>
      </div>
    </form>
  );
}
