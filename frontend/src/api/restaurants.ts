import { apiClient } from './client'
import { Restaurant, MenuItem } from '../types'

export const getRestaurants = async (): Promise<Restaurant[]> => {
  const response = await apiClient.get('/restaurants')
  return response.data
}

export const getRestaurant = async (id: string): Promise<Restaurant> => {
  const response = await apiClient.get(`/restaurants/${id}`)
  return response.data
}

export const getRestaurantMenu = async (id: string): Promise<MenuItem[]> => {
  const response = await apiClient.get(`/restaurants/${id}/menu`)
  return response.data
}
