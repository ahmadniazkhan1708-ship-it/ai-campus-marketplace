import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { ApiError } from '../api/client.ts'
import { ApiFormError } from '../auth/ApiFormError.tsx'
import { useAuth } from '../auth/AuthContext.ts'
import { formatPrice } from '../catalogue/catalogue.ts'
import {
  cartTotal,
  lineSubtotal,
  loadCart,
  parseQuantity,
  removeCartItem,
  updateCartItem,
  type Cart,
  type CartItem,
} from '../cart/cart.ts'

export function CartPage() {
  const { user } = useAuth()
  const userId = user?.role === 'STUDENT_SHOPPER' ? user.id : null
  const [loaded, setLoaded] = useState<LoadedCart | null>(null)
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
      .catch((error: unknown) => {
        if (!cancelled) {
          setLoaded({ userId, status: 'error', message: requestMessage(error) })
        }
      })
    return () => {
      cancelled = true
    }
  }, [userId])

  function replaceCart(cart: Cart) {
    if (userId === null) {
      return
    }
    setLoaded({ userId, status: 'ready', cart })
  }

  async function refreshCart() {
    if (userId === null) {
      return
    }
    const cart = await loadCart(userId)
    setLoaded({ userId, status: 'ready', cart })
  }

  if (userId === null || view.status === 'absent') {
    return null
  }

  return (
    <section className="page">
      <h1>Cart</h1>
      {view.status === 'loading' ? <p>Loading cart…</p> : null}
      {view.status === 'error' ? (
        <p className="form-error" role="alert">
          {view.message}
        </p>
      ) : null}
      {view.status === 'ready' && view.cart.items.length === 0 ? (
        <>
          <p>Your cart is empty.</p>
          <p>
            <Link to="/">Browse products</Link>
          </p>
        </>
      ) : null}
      {view.status === 'ready' && view.cart.items.length > 0 ? (
        <>
          <ul className="cart-list">
            {view.cart.items.map((item) => (
              <CartLine
                key={item.id}
                item={item}
                userId={userId}
                onUpdated={replaceCart}
                onRemoved={refreshCart}
              />
            ))}
          </ul>
          <p className="cart-total">Total {formatPrice(cartTotal(view.cart))}</p>
          <p>
            <Link className="checkout-link" to="/checkout">
              Checkout
            </Link>
          </p>
        </>
      ) : null}
    </section>
  )
}

function CartLine({
  item,
  userId,
  onUpdated,
  onRemoved,
}: {
  item: CartItem
  userId: number
  onUpdated: (cart: Cart) => void
  onRemoved: () => Promise<void>
}) {
  const [quantity, setQuantity] = useState(String(item.quantity))
  const [error, setError] = useState<unknown>(null)
  const [pending, setPending] = useState<'update' | 'remove' | null>(null)

  async function onUpdate() {
    const parsed = parseQuantity(quantity)
    if (parsed === null) {
      setError(new Error('Quantity must be at least 1'))
      return
    }
    setError(null)
    setPending('update')
    try {
      onUpdated(await updateCartItem(userId, item.id, parsed))
    } catch (caught) {
      setError(caught)
    } finally {
      setPending(null)
    }
  }

  async function onRemove() {
    setError(null)
    setPending('remove')
    try {
      await removeCartItem(userId, item.id)
      await onRemoved()
    } catch (caught) {
      setError(caught)
      setPending(null)
    }
  }

  return (
    <li className="cart-item">
      <h2>
        <Link to={`/products/${item.productId}`}>{item.productName}</Link>
      </h2>
      <p>Unit price {formatPrice(item.unitPrice)}</p>
      <div className="quantity-row">
        <label htmlFor={`cart-qty-${item.id}`}>Quantity</label>
        <input
          id={`cart-qty-${item.id}`}
          type="number"
          min={1}
          step={1}
          value={quantity}
          onChange={(event) => setQuantity(event.target.value)}
        />
        <button type="button" onClick={() => void onUpdate()} disabled={pending !== null}>
          {pending === 'update' ? 'Updating…' : 'Update'}
        </button>
      </div>
      <p>Available stock {item.stock}</p>
      <p>Subtotal {formatPrice(lineSubtotal(item))}</p>
      <ApiFormError error={error} />
      <button type="button" onClick={() => void onRemove()} disabled={pending !== null}>
        {pending === 'remove' ? 'Removing…' : 'Remove'}
      </button>
    </li>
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
