import { useNavigate } from 'react-router-dom'
import { useCartStore } from '../store/cartStore'
import { useAuthStore } from '../store/authStore'

function Header() {
  const navigate = useNavigate()
  const items = useCartStore((state) => state.items)
  const itemCount = items.reduce((sum, item) => sum + item.quantity, 0)
  const { user, logout, isAuthenticated } = useAuthStore()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <header className="header">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h1 onClick={() => navigate('/restaurants')} style={{ cursor: 'pointer' }}>
          Food Delivery
        </h1>
        
        <div style={{ display: 'flex', gap: '1rem', alignItems: 'center' }}>
          {isAuthenticated() && (
            <span style={{ color: 'white' }}>Welcome, {user?.fullName}</span>
          )}
          
          {itemCount > 0 && (
            <button
              className="btn btn-primary"
              onClick={() => navigate('/checkout')}
              style={{ background: 'white', color: '#ff6b6b' }}
            >
              Cart ({itemCount})
            </button>
          )}
          
          {isAuthenticated() ? (
            <button
              className="btn btn-primary"
              onClick={handleLogout}
              style={{ background: 'rgba(255,255,255,0.2)' }}
            >
              Logout
            </button>
          ) : (
            <button
              className="btn btn-primary"
              onClick={() => navigate('/login')}
              style={{ background: 'white', color: '#ff6b6b' }}
            >
              Login
            </button>
          )}
        </div>
      </div>
    </header>
  )
}

export default Header
