import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 30000
})

export default {
  // 黑名单管理
  getBlacklist() {
    return api.get('/blacklist')
  },
  
  getBlacklistById(id) {
    return api.get(`/blacklist/${id}`)
  },
  
  addBlacklist(data) {
    return api.post('/blacklist', data)
  },
  
  updateBlacklist(id, data) {
    return api.put(`/blacklist/${id}`, data)
  },
  
  deleteBlacklist(id) {
    return api.delete(`/blacklist/${id}`)
  },
  
  // 扫描
  scan(data) {
    return api.post('/blacklist/scan', data)
  },
  
  scanBatch(data) {
    return api.post('/blacklist/scan/batch', data)
  },
  
  // 索引管理
  rebuildIndex() {
    return api.post('/blacklist/rebuild-index')
  },
  
  getStats() {
    return api.get('/blacklist/stats')
  }
}
