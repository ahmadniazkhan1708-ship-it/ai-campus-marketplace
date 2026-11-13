import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { ApiError } from '../api/client.ts'
import { ApiFormError } from '../auth/ApiFormError.tsx'
import { useAuth } from '../auth/AuthContext.ts'
import { formatPrice } from '../catalogue/catalogue.ts'
import { loadOrder, orderLineSubtotal, orderTotal, payOrder, type Order } from '../orders/orders.ts'

export function PaymentPage() {
  const { orderId: rawOrderId } = useParams()
  const orderId = parseRouteId(rawOrderId)
  const { user } = useAuth()
  const userId = user?.role === 'STUDENT_SHOPPER' ? user.id : null
  const [loaded, setLoaded] = useState<LoadedOrder | null>(null)
  const [paying, setPaying] = useState(false)
  const [error, setError] = useState<unknown>(null)
  const view = orderView(userId, orderId, loaded)

  useEffect(() => {
    if (userId === null || orderId === null) {
      return
    }
    let cancelled = false
    loadOrder(userId, orderId)
      .then((order) => {
        if (!cancelled) {
          setLoaded({ userId, orderId, status: 'ready', order })
        }
      })
      .catch((caught: unknown) => {
        if (!cancelled) {
          setLoaded({ userId, orderId, status: 'error', message: requestMessage(caught) })
        }
      })
    return () => {
      cancelled = true
    }
  }, [userId, orderId])

  async function onPay() {
    if (user?.role !== 'STUDENT_SHOPPER' || view.status !== 'ready' || paying) {
      return
    }
    if (view.order.status !== 'PENDING' || view.order.simulatedPaymentCompleted) {
      return
    }
    setError(null)
    setPaying(true)
    try {
      const updated = await payOrder(user.id, view.order.id)
      setLoaded({ userId: user.id, orderId: updated.id, status: 'ready', order: updated })
      if (updated.status !== 'CONFIRMED' || !updated.simulatedPaymentCompleted) {
        setError(new Error('Payment was not confirmed.'))
      }
    } catch (caught) {
      setError(caught)
    } finally {
      setPaying(false)
    }
  }

  if (userId === null) {
    return null
  }

  return (
    <section className="page">
      <h1>Payment</h1>
      {orderId === null ? (
        <>
          <h2>Order not found</h2>
          <p>This order does not exist.</p>
        </>
      ) : null}
      {orderId !== null && view.status === 'loading' ? <p>Loading order…</p> : null}
      {orderId !== null && view.status === 'error' ? (
        <p className="form-error" role="alert">
          {view.message}
        </p>
      ) : null}
      {orderId !== null && view.status === 'ready' ? (
        <OrderReview
          order={view.order}
          paying={paying}
          error={error}
          onPay={() => void onPay()}
        />
      ) : null}
    </section>
  )
}

function OrderReview({
  order,
  paying,
  error,
  onPay,
}: {
  order: Order
  paying: boolean
  error: unknown
  onPay: () => void
}) {
  const payable = order.status === 'PENDING' && !order.simulatedPaymentCompleted
  const confirmed = order.status === 'CONFIRMED' && order.simulatedPaymentCompleted

  return (
    <>
      <p>Order ID {order.id}</p>
      <p>Order status {order.status}</p>
      <p>Pickup point {order.pickupPoint}</p>
      {order.remark !== null && order.remark.trim() !== '' ? <p>Remark {order.remark}</p> : null}
      <p>Payment status {order.simulatedPaymentCompleted ? 'Simulated payment complete' : 'Unpaid'}</p>
      <ul className="cart-list">
        {order.items.map((item) => (
          <li className="cart-item" key={item.id}>
            <h2>{item.productNameSnapshot}</h2>
            <p>Unit price {formatPrice(item.unitPriceSnapshot)}</p>
            <p>Quantity {item.quantity}</p>
            <p>Subtotal {formatPrice(orderLineSubtotal(item))}</p>
          </li>
        ))}
      </ul>
      <p className="cart-total">Total {formatPrice(orderTotal(order))}</p>
      {payable ? (
        <>
          <p className="form-note">This confirms a simulated payment. No money is transferred.</p>
          <button type="button" onClick={onPay} disabled={paying}>
            {paying ? 'Confirming…' : 'Confirm Simulated Payment'}
          </button>
        </>
      ) : null}
      {confirmed ? (
        <p className="form-note">Simulated payment is complete. No money was transferred.</p>
      ) : null}
      <ApiFormError error={error} />
      <p>
        <Link to="/orders">My Orders</Link>
      </p>
    </>
  )
}

type OrderState =
  | { status: 'absent' }
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'ready'; order: Order }

type LoadedOrder =
  | { userId: number; orderId: number; status: 'error'; message: string }
  | { userId: number; orderId: number; status: 'ready'; order: Order }

function orderView(userId: number | null, orderId: number | null, loaded: LoadedOrder | null): OrderState {
  if (userId === null || orderId === null) {
    return { status: 'absent' }
  }
  if (loaded === null || loaded.userId !== userId || loaded.orderId !== orderId) {
    return { status: 'loading' }
  }
  if (loaded.status === 'error') {
    return { status: 'error', message: loaded.message }
  }
  return { status: 'ready', order: loaded.order }
}

function parseRouteId(value: string | undefined): number | null {
  if (value === undefined || !/^[1-9]\d*$/.test(value)) {
    return null
  }
  const parsed = Number(value)
  return Number.isSafeInteger(parsed) ? parsed : null
}

function requestMessage(error: unknown): string {
  if (error instanceof ApiError || error instanceof Error) {
    return error.message
  }
  return 'The order could not be loaded.'
}
