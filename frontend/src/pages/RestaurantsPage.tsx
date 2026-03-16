import { useQuery } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import { getRestaurants } from '../api/restaurants'

function RestaurantsPage() {
  const navigate = useNavigate()
  const { data: restaurants, isLoading, error } = useQuery({
    queryKey: ['restaurants'],
    queryFn: getRestaurants,
  })

  if (isLoading) {
    return <div className="loading">Loading restaurants...</div>
  }

  if (error) {
    return <div className="error">Failed to load restaurants. Please try again later.</div>
  }

  return (
    <div>
      <h2>Choose a Restaurant</h2>
      <div className="restaurant-grid">
        {restaurants?.map((restaurant) => (
          <div
            key={restaurant.id}
            className="restaurant-card"
            onClick={() => navigate(`/restaurants/${restaurant.id}`)}
          >
            <img
              src={restaurant.imageUrl}
              alt={restaurant.name}
              className="restaurant-image"
            />
            <div className="restaurant-info">
              <h3 className="restaurant-name">{restaurant.name}</h3>
              <p className="restaurant-cuisine">{restaurant.cuisine}</p>
              <p className="restaurant-description">{restaurant.description}</p>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}

export default RestaurantsPage
