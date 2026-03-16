import { apiClient } from './client'

export interface RegisterRequest {
  email: string
  password: string
  fullName: string
}

export interface LoginRequest {
  email: string
  password: string
}

export interface AuthResponse {
  token: string
  type: string
  userId: string
  email: string
  fullName: string
  role: string
}

export const register = async (request: RegisterRequest): Promise<AuthResponse> => {
  const response = await apiClient.post('/auth/register', request)
  return response.data
}

export const login = async (request: LoginRequest): Promise<AuthResponse> => {
  const response = await apiClient.post('/auth/login', request)
  return response.data
}
