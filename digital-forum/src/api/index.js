import axios from 'axios'

const api = axios.create({
    baseURL: 'http://localhost:8088/api',
    timeout: 5000,
    headers: {
        'Cache-Control': 'no-cache',
        'Pragma': 'no-cache'
    }
})

// 测试连接
export function testConnection() {
    return api.get('/test')
}

// ========== 用户相关 ==========
export function register(data) {
    return api.post('/register', data)
}

export function login(data) {
    return api.post('/login', data)
}

// ========== 帖子相关 ==========
export function getPosts() {
    return api.get('/posts')
}

export function getPostById(id, userId = null) {
    return api.get(`/posts/${id}`, { params: userId ? { userId } : {} })
}

export function createPost(data) {
    return api.post('/posts', data)
}

export function updatePost(id, data) {
    return api.put(`/posts/${id}`, data)
}

export function getPostsByCategory(category) {
    return api.get(`/posts/category/${category}`)
}

export function getPostsByCategoryAndSubcategory(category, subcategory) {
    return api.get(`/posts/category/${category}/subcategory/${subcategory}`)
}

export function getPostsByModel(category, subcategory, model) {
    return api.get(`/posts/category/${category}/subcategory/${subcategory}/model/${model}`)
}

export function searchPosts(keyword) {
    return api.get('/posts/search', { params: { keyword } })
}

export function deletePost(id) {
    return api.delete(`/posts/${id}`)
}

/**
 * 上传帖子图片
 * @param {File} file 图片文件
 */
export function uploadPostImage(file) {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/posts/upload-image', formData, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

// ========== 评论相关 ==========
export function getComments(postId) {
    return api.get(`/comments/post/${postId}`)
}

export function createComment(data) {
    return api.post('/comments', data)
}

export function deleteComment(id) {
    return api.delete(`/comments/${id}`)
}

// ========== 点赞相关 ==========
export function likePost(postId, userId) {
    return api.post('/likes', { postId, userId })
}

export function unlikePost(postId, userId) {
    return api.delete('/likes', { data: { postId, userId } })
}

export function checkLiked(postId, userId) {
    return api.get(`/likes/check/${postId}/${userId}`)
}

// ========== 收藏相关 ==========
export function favoritePost(postId, userId) {
    return api.post('/favorites', { postId, userId })
}

export function unfavoritePost(postId, userId) {
    return api.delete('/favorites', { data: { postId, userId } })
}

export function checkFavorited(postId, userId) {
    return api.get(`/favorites/check/${postId}/${userId}`)
}

// ========== 用户收藏列表 ==========
export function getUserFavorites(userId) {
    return api.get(`/favorites/user/${userId}`)
}

// ========== 浏览历史 ==========
export function getUserHistory(userId) {
    return api.get(`/history/user/${userId}`)
}

// ========== 论坛等级 ==========
export function getUserLevel(userId) {
    return api.get(`/user/level/${userId}`)
}

// ========== 用户资料相关（新增） ==========

/** 
 * 获取用户信息
 * @param {number} id 用户ID
 */
export function getUserInfo(id) {
    return api.get('/user/info', { params: { id } })
}

/** 
 * 更新用户信息
 * @param {object} data { id, username, email, avatar }
 */
export function updateUser(data) {
    return api.put('/user/update', data)
}

/** 
 * 上传头像
 * @param {File} file 图片文件
 */
export function uploadAvatar(file) {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/user/upload-avatar', formData, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

// ========== 管理员相关 ==========
export function getAdminStats(userId) {
    return api.get('/admin/stats', { params: { userId } })
}

export function getAdminLogs(userId) {
    return api.get('/admin/logs', { params: { userId } })
}

export function getAdminAnomalies(userId) {
    return api.get('/admin/anomalies', { params: { userId } })
}

export function getAdminStatsDetail(userId) {
    return api.get('/admin/stats/detail', { params: { userId } })
}

export function getAdminUsers(userId) {
    return api.get('/admin/users', { params: { userId } })
}

export function banUser(userId, targetId) {
    return api.put(`/admin/users/${targetId}/ban`, null, { params: { userId } })
}

export function unbanUser(userId, targetId) {
    return api.put(`/admin/users/${targetId}/unban`, null, { params: { userId } })
}

export function getAdminPosts(userId) {
    return api.get('/admin/posts', { params: { userId } })
}

export function deleteAdminPost(userId, postId) {
    return api.delete(`/admin/posts/${postId}`, { params: { userId } })
}

export function pinPost(userId, postId) {
    return api.put(`/admin/posts/${postId}/pin`, null, { params: { userId } })
}

export function getAdminComments(userId) {
    return api.get('/admin/comments', { params: { userId } })
}

export function deleteAdminComment(userId, commentId) {
    return api.delete(`/admin/comments/${commentId}`, { params: { userId } })
}

export function getAdminReports(userId) {
    return api.get('/admin/reports', { params: { userId } })
}

export function resolveReport(userId, reportId) {
    return api.put(`/admin/reports/${reportId}/resolve`, null, { params: { userId } })
}

export function getAnnouncements() {
    return api.get('/announcements')
}

export function createAnnouncement(userId, data) {
    return api.post('/admin/announcements', data, { params: { userId } })
}

export function deleteAnnouncement(userId, id) {
    return api.delete(`/admin/announcements/${id}`, { params: { userId } })
}

export function toggleAnnouncementPin(userId, id) {
    return api.patch(`/admin/announcements/${id}/pin`, null, { params: { userId } })
}

export function changePassword(data) {
    return api.patch('/user/change-password', data)
}

// ========== 设备型号相关 ==========
export function getDeviceModelsByCategory(category) {
    return api.get(`/devices/${category}`)
}

export function getDeviceModels(category, brand) {
    return api.get(`/devices/${category}/${brand}`)
}

export function getDeviceModel(category, brand, modelKey) {
    return api.get(`/devices/${category}/${brand}/${modelKey}`)
}

export function createDeviceModel(userId, data) {
    return api.post('/admin/devices', data, { params: { userId } })
}

export function updateDeviceModel(userId, id, data) {
    return api.put(`/admin/devices/${id}`, data, { params: { userId } })
}

export function deleteDeviceModel(userId, id) {
    return api.delete(`/admin/devices/${id}`, { params: { userId } })
}

export function uploadDeviceImage(userId, file) {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/admin/devices/upload-image', formData, { params: { userId }, headers: { 'Content-Type': 'multipart/form-data' } })
}

export function getSubcategories(categoryId) {
    return api.get(`/subcategories/${categoryId}`)
}

export function getAdminSubcategories(userId, categoryId) {
    return api.get(`/admin/subcategories/${categoryId}`, { params: { userId } })
}

export function createSubcategory(userId, data) {
    return api.post('/admin/subcategories', data, { params: { userId } })
}

export function updateSubcategory(userId, id, data) {
    return api.put(`/admin/subcategories/${id}`, data, { params: { userId } })
}

export function deleteSubcategory(userId, id) {
    return api.delete(`/admin/subcategories/${id}`, { params: { userId } })
}

export function createReport(data) {
    return api.post('/reports', data)
}

// ========== 关注相关 ==========
export function followUser(followerId, followingId) {
    return api.post('/follow', null, { params: { followerId, followingId } })
}
export function unfollowUser(followerId, followingId) {
    return api.delete('/follow', { params: { followerId, followingId } })
}
export function checkFollowing(followerId, followingId) {
    return api.get('/follow/check', { params: { followerId, followingId } })
}
export function getFollowCounts(userId) {
    return api.get(`/follow/counts/${userId}`)
}
export function getFollowers(userId) {
    return api.get(`/follow/followers/${userId}`)
}
export function getFollowing(userId) {
    return api.get(`/follow/following/${userId}`)
}

// ========== 私信相关 ==========
export function sendMessage(data) {
    return api.post('/messages', data)
}
export function getConversation(userId, otherId) {
    return api.get('/messages/conversation', { params: { userId, otherId } })
}
export function getConversations(userId) {
    return api.get(`/messages/conversations/${userId}`)
}
export function getUnreadCount(userId) {
    return api.get(`/messages/unread/${userId}`)
}

// ========== 评论点赞 ==========
export function likeComment(commentId, userId) {
    return api.post('/comment-likes', { commentId, userId })
}
export function unlikeComment(commentId, userId) {
    return api.delete('/comment-likes', { data: { commentId, userId } })
}
export function getLikedComments(userId) {
    return api.get(`/comment-likes/user/${userId}`)
}

// ========== 通知相关 ==========
export function getNotifications(userId) { return api.get(`/notifications/${userId}`) }
export function getNotificationUnread(userId) { return api.get(`/notifications/unread/${userId}`) }
export function markNotificationRead(id) { return api.patch(`/notifications/${id}/read`) }
export function markAllNotificationsRead(userId) { return api.patch(`/notifications/read-all/${userId}`) }

// ========== 评分相关 ==========
export function getDeviceRating(deviceId, userId = null) {
    return api.get(`/ratings/device/${deviceId}`, { params: userId ? { userId } : {} })
}
export function rateDevice(deviceId, userId, score, comment = null) {
    return api.post('/ratings', { deviceId, userId, score, comment })
}
export function getTopRated(category = null) {
    return api.get('/ratings/top', { params: category ? { category } : {} })
}

// ========== 今日热门 ==========
export function getHotToday() {
    return api.get('/posts/hot-today')
}

// ========== AI摘要 ==========
export function getPostSummary(postId) {
    return api.get(`/posts/${postId}/summary`, { timeout: 30000 })
}

// ========== 产品对比 ==========
export function compareDevices(ids) {
    return api.post('/devices/compare', ids)
}

export default api