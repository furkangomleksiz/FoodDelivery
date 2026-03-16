import { useQuery } from '@tanstack/react-query'
import { useNavigate, useParams } from 'react-router-dom'
import { getRestaurant, getRestaurantMenu } from '../api/restaurants'
import { useCartStore } from '../store/cartStore'

function RestaurantDetailsPage() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const addItem = useCartStore((state) => state.addItem)

  const { data: restaurant, isLoading: restaurantLoading } = useQuery({
    queryKey: ['restaurant', id],
    queryFn: () => getRestaurant(id!),
    enabled: !!id,
  })

  const { data: menuItems, isLoading: menuLoading } = useQuery({
    queryKey: ['menu', id],
    queryFn: () => getRestaurantMenu(id!),
    enabled: !!id,
  })

  if (restaurantLoading || menuLoading) {
    return <div className="loading">Loading menu...</div>
  }

  if (!restaurant || !menuItems) {
    return <div className="error">Restaurant not found</div>
  }

  return (
    <div>
      <button className="btn btn-secondary back-button" onClick={() => navigate('/restaurants')}>
        ← Back to Restaurants
      </button>

      <div style={{ background: 'white', borderRadius: '8px', padding: '2rem', marginBottom: '2rem' }}>
        <h2>{restaurant.name}</h2>
        <p style={{ color: '#666', marginTop: '0.5rem' }}>{restaurant.cuisine}</p>
        <p style={{ color: '#999', marginTop: '0.5rem' }}>{restaurant.description}</p>
      </div>

      <h2>Menu</h2>
      <div className="menu-items">
        {menuItems.map((item) => (
          <div key={item.id} className="menu-item">
            <div className="menu-item-info">
              <h3 className="menu-item-name">{item.name}</h3>
              <p className="menu-item-description">{item.description}</p>
              <p className="menu-item-price">${item.price.toFixed(2)}</p>
            </div>
            <button
              className="btn btn-primary"
              onClick={() => addItem(item, id!)}
              disabled={!item.available}
            >
              {item.available ? 'Add to Cart' : 'Unavailable'}
            </button>
          </div>
        ))}
      </div>
    </div>
  )
}

export default RestaurantDetailsPage
