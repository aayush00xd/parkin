import axios from 'axios'

export const apiClient = axios.create({
  baseURL: '/api/v1',
  headers: { 'Content-Type': 'application/json' },
})

apiClient.interceptors.request.use((config) => {
  const accessToken = localStorage.getItem('parking_access_token')
  if (accessToken) config.headers.Authorization = `Bearer ${accessToken}`
  return config
})
