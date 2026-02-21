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

export default api