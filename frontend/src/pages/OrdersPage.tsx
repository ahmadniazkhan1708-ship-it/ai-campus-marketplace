import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { ApiError } from '../api/client.ts'
import { useAuth } from '../auth/AuthContext.ts'
import { formatPrice } from '../catalogue/catalogue.ts'
import { formatOrderDate, loadOrders, orderTotal, type Order } from '../orders/orders.ts'

export function OrdersPage() {
  const { user } = useAuth()
  const userId = user?.role === 'STUDENT_SHOPPER' ? user.id : null
  const [loaded, setLoaded] = useState<LoadedOrders | null>(null)
  const view = ordersView(userId, loaded)

  useEffect(() => {
    if (userId === null) {
      return
    }
    let cancelled = false
    loadOrders(userId)
      .then((orders) => {
        if (!cancelled) {
          setLoaded({ userId, status: 'ready', orders })
        }
      })
      .catch((caught: unknown) => {
        if (!cancelled) {
          setLoaded({ userId, status: 'error', message: requestMessage(caught) })
        }
      })
    return () => {
      cancelled = true
    }
  }, [userId])

  if (userId === null || view.status === 'absent') {
    return null
  }

  return (
    <section className="page">
      <h1>My Orders</h1>
      {view.status === 'loading' ? <p>Loading orders…</p> : null}
      {view.status === 'error' ? (
        <p className="form-error" role="alert">
          {view.message}
        </p>
      ) : null}
      {view.status === 'ready' && view.orders.length === 0 ? (
        <>
          <p>You have no orders yet.</p>
          <p>
            <Link to="/">Browse products</Link>
          </p>
        </>
      ) : null}
      {view.status === 'ready' && view.orders.length > 0 ? (
        <ul className="cart-list">
          {view.orders.map((order) => (
            <OrderSummary key={order.id} order={order} />
          ))}
        </ul>
      ) : null}
    </section>
  )
}

function OrderSummary({ order }: { order: Order }) {
  return (
    <li className="cart-item">
      <h2>
        <Link to={`/orders/${order.id}`}>Order {order.id}</Link>
      </h2>
      <p>Order date {formatOrderDate(order.createdAt)}</p>
      <p>Order status {order.status}</p>
      <p>Pickup point {order.pickupPoint}</p>
      <p>Total {formatPrice(orderTotal(order))}</p>
      <p>Payment status {paymentStatus(order)}</p>
    </li>
  )
}

function paymentStatus(order: Order): string {
  return order.simulatedPaymentCompleted ? 'Simulated payment complete' : 'Unpaid'
}

type OrdersState =
  | { status: 'absent' }
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'ready'; orders: Order[] }

type LoadedOrders =
  | { userId: number; status: 'error'; message: string }
  | { userId: number; status: 'ready'; orders: Order[] }

function ordersView(userId: number | null, loaded: LoadedOrders | null): OrdersState {
  if (userId === null) {
    return { status: 'absent' }
  }
  if (loaded === null || loaded.userId !== userId) {
    return { status: 'loading' }
  }
  if (loaded.status === 'error') {
    return { status: 'error', message: loaded.message }
  }
  return { status: 'ready', orders: loaded.orders }
}

function requestMessage(error: unknown): string {
  if (error instanceof ApiError || error instanceof Error) {
    return error.message
  }
  return 'Orders could not be loaded.'
}
