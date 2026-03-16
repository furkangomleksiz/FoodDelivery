import { create } from 'zustand'
import { CartItem, MenuItem } from '../types'

interface CartStore {
  items: CartItem[]
  restaurantId: string | null
  addItem: (item: MenuItem, restaurantId: string) => void
  removeItem: (itemId: string) => void
  updateQuantity: (itemId: string, quantity: number) => void
  clearCart: () => void
  getTotalAmount: () => number
}

export const useCartStore = create<CartStore>((set, get) => ({
  items: [],
  restaurantId: null,

  addItem: (item: MenuItem, restaurantId: string) => {
    const { items, restaurantId: currentRestaurantId } = get()

    // Clear cart if switching restaurants
    if (currentRestaurantId && currentRestaurantId !== restaurantId) {
      if (!confirm('Adding items from a different restaurant will clear your current cart. Continue?')) {
        return
      }
      set({ items: [], restaurantId })
    }

    const existingItem = items.find((i) => i.id === item.id)

    if (existingItem) {
      set({
        items: items.map((i) =>
          i.id === item.id ? { ...i, quantity: i.quantity + 1 } : i
        ),
      })
    } else {
      set({
        items: [...items, { ...item, quantity: 1 }],
        restaurantId,
      })
    }
  },

  removeItem: (itemId: string) => {
    const { items } = get()
    const newItems = items.filter((i) => i.id !== itemId)
    set({
      items: newItems,
      restaurantId: newItems.length === 0 ? null : get().restaurantId,
    })
  },

  updateQuantity: (itemId: string, quantity: number) => {
    const { items } = get()
    if (quantity <= 0) {
      get().removeItem(itemId)
      return
    }
    set({
      items: items.map((i) => (i.id === itemId ? { ...i, quantity } : i)),
    })
  },

  clearCart: () => {
    set({ items: [], restaurantId: null })
  },

  getTotalAmount: () => {
    const { items } = get()
    return items.reduce((total, item) => total + item.price * item.quantity, 0)
  },
}))
