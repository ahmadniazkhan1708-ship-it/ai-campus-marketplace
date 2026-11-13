import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { ApiError } from '../api/client.ts'
import { ApiFormError } from '../auth/ApiFormError.tsx'
import { useAuth } from '../auth/AuthContext.ts'
import { formatPrice, loadProduct, type Product } from '../catalogue/catalogue.ts'
import { addCartItem, parseQuantity } from '../cart/cart.ts'

export function ProductPage() {
  const { productId: rawProductId } = useParams()
  const productId = parseRouteId(rawProductId)
  const [loaded, setLoaded] = useState<LoadedProduct | null>(null)
  const state = productView(productId, loaded)

  useEffect(() => {
    if (productId === null) {
      return
    }
    let cancelled = false
    loadProduct(productId)
      .then((product) => {
        if (!cancelled) {
          setLoaded({ productId, status: 'ready', product })
        }
      })
      .catch((error: unknown) => {
        if (cancelled) {
          return
        }
        if (error instanceof ApiError && error.status === 404) {
          setLoaded({ productId, status: 'missing' })
          return
        }
        setLoaded({ productId, status: 'error', message: catalogueError(error) })
      })
    return () => {
      cancelled = true
    }
  }, [productId])

  return (
    <section className="catalogue">
      <p>
        <Link to="/">Back to home</Link>
      </p>
      {productId === null ? (
        <>
          <h1>Product not found</h1>
          <p>This product does not exist.</p>
        </>
      ) : null}
      {productId !== null && state.status === 'loading' ? <p>Loading product…</p> : null}
      {productId !== null && state.status === 'missing' ? (
        <>
          <h1>Product not found</h1>
          <p>This product is not available.</p>
        </>
      ) : null}
      {productId !== null && state.status === 'error' ? <p className="form-error">{state.message}</p> : null}
      {productId !== null && state.status === 'ready' ? (
        <ProductDetail product={state.product} />
      ) : null}
    </section>
  )
}

function ProductDetail({ product }: { product: Product }) {
  return (
    <article className="product-detail">
      <h1>{product.name}</h1>
      {product.featured ? <p className="badge">Featured</p> : null}
      <p className="price">{formatPrice(product.price)}</p>
      <p>
        Category: <Link to={`/categories/${product.category.id}`}>{product.category.name}</Link>
      </p>
      <p>{product.stock} in stock</p>
      {product.description !== null && product.description.trim() !== '' ? <p>{product.description}</p> : null}
      {product.campusPickupNotes !== null && product.campusPickupNotes.trim() !== '' ? (
        <p>Campus pickup: {product.campusPickupNotes}</p>
      ) : null}
      <AddToCart product={product} />
    </article>
  )
}

function AddToCart({ product }: { product: Product }) {
  const { user } = useAuth()
  const [quantity, setQuantity] = useState('1')
  const [pending, setPending] = useState(false)
  const [added, setAdded] = useState(false)
  const [error, setError] = useState<unknown>(null)
  const outOfStock = product.stock === 0

  if (user?.role !== 'STUDENT_SHOPPER') {
    return null
  }

  async function onAdd() {
    if (user?.role !== 'STUDENT_SHOPPER' || product.stock === 0) {
      return
    }
    const parsed = parseQuantity(quantity)
    if (parsed === null) {
      setAdded(false)
      setError(new Error('Quantity must be at least 1'))
      return
    }
    setError(null)
    setAdded(false)
    setPending(true)
    try {
      await addCartItem(user.id, product.id, parsed)
      setAdded(true)
    } catch (caught) {
      setError(caught)
    } finally {
      setPending(false)
    }
  }

  return (
    <div className="cart-action">
      <label htmlFor="add-quantity">Quantity</label>
      <input
        id="add-quantity"
        type="number"
        min={1}
        step={1}
        value={quantity}
        disabled={outOfStock || pending}
        onChange={(event) => setQuantity(event.target.value)}
      />
      <button type="button" onClick={() => void onAdd()} disabled={outOfStock || pending}>
        {pending ? 'Adding…' : 'Add to cart'}
      </button>
      {outOfStock ? <p>This product is out of stock.</p> : null}
      {added ? (
        <p className="form-note">
          Added to your cart. <Link to="/cart">View cart</Link>
        </p>
      ) : null}
      <ApiFormError error={error} />
    </div>
  )
}

type ProductState =
  | { status: 'loading' }
  | { status: 'missing' }
  | { status: 'error'; message: string }
  | { status: 'ready'; product: Product }

type LoadedProduct =
  | { productId: number; status: 'missing' }
  | { productId: number; status: 'error'; message: string }
  | { productId: number; status: 'ready'; product: Product }

function productView(productId: number | null, loaded: LoadedProduct | null): ProductState {
  if (productId === null || loaded === null || loaded.productId !== productId) {
    return { status: 'loading' }
  }
  if (loaded.status === 'missing') {
    return { status: 'missing' }
  }
  if (loaded.status === 'error') {
    return { status: 'error', message: loaded.message }
  }
  return { status: 'ready', product: loaded.product }
}

function parseRouteId(value: string | undefined): number | null {
  if (value === undefined || !/^[1-9]\d*$/.test(value)) {
    return null
  }
  const parsed = Number(value)
  return Number.isSafeInteger(parsed) ? parsed : null
}

function catalogueError(error: unknown): string {
  if (error instanceof ApiError || error instanceof Error) {
    return error.message
  }
  return 'The product could not be loaded.'
}
