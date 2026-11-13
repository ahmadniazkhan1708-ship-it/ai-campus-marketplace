import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { adminOrderTotal, loadAdminOrders, type AdminOrder } from '../admin/orders.ts'
import { ApiError } from '../api/client.ts'
import { ApiFormError } from '../auth/ApiFormError.tsx'
import { formatPrice } from '../catalogue/catalogue.ts'
import { formatOrderDate } from '../orders/orders.ts'

export function AdminOrdersPage() {
  const [loaded, setLoaded] = useState<LoadedOrders | null>(null)
  const view = ordersView(loaded)

  useEffect(() => {
    let cancelled = false
    loadAdminOrders()
      .then((orders) => {
        if (!cancelled) {
          setLoaded({ status: 'ready', orders })
        }
      })
      .catch((caught: unknown) => {
        if (!cancelled) {
          setLoaded({ status: 'error', message: requestMessage(caught), error: caught })
        }
      })
    return () => {
      cancelled = true
    }
  }, [])

  return (
    <section className="page admin-page">
      <h1>Admin Orders</h1>
      {view.status === 'loading' ? <p>Loading orders…</p> : null}
      {view.status === 'error' ? <ApiFormError error={view.error} /> : null}
      {view.status === 'ready' && view.orders.length === 0 ? <p>No orders yet.</p> : null}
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

function OrderSummary({ order }: { order: AdminOrder }) {
  return (
    <li className="cart-item">
      <h2>
        <Link to={`/admin/orders/${order.id}`}>Order {order.id}</Link>
      </h2>
      <p>Student {order.student.displayName ?? 'Not provided'}</p>
      <p>Login identifier {order.student.loginIdentifier}</p>
      <p>Order date {formatOrderDate(order.createdAt)}</p>
      <p>Order status {order.status}</p>
      <p>Pickup point {order.pickupPoint}</p>
      <p>Total {formatPrice(adminOrderTotal(order))}</p>
      <p>Payment status {order.simulatedPaymentCompleted ? 'Simulated payment complete' : 'Unpaid'}</p>
    </li>
  )
}

type OrdersState =
  | { status: 'loading' }
  | { status: 'error'; message: string; error: unknown }
  | { status: 'ready'; orders: AdminOrder[] }

type LoadedOrders = { status: 'error'; message: string; error: unknown } | { status: 'ready'; orders: AdminOrder[] }

function ordersView(loaded: LoadedOrders | null): OrdersState {
  if (loaded === null) {
    return { status: 'loading' }
  }
  return loaded
}

function requestMessage(error: unknown): string {
  if (error instanceof ApiError || error instanceof Error) {
    return error.message
  }
  return 'Orders could not be loaded.'
}
