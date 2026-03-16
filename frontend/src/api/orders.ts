import { apiClient } from './client'
import { Order, CreateOrderRequest, OrderTimeline } from '../types'

export const createOrder = async (request: CreateOrderRequest): Promise<Order> => {
  const response = await apiClient.post('/orders', request)
  return response.data
}

export const getOrder = async (id: string): Promise<Order> => {
  const response = await apiClient.get(`/orders/${id}`)
  return response.data
}

export const getOrderTimeline = async (id: string): Promise<OrderTimeline[]> => {
  const response = await apiClient.get(`/orders/${id}/timeline`)
  return response.data
}
