import { create } from 'zustand'
import { persist } from 'zustand/middleware'

interface AuthUser {
  userId: string
  email: string
  fullName: string
  role: string
  token: string
}

interface AuthStore {
  user: AuthUser | null
  setUser: (user: AuthUser | null) => void
  logout: () => void
  isAuthenticated: () => boolean
  getToken: () => string | null
}

export const useAuthStore = create<AuthStore>()(
  persist(
    (set, get) => ({
      user: null,

      setUser: (user) => set({ user }),

      logout: () => {
        set({ user: null })
      },

      isAuthenticated: () => {
        return get().user !== null
      },

      getToken: () => {
        return get().user?.token || null
      },
    }),
    {
      name: 'auth-storage',
    }
  )
)
