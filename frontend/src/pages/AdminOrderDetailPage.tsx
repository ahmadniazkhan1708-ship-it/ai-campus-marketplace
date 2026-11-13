import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { adminLineSubtotal, adminOrderTotal, loadAdminOrder, markReadyForPickup, type AdminOrder } from '../admin/orders.ts'
import { ApiError } from '../api/client.ts'
import { ApiFormError } from '../auth/ApiFormError.tsx'
import { formatPrice } from '../catalogue/catalogue.ts'
import { formatOrderDate } from '../orders/orders.ts'

export function AdminOrderDetailPage() {
  const { orderId: rawOrderId } = useParams()
  const orderId = parseRouteId(rawOrderId)
  const [loaded, setLoaded] = useState<LoadedOrder | null>(null)
  const [confirming, setConfirming] = useState(false)
  const [pending, setPending] = useState(false)
  const [notice, setNotice] = useState<string | null>(null)
  const [error, setError] = useState<unknown>(null)
  const view = orderView(orderId, loaded)

  useEffect(() => {
    if (orderId === null) {
      return
    }
    let cancelled = false
    loadAdminOrder(orderId)
      .then((order) => {
        if (!cancelled) {
          setLoaded({ orderId, status: 'ready', order })
        }
      })
      .catch((caught: unknown) => {
        if (!cancelled) {
          setLoaded({ orderId, status: 'error', message: requestMessage(caught), error: caught })
        }
      })
    return () => {
      cancelled = true
    }
  }, [orderId])

  async function onReady() {
    if (view.status !== 'ready' || pending) {
      return
    }
    setError(null)
    setNotice(null)
    setPending(true)
    try {
      const updated = await markReadyForPickup(view.order.id)
      setLoaded({ orderId: updated.id, status: 'ready', order: updated })
      setConfirming(false)
      if (updated.status === 'READY_FOR_PICKUP') {
        setNotice('This order is READY_FOR_PICKUP. The student can now collect it and confirm receipt.')
      } else {
        setError(new Error('The order was not marked ready for pickup.'))
      }
    } catch (caught) {
      setError(caught)
    } finally {
      setPending(false)
    }
  }

  return (
    <section className="page admin-page">
      <h1>Admin Order</h1>
      <p>
        <Link to="/admin/orders">Admin Orders</Link>
      </p>
      {orderId === null ? (
        <>
          <h2>Order not found</h2>
          <p>This order does not exist.</p>
        </>
      ) : null}
      {orderId !== null && view.status === 'loading' ? <p>Loading order…</p> : null}
      {orderId !== null && view.status === 'error' ? <ApiFormError error={view.error} /> : null}
      {orderId !== null && view.status === 'ready' ? (
        <OrderDetails
          order={view.order}
          confirming={confirming}
          pending={pending}
          notice={notice}
          error={error}
          onAsk={() => setConfirming(true)}
          onKeep={() => setConfirming(false)}
          onReady={() => void onReady()}
        />
      ) : null}
    </section>
  )
}

function OrderDetails({
  order,
  confirming,
  pending,
  notice,
  error,
  onAsk,
  onKeep,
  onReady,
}: {
  order: AdminOrder
  confirming: boolean
  pending: boolean
  notice: string | null
  error: unknown
  onAsk: () => void
  onKeep: () => void
  onReady: () => void
}) {
  const canReady = order.status === 'CONFIRMED' && order.simulatedPaymentCompleted

  return (
    <>
      <p>Order ID {order.id}</p>
      <p>Student {order.student.displayName ?? 'Not provided'}</p>
      <p>Login identifier {order.student.loginIdentifier}</p>
      <p>Order date {formatOrderDate(order.createdAt)}</p>
      <p>Order status {order.status}</p>
      <p>Pickup point {order.pickupPoint}</p>
      {order.remark !== null && order.remark.trim() !== '' ? <p>Remark {order.remark}</p> : null}
      <ul className="cart-list">
        {order.items.map((item) => (
          <li className="cart-item" key={item.id}>
            <h2>{item.productNameSnapshot}</h2>
            <p>Quantity {item.quantity}</p>
            <p>Unit price {formatPrice(item.unitPriceSnapshot)}</p>
            <p>Subtotal {formatPrice(adminLineSubtotal(item))}</p>
          </li>
        ))}
      </ul>
      <p className="cart-total">Total {formatPrice(adminOrderTotal(order))}</p>
      <p>Payment status {order.simulatedPaymentCompleted ? 'Simulated payment complete' : 'Unpaid'}</p>
      {notice !== null ? <p className="form-note">{notice}</p> : null}
      <ApiFormError error={error} />
      {canReady ? (
        <div className="order-actions">
          {confirming ? (
            <>
              <p>Mark this paid order ready for pickup?</p>
              <button type="button" onClick={onReady} disabled={pending}>
                {pending ? 'Updating…' : 'Mark ready for pickup'}
              </button>
              <button type="button" onClick={onKeep} disabled={pending}>
                Keep current status
              </button>
            </>
          ) : (
            <button type="button" onClick={onAsk} disabled={pending}>
              Mark ready for pickup
            </button>
          )}
        </div>
      ) : null}
    </>
  )
}

type OrderState =
  | { status: 'absent' }
  | { status: 'loading' }
  | { status: 'error'; message: string; error: unknown }
  | { status: 'ready'; order: AdminOrder }

type LoadedOrder =
  | { orderId: number; status: 'error'; message: string; error: unknown }
  | { orderId: number; status: 'ready'; order: AdminOrder }

function orderView(orderId: number | null, loaded: LoadedOrder | null): OrderState {
  if (orderId === null) {
    return { status: 'absent' }
  }
  if (loaded === null || loaded.orderId !== orderId) {
    return { status: 'loading' }
  }
  return loaded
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
