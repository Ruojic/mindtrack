import api from '../utils/api'

export function login(data) {
  return api.post('/user/login', data)
}

export function register(data) {
  return api.post('/user/register', data)
}

export function getPatients() {
  return api.get('/patients')
}

export function createPatient(data) {
  return api.post('/patients', data)
}

export function updatePatient(id, data) {
  return api.put(`/patients/${id}`, data)
}

export function deletePatient(id) {
  return api.delete(`/patients/${id}`)
}

export function getTags(patientId, type) {
  return api.get('/tags', { params: { patientId, type } })
}

export function createTag(data) {
  return api.post('/tags', data)
}

export function updateTag(id, name) {
  return api.put(`/tags/${id}`, { name })
}

export function deleteTag(id) {
  return api.delete(`/tags/${id}`)
}

export function getEpisodes(patientId, params) {
  return api.get(`/patients/${patientId}/episodes`, { params })
}

export function getEpisode(patientId, id) {
  return api.get(`/patients/${patientId}/episodes/${id}`)
}

export function createEpisode(patientId, data) {
  return api.post(`/patients/${patientId}/episodes`, data)
}

export function updateEpisode(patientId, id, data) {
  return api.put(`/patients/${patientId}/episodes/${id}`, data)
}

export function deleteEpisode(patientId, id) {
  return api.delete(`/patients/${patientId}/episodes/${id}`)
}

export function getAnalysis(patientId, params) {
  return api.get(`/patients/${patientId}/episodes/analysis`, { params })
}

export function getEnums() {
  return api.get('/enums')
}
