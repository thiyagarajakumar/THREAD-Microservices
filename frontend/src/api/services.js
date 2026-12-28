import api from './axiosClient';

export const authApi = {
  register: (payload) => api.post('/api/auth/register', payload),
  login: (payload) => api.post('/api/auth/login', payload),
  me: () => api.get('/api/auth/me'),
  refresh: (refreshToken) => api.post('/api/auth/refresh', { refreshToken }),
  logout: (refreshToken) => api.post('/api/auth/logout', { refreshToken }),
};

export const userApi = {
  getAll: () => api.get('/api/users'),
  getById: (userId) => api.get(`/api/users/${userId}`),
  upsertProfile: (userId, payload) => api.put(`/api/users/${userId}`, payload),
  search: (q) => api.get('/api/users/search', { params: { q } }),
};

export const postApi = {
  create: (payload) => api.post('/api/posts', payload),
  getAll: (page = 0, size = 10) => api.get('/api/posts', { params: { page, size } }),
  getById: (id) => api.get(`/api/posts/${id}`),
  getByUser: (userId, page = 0, size = 10) =>
    api.get(`/api/posts/user/${userId}`, { params: { page, size } }),
  update: (id, payload) => api.put(`/api/posts/${id}`, payload),
  delete: (id) => api.delete(`/api/posts/${id}`),
  uploadImage: (id, file) => {
    const formData = new FormData();
    formData.append('image', file);
    return api.post(`/api/posts/${id}/image`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
  search: (keyword, page = 0, size = 10) =>
    api.get('/api/posts/search', { params: { keyword, page, size } }),
};

export const feedApi = {
  getForYou: (userId, page = 0, size = 10) =>
    api.get('/api/feeds/for-you', { params: { userId, page, size } }),
  getFollowing: (userId, page = 0, size = 10) =>
    api.get('/api/feeds/following', { params: { userId, page, size } }),
  getRecent: (page = 0, size = 10) =>
    api.get('/api/feeds/recent', { params: { page, size } }),
};

export const interactionApi = {
  like: (userId, postId) => api.post('/api/interactions/likes', { userId, postId }),
  unlike: (userId, postId) =>
    api.delete('/api/interactions/likes', { params: { userId, postId } }),
  checkLike: (userId, postId) =>
    api.get('/api/interactions/likes/check', { params: { userId, postId } }),
  getLikeCount: (postId) => api.get(`/api/interactions/likes/post/${postId}/count`),

  createComment: (payload) => api.post('/api/interactions/comments', payload),
  getComments: (postId) => api.get(`/api/interactions/comments/post/${postId}`),
  getReplies: (commentId) => api.get(`/api/interactions/comments/${commentId}/replies`),
  deleteComment: (commentId, userId) =>
    api.delete(`/api/interactions/comments/${commentId}`, { params: { userId } }),
  getCommentCount: (postId) => api.get(`/api/interactions/comments/post/${postId}/count`),

  sendMessage: (payload) => api.post('/api/interactions/messages', payload),
  getConversation: (user1, user2) =>
    api.get('/api/interactions/messages/conversation', { params: { user1, user2 } }),
  getInbox: (userId) => api.get(`/api/interactions/messages/inbox/${userId}`),
  markMessageRead: (messageId, receiverId) =>
    api.put(`/api/interactions/messages/${messageId}/read`, null, { params: { receiverId } }),
  deleteMessage: (messageId, userId) =>
    api.delete(`/api/interactions/messages/${messageId}`, { params: { userId } }),
  getUnreadMessageCount: (userId) =>
    api.get(`/api/interactions/messages/unread/${userId}/count`),
};

export const followApi = {
  follow: (userId) => api.post(`/api/follows/${userId}`),
  unfollow: (userId) => api.delete(`/api/follows/${userId}`),
  getFollowers: (userId) => api.get(`/api/follows/${userId}/followers`),
  getFollowing: (userId) => api.get(`/api/follows/${userId}/following`),
  getFollowersCount: (userId) => api.get(`/api/follows/${userId}/followers/count`),
  getFollowingCount: (userId) => api.get(`/api/follows/${userId}/following/count`),
  getSuggestions: () => api.get('/api/follows/suggestions'),
};

export const notificationApi = {
  getAll: (recipientId) => api.get('/api/notifications', { params: { recipientId } }),
  getUnread: (recipientId) => api.get('/api/notifications/unread', { params: { recipientId } }),
  getUnreadCount: (recipientId) =>
    api.get('/api/notifications/unread-count', { params: { recipientId } }),
  markAsRead: (id, recipientId) =>
    api.put(`/api/notifications/${id}/read`, null, { params: { recipientId } }),
  markAllAsRead: (recipientId) =>
    api.put('/api/notifications/read-all', null, { params: { recipientId } }),
  delete: (id, recipientId) =>
    api.delete(`/api/notifications/${id}`, { params: { recipientId } }),
};

export const searchApi = {
  searchPosts: (q, type, page = 0, size = 10) =>
    api.get('/api/search', { params: { q, type: type || undefined, page, size } }),
  getSuggestions: (q) => api.get('/api/search/suggestions', { params: { q } }),
};
