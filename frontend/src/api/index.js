import request from './request'

// 认证
export const login = (data) => request.post('/auth/login', data)
export const getProfile = () => request.get('/auth/info')

// 图书
export const pageBooks = (params) => request.get('/books', { params })
export const listAvailableBooks = () => request.get('/books/available')
export const createBook = (data) => request.post('/books', data)
export const updateBook = (data) => request.put('/books', data)
export const deleteBook = (id) => request.delete(`/books/${id}`)

// 分类
export const listCategories = () => request.get('/categories')
export const createCategory = (data) => request.post('/categories', data)
export const updateCategory = (data) => request.put('/categories', data)
export const deleteCategory = (id) => request.delete(`/categories/${id}`)

// 借阅
export const pageBorrows = (params) => request.get('/borrows', { params })
export const borrowBook = (data) => request.post('/borrows', data)
export const returnBook = (id, remark) => request.post(`/borrows/${id}/return`, null, { params: { remark } })
export const renewBook = (id) => request.post(`/borrows/${id}/renew`)

// 罚金
export const pageFines = (params) => request.get('/fines', { params })
export const payFine = (id) => request.post(`/fines/${id}/pay`)

// 用户
export const listUsers = (params) => request.get('/users', { params })
export const listRoles = () => request.get('/roles')
export const createUser = (data) => request.post('/users', data)
export const updateUser = (data) => request.put('/users', data)
export const resetPassword = (id, password) =>
  request.put(`/users/${id}/password`, null, { params: { password } })
export const toggleUserStatus = (id) => request.put(`/users/${id}/status`)
export const deleteUser = (id) => request.delete(`/users/${id}`)

// 系统
export const listDicts = (params) => request.get('/system/dicts', { params })
export const createDict = (data) => request.post('/system/dicts', data)
export const updateDict = (data) => request.put('/system/dicts', data)
export const deleteDict = (id) => request.delete(`/system/dicts/${id}`)
export const pageLogs = (params) => request.get('/system/logs', { params })
export const listLogModules = () => request.get('/system/logs/modules')

// 统计
export const getOverview = () => request.get('/stats/overview')
export const getBorrowRank = () => request.get('/stats/borrow-rank')
export const getCategoryFlow = () => request.get('/stats/category-flow')
