import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { ApiError } from '../api/client.ts'
import { ApiFormError } from '../auth/ApiFormError.tsx'
import { useAuth } from '../auth/AuthContext.ts'
import { formatPrice } from '../catalogue/catalogue.ts'
import {
  cancelOrder,
  formatOrderDate,
  loadOrder,
  orderLineSubtotal,
  orderTotal,
  receiveOrder,
  type Order,
} from '../orders/orders.ts'

export function OrderDetailPage() {
  const { orderId: rawOrderId } = useParams()
  const orderId = parseRouteId(rawOrderId)
  const { user } = useAuth()
  const userId = user?.role === 'STUDENT_SHOPPER' ? user.id : null
  const [loaded, setLoaded] = useState<LoadedOrder | null>(null)
  const [pending, setPending] = useState<'cancel' | 'receive' | null>(null)
  const [confirming, setConfirming] = useState<'cancel' | 'receive' | null>(null)
  const [notice, setNotice] = useState<string | null>(null)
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

  function storeOrder(order: Order) {
    if (userId === null || orderId === null) {
      return
    }
    setLoaded({ userId, orderId, status: 'ready', order })
  }

  async function onCancel() {
    if (user?.role !== 'STUDENT_SHOPPER' || view.status !== 'ready' || pending !== null) {
      return
    }
    setError(null)
    setNotice(null)
    setPending('cancel')
    try {
      const updated = await cancelOrder(user.id, view.order.id)
      storeOrder(updated)
      setConfirming(null)
      if (updated.status === 'CANCELLED') {
        setNotice('This order is CANCELLED. The unpaid reservation has been released.')
      } else {
        setError(new Error('The order was not cancelled.'))
      }
    } catch (caught) {
      setError(caught)
    } finally {
      setPending(null)
    }
  }

  async function onReceive() {
    if (user?.role !== 'STUDENT_SHOPPER' || view.status !== 'ready' || pending !== null) {
      return
    }
    setError(null)
    setNotice(null)
    setPending('receive')
    try {
      const updated = await receiveOrder(user.id, view.order.id)
      storeOrder(updated)
      setConfirming(null)
      if (updated.status === 'COMPLETED') {
        setNotice('Receipt confirmed. This order is COMPLETED.')
      } else {
        setError(new Error('The order was not marked received.'))
      }
    } catch (caught) {
      setError(caught)
    } finally {
      setPending(null)
    }
  }

  if (userId === null) {
    return null
  }

  return (
    <section className="page">
      <h1>Order</h1>
      <p>
        <Link to="/orders">My Orders</Link>
      </p>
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
        <>
          <p>Order ID {view.order.id}</p>
          <p>Order date {formatOrderDate(view.order.createdAt)}</p>
          <p>Order status {view.order.status}</p>
          <p>Pickup point {view.order.pickupPoint}</p>
          {view.order.remark !== null && view.order.remark.trim() !== '' ? <p>Remark {view.order.remark}</p> : null}
          <ul className="cart-list">
            {view.order.items.map((item) => (
              <li className="cart-item" key={item.id}>
                <h2>{item.productNameSnapshot}</h2>
                <p>Quantity {item.quantity}</p>
                <p>Unit price {formatPrice(item.unitPriceSnapshot)}</p>
                <p>Subtotal {formatPrice(orderLineSubtotal(item))}</p>
              </li>
            ))}
          </ul>
          <p className="cart-total">Total {formatPrice(orderTotal(view.order))}</p>
          <p>Payment status {view.order.simulatedPaymentCompleted ? 'Simulated payment complete' : 'Unpaid'}</p>
          {notice !== null ? <p className="form-note">{notice}</p> : null}
          <ApiFormError error={error} />
          <OrderActions
            order={view.order}
            pending={pending}
            confirming={confirming}
            onAskCancel={() => setConfirming('cancel')}
            onAskReceive={() => setConfirming('receive')}
            onKeep={() => setConfirming(null)}
            onCancel={() => void onCancel()}
            onReceive={() => void onReceive()}
          />
        </>
      ) : null}
    </section>
  )
}

function OrderActions({
  order,
  pending,
  confirming,
  onAskCancel,
  onAskReceive,
  onKeep,
  onCancel,
  onReceive,
}: {
  order: Order
  pending: 'cancel' | 'receive' | null
  confirming: 'cancel' | 'receive' | null
  onAskCancel: () => void
  onAskReceive: () => void
  onKeep: () => void
  onCancel: () => void
  onReceive: () => void
}) {
  const canCancel = order.status === 'PENDING' && !order.simulatedPaymentCompleted
  const canReceive = order.status === 'READY_FOR_PICKUP' && order.simulatedPaymentCompleted
  if (!canCancel && !canReceive) {
    return null
  }

  return (
    <div className="order-actions">
      {canCancel && confirming !== 'cancel' ? (
        <button type="button" onClick={onAskCancel} disabled={pending !== null}>
          Cancel order
        </button>
      ) : null}
      {canCancel && confirming === 'cancel' ? (
        <>
          <p>Cancel this unpaid order? The reservation will be released.</p>
          <button type="button" onClick={onCancel} disabled={pending !== null}>
            {pending === 'cancel' ? 'Cancelling…' : 'Confirm cancellation'}
          </button>
          <button type="button" onClick={onKeep} disabled={pending !== null}>
            Keep order
          </button>
        </>
      ) : null}
      {canReceive && confirming !== 'receive' ? (
        <button type="button" onClick={onAskReceive} disabled={pending !== null}>
          Confirm receipt
        </button>
      ) : null}
      {canReceive && confirming === 'receive' ? (
        <>
          <p>Confirm that you have received this order?</p>
          <button type="button" onClick={onReceive} disabled={pending !== null}>
            {pending === 'receive' ? 'Confirming…' : 'Confirm receipt'}
          </button>
          <button type="button" onClick={onKeep} disabled={pending !== null}>
            Keep order
          </button>
        </>
      ) : null}
    </div>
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
  if (loaded.order.userId !== userId) {
    return { status: 'error', message: 'Order does not belong to this user' }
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
