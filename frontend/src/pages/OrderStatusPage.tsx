import { useQuery } from '@tanstack/react-query'
import { useParams, useNavigate } from 'react-router-dom'
import { getOrder, getOrderTimeline } from '../api/orders'

const statusColors: Record<string, string> = {
  PENDING_PAYMENT: 'status-pending',
  PAID: 'status-paid',
  PREPARING: 'status-preparing',
  READY_FOR_PICKUP: 'status-preparing',
  PICKED_UP: 'status-preparing',
  DELIVERED: 'status-delivered',
  CANCELLED: 'error',
}

function OrderStatusPage() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()

  const { data: order, isLoading: orderLoading } = useQuery({
    queryKey: ['order', id],
    queryFn: () => getOrder(id!),
    enabled: !!id,
    refetchInterval: 3000, // Poll every 3 seconds
  })

  const { data: timeline, isLoading: timelineLoading } = useQuery({
    queryKey: ['timeline', id],
    queryFn: () => getOrderTimeline(id!),
    enabled: !!id,
    refetchInterval: 3000, // Poll every 3 seconds
  })

  if (orderLoading || timelineLoading) {
    return <div className="loading">Loading order details...</div>
  }

  if (!order) {
    return <div className="error">Order not found</div>
  }

  return (
    <div>
      <button className="btn btn-secondary back-button" onClick={() => navigate('/restaurants')}>
        ← Back to Restaurants
      </button>

      <div style={{ background: 'white', borderRadius: '8px', padding: '2rem', marginBottom: '2rem' }}>
        <h2>Order #{order.id.substring(0, 8)}</h2>
        <div style={{ marginTop: '1rem' }}>
          <span className={`status-badge ${statusColors[order.status]}`}>
            {order.status.replace(/_/g, ' ')}
          </span>
        </div>
        <p style={{ marginTop: '1rem', fontSize: '1.2rem' }}>
          Total: <strong>${order.totalAmount.toFixed(2)}</strong>
        </p>
      </div>

      <h2>Order Timeline</h2>
      <div className="timeline">
        {timeline?.map((event) => (
          <div key={event.id} className="timeline-item">
            <div className={`status-badge ${statusColors[event.status]}`}>
              {event.status.replace(/_/g, ' ')}
            </div>
            <p style={{ marginTop: '0.5rem' }}>{event.message}</p>
            <p style={{ marginTop: '0.5rem', color: '#999', fontSize: '0.85rem' }}>
              {new Date(event.timestamp).toLocaleString()}
            </p>
          </div>
        ))}
      </div>

      {order.status === 'DELIVERED' && (
        <div style={{ marginTop: '2rem', textAlign: 'center' }}>
          <button
            className="btn btn-primary"
            onClick={() => navigate('/restaurants')}
          >
            Order Again
          </button>
        </div>
      )}
    </div>
  )
}

export default OrderStatusPage
