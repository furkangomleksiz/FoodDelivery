import { useMutation } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import { createOrder } from '../api/orders'
import { useCartStore } from '../store/cartStore'

function CheckoutPage() {
  const navigate = useNavigate()
  const { items, restaurantId, clearCart, removeItem, updateQuantity, getTotalAmount } = useCartStore()

  const createOrderMutation = useMutation({
    mutationFn: createOrder,
    onSuccess: (order) => {
      clearCart()
      navigate(`/orders/${order.id}`)
    },
  })

  const handlePlaceOrder = () => {
    if (!restaurantId) return

    const orderRequest = {
      restaurantId,
      items: items.map((item) => ({
        menuItemId: item.id,
        quantity: item.quantity,
        price: item.price,
      })),
    }

    createOrderMutation.mutate(orderRequest)
  }

  if (items.length === 0) {
    return (
      <div className="empty-state">
        <h2>Your cart is empty</h2>
        <p>Add some delicious items to get started!</p>
        <button className="btn btn-primary" onClick={() => navigate('/restaurants')}>
          Browse Restaurants
        </button>
      </div>
    )
  }

  return (
    <div>
      <h2>Checkout</h2>
      <div className="cart">
        {items.map((item) => (
          <div key={item.id} className="cart-item">
            <div>
              <h3>{item.name}</h3>
              <p style={{ color: '#666' }}>${item.price.toFixed(2)} each</p>
            </div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <button
                  className="btn btn-secondary"
                  onClick={() => updateQuantity(item.id, item.quantity - 1)}
                >
                  -
                </button>
                <span style={{ minWidth: '2rem', textAlign: 'center' }}>{item.quantity}</span>
                <button
                  className="btn btn-secondary"
                  onClick={() => updateQuantity(item.id, item.quantity + 1)}
                >
                  +
                </button>
              </div>
              <span style={{ fontWeight: 600, minWidth: '4rem', textAlign: 'right' }}>
                ${(item.price * item.quantity).toFixed(2)}
              </span>
              <button
                className="btn btn-secondary"
                onClick={() => removeItem(item.id)}
              >
                Remove
              </button>
            </div>
          </div>
        ))}

        <div className="cart-total">
          <span>Total:</span>
          <span>${getTotalAmount().toFixed(2)}</span>
        </div>

        <button
          className="btn btn-primary"
          style={{ width: '100%', marginTop: '1rem', padding: '1rem' }}
          onClick={handlePlaceOrder}
          disabled={createOrderMutation.isPending}
        >
          {createOrderMutation.isPending ? 'Placing Order...' : 'Place Order'}
        </button>

        {createOrderMutation.isError && (
          <div className="error" style={{ marginTop: '1rem' }}>
            Failed to place order. Please try again.
          </div>
        )}
      </div>
    </div>
  )
}

export default CheckoutPage
