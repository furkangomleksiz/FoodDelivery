export interface Restaurant {
  id: string
  name: string
  description: string
  cuisine: string
  imageUrl: string
  active: boolean
  createdAt: string
}

export interface MenuItem {
  id: string
  name: string
  description: string
  price: number
  imageUrl: string
  available: boolean
}

export interface OrderItem {
  menuItemId: string
  quantity: number
  price: number
}

export interface CreateOrderRequest {
  restaurantId: string
  items: OrderItem[]
}

export interface Order {
  id: string
  restaurantId: string
  status: OrderStatus
  totalAmount: number
  createdAt: string
  updatedAt: string
  items: OrderItemResponse[]
}

export interface OrderItemResponse {
  id: string
  menuItemId: string
  quantity: number
  price: number
}

export type OrderStatus =
  | 'PENDING_PAYMENT'
  | 'PAID'
  | 'PREPARING'
  | 'READY_FOR_PICKUP'
  | 'PICKED_UP'
  | 'DELIVERED'
  | 'CANCELLED'

export interface OrderTimeline {
  id: string
  status: OrderStatus
  message: string
  timestamp: string
}

export interface CartItem extends MenuItem {
  quantity: number
}
