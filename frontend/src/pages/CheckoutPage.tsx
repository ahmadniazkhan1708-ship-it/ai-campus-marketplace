import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { ApiError } from '../api/client.ts'
import { ApiFormError } from '../auth/ApiFormError.tsx'
import { useAuth } from '../auth/AuthContext.ts'
import { formatPrice } from '../catalogue/catalogue.ts'
import { cartTotal, lineSubtotal, loadCart, type Cart } from '../cart/cart.ts'
import { checkoutOrder } from '../orders/orders.ts'

export function CheckoutPage() {
  const { user } = useAuth()
  const navigate = useNavigate()
  const userId = user?.role === 'STUDENT_SHOPPER' ? user.id : null
  const [loaded, setLoaded] = useState<LoadedCart | null>(null)
  const [pickupPoint, setPickupPoint] = useState('')
  const [remark, setRemark] = useState('')
  const [error, setError] = useState<unknown>(null)
  const [pending, setPending] = useState(false)
  const view = cartView(userId, loaded)

  useEffect(() => {
    if (userId === null) {
      return
    }
    let cancelled = false
    loadCart(userId)
      .then((cart) => {
        if (!cancelled) {
          setLoaded({ userId, status: 'ready', cart })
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

  async function onCheckout() {
    if (user?.role !== 'STUDENT_SHOPPER' || view.status !== 'ready' || view.cart.items.length === 0) {
      return
    }
    const point = pickupPoint.trim()
    if (point.length === 0) {
      setError(new Error('Pickup point is required'))
      return
    }
    setError(null)
    setPending(true)
    try {
      const order = await checkoutOrder(user.id, point, remark)
      if (order.status !== 'PENDING' || order.simulatedPaymentCompleted) {
        setError(new Error('The order was not created as a pending unpaid order.'))
        return
      }
      await navigate(`/orders/${order.id}/payment`)
    } catch (caught) {
      setError(caught)
    } finally {
      setPending(false)
    }
  }

  if (userId === null || view.status === 'absent') {
    return null
  }

  return (
    <section className="page">
      <h1>Checkout</h1>
      <p>
        <Link to="/cart">Back to cart</Link>
      </p>
      {view.status === 'loading' ? <p>Loading cart…</p> : null}
      {view.status === 'error' ? (
        <p className="form-error" role="alert">
          {view.message}
        </p>
      ) : null}
      {view.status === 'ready' && view.cart.items.length === 0 ? (
        <p>Your cart is empty. Add a product before checkout.</p>
      ) : null}
      {view.status === 'ready' && view.cart.items.length > 0 ? (
        <>
          <CartReview cart={view.cart} />
          <form
            className="auth-form"
            onSubmit={(event) => {
              event.preventDefault()
              void onCheckout()
            }}
          >
            <label htmlFor="pickup-point">Pickup point</label>
            <input
              id="pickup-point"
              name="pickupPoint"
              value={pickupPoint}
              onChange={(event) => setPickupPoint(event.target.value)}
              required
            />
            <label htmlFor="order-remark">Order remark</label>
            <textarea
              id="order-remark"
              name="remark"
              value={remark}
              onChange={(event) => setRemark(event.target.value)}
            />
            <p className="form-note">Placing the order does not start payment.</p>
            <ApiFormError error={error} />
            <button type="submit" disabled={pending}>
              {pending ? 'Placing order…' : 'Place order'}
            </button>
          </form>
        </>
      ) : null}
    </section>
  )
}

function CartReview({ cart }: { cart: Cart }) {
  return (
    <>
      <ul className="cart-list">
        {cart.items.map((item) => (
          <li className="cart-item" key={item.id}>
            <h2>{item.productName}</h2>
            <p>Unit price {formatPrice(item.unitPrice)}</p>
            <p>Quantity {item.quantity}</p>
            <p>Subtotal {formatPrice(lineSubtotal(item))}</p>
          </li>
        ))}
      </ul>
      <p className="cart-total">Total {formatPrice(cartTotal(cart))}</p>
    </>
  )
}

type CartState =
  | { status: 'absent' }
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'ready'; cart: Cart }

type LoadedCart =
  | { userId: number; status: 'error'; message: string }
  | { userId: number; status: 'ready'; cart: Cart }

function cartView(userId: number | null, loaded: LoadedCart | null): CartState {
  if (userId === null) {
    return { status: 'absent' }
  }
  if (loaded === null || loaded.userId !== userId) {
    return { status: 'loading' }
  }
  if (loaded.status === 'error') {
    return { status: 'error', message: loaded.message }
  }
  return { status: 'ready', cart: loaded.cart }
}

function requestMessage(error: unknown): string {
  if (error instanceof ApiError || error instanceof Error) {
    return error.message
  }
  return 'The cart could not be loaded.'
}
