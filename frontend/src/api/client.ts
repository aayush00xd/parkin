import axios from 'axios'

export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api/v1',
  headers: { 'Content-Type': 'application/json' },
})

apiClient.interceptors.request.use((config) => {
  const accessToken = localStorage.getItem('parking_access_token')
  if (accessToken) config.headers.Authorization = `Bearer ${accessToken}`
  return config
})
