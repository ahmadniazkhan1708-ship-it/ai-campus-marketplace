import { useEffect, useState, type FormEvent } from 'react'
import { ApiError } from '../api/client.ts'
import {
  createAdminProduct,
  loadAdminProducts,
  updateAdminProduct,
  type AdminProduct,
  type AdminProductInput,
} from '../admin/products.ts'
import { ApiFormError } from '../auth/ApiFormError.tsx'
import { formatPrice, loadCategories, type Category } from '../catalogue/catalogue.ts'

export function AdminProductsPage() {
  const [loaded, setLoaded] = useState<LoadedAdmin | null>(null)
  const [notice, setNotice] = useState<string | null>(null)
  const [error, setError] = useState<unknown>(null)
  const [saving, setSaving] = useState<'create' | number | null>(null)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [createKey, setCreateKey] = useState(0)
  const view = adminView(loaded)

  useEffect(() => {
    let cancelled = false
    Promise.all([loadAdminProducts(), loadCategories()])
      .then(([products, categories]) => {
        if (!cancelled) {
          setLoaded({ status: 'ready', products, categories })
        }
      })
      .catch((caught: unknown) => {
        if (!cancelled) {
          setLoaded({ status: 'error', message: requestMessage(caught) })
          setError(caught)
        }
      })
    return () => {
      cancelled = true
    }
  }, [])

  async function refreshProducts(message: string) {
    const products = await loadAdminProducts()
    setLoaded((current) =>
      current?.status === 'ready' ? { ...current, products } : { status: 'ready', products, categories: [] },
    )
    setNotice(message)
    setError(null)
  }

  async function onCreate(input: AdminProductInput) {
    setSaving('create')
    setNotice(null)
    setError(null)
    try {
      await createAdminProduct(input)
      await refreshProducts('Product created.')
      setCreateKey((current) => current + 1)
    } catch (caught) {
      setError(caught)
    } finally {
      setSaving(null)
    }
  }

  async function onUpdate(productId: number, input: AdminProductInput, message: string) {
    setSaving(productId)
    setNotice(null)
    setError(null)
    try {
      await updateAdminProduct(productId, input)
      await refreshProducts(message)
      setEditingId(null)
    } catch (caught) {
      setError(caught)
    } finally {
      setSaving(null)
    }
  }

  return (
    <section className="page admin-page">
      <h1>Admin Products</h1>
      {notice !== null ? <p className="form-note">{notice}</p> : null}
      {error !== null && view.status === 'ready' ? <ApiFormError error={error} /> : null}
      {view.status === 'loading' ? <p>Loading products…</p> : null}
      {view.status === 'error' ? <ApiFormError error={error ?? new Error(view.message)} /> : null}
      {view.status === 'ready' ? (
        <>
          <h2>Create product</h2>
          <ProductForm
            key={createKey}
            categories={view.categories}
            product={null}
            pending={saving !== null}
            submitLabel="Create product"
            pendingLabel="Creating…"
            onSubmit={onCreate}
          />
          {view.products.length === 0 ? <p>No products yet.</p> : null}
          {view.products.length > 0 ? (
            <ul className="cart-list">
              {view.products.map((product) => (
                <li className={product.hidden ? 'cart-item admin-product is-hidden' : 'cart-item admin-product'} key={product.id}>
                  <ProductDetails product={product} />
                  <div className="order-actions">
                    <button
                      type="button"
                      onClick={() => void onUpdate(product.id, inputFromProduct(product, !product.hidden), product.hidden ? 'Product is visible in the catalogue.' : 'Product hidden.')}
                      disabled={saving !== null}
                    >
                      {saving === product.id ? 'Saving…' : product.hidden ? 'Unhide' : 'Hide'}
                    </button>
                    <button
                      type="button"
                      onClick={() => setEditingId(editingId === product.id ? null : product.id)}
                      disabled={saving !== null}
                    >
                      {editingId === product.id ? 'Close edit' : 'Edit'}
                    </button>
                  </div>
                  {editingId === product.id ? (
                    <ProductForm
                      categories={view.categories}
                      product={product}
                      pending={saving !== null}
                      submitLabel="Save product"
                      pendingLabel="Saving…"
                      onSubmit={(input) => onUpdate(product.id, input, 'Product updated.')}
                    />
                  ) : null}
                </li>
              ))}
            </ul>
          ) : null}
        </>
      ) : null}
    </section>
  )
}

function ProductDetails({ product }: { product: AdminProduct }) {
  return (
    <>
      <h2>{product.name}</h2>
      <p className={product.hidden ? 'visibility-hidden' : 'visibility-visible'}>
        {product.hidden ? 'Hidden' : 'Visible'}
      </p>
      <p>{product.description ?? 'No description'}</p>
      <p>Price {formatPrice(product.price)}</p>
      <p>Stock {product.stock}</p>
      <p>Category {product.category.name}</p>
      <p>{product.featured ? 'Featured' : 'Not featured'}</p>
      {product.campusPickupNotes !== null && product.campusPickupNotes.trim() !== '' ? (
        <p>Campus pickup: {product.campusPickupNotes}</p>
      ) : null}
    </>
  )
}

function ProductForm({
  categories,
  product,
  pending,
  submitLabel,
  pendingLabel,
  onSubmit,
}: {
  categories: Category[]
  product: AdminProduct | null
  pending: boolean
  submitLabel: string
  pendingLabel: string
  onSubmit: (input: AdminProductInput) => Promise<void>
}) {
  const [categoryId, setCategoryId] = useState(product === null ? '' : String(product.category.id))
  const [name, setName] = useState(product?.name ?? '')
  const [description, setDescription] = useState(product?.description ?? '')
  const [price, setPrice] = useState(product === null ? '' : String(product.price))
  const [stock, setStock] = useState(product === null ? '0' : String(product.stock))
  const [campusPickupNotes, setCampusPickupNotes] = useState(product?.campusPickupNotes ?? '')
  const [featured, setFeatured] = useState(product?.featured ?? false)
  const [hidden, setHidden] = useState(product?.hidden ?? false)
  const [formError, setFormError] = useState<unknown>(null)

  function onFormSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const parsed = parseProductForm({ categoryId, name, description, price, stock, campusPickupNotes, featured, hidden })
    if (parsed instanceof ApiError) {
      setFormError(parsed)
      return
    }
    setFormError(null)
    void onSubmit(parsed)
  }

  return (
    <form className="auth-form" onSubmit={onFormSubmit}>
      <label htmlFor={fieldId(product, 'category')}>Category</label>
      <select
        id={fieldId(product, 'category')}
        value={categoryId}
        onChange={(event) => setCategoryId(event.target.value)}
        required
      >
        <option value="">Select a category</option>
        {categories.map((category) => (
          <option key={category.id} value={category.id}>
            {category.name}
          </option>
        ))}
      </select>
      <label htmlFor={fieldId(product, 'name')}>Name</label>
      <input id={fieldId(product, 'name')} value={name} onChange={(event) => setName(event.target.value)} required />
      <label htmlFor={fieldId(product, 'description')}>Description</label>
      <textarea
        id={fieldId(product, 'description')}
        value={description}
        onChange={(event) => setDescription(event.target.value)}
      />
      <label htmlFor={fieldId(product, 'price')}>Price</label>
      <input
        id={fieldId(product, 'price')}
        type="number"
        min={0}
        step="0.01"
        value={price}
        onChange={(event) => setPrice(event.target.value)}
        required
      />
      <label htmlFor={fieldId(product, 'stock')}>Stock</label>
      <input
        id={fieldId(product, 'stock')}
        type="number"
        min={0}
        step={1}
        value={stock}
        onChange={(event) => setStock(event.target.value)}
        required
      />
      <label htmlFor={fieldId(product, 'pickup')}>Campus pickup notes</label>
      <textarea
        id={fieldId(product, 'pickup')}
        value={campusPickupNotes}
        onChange={(event) => setCampusPickupNotes(event.target.value)}
      />
      <label className="check-field">
        <input type="checkbox" checked={featured} onChange={(event) => setFeatured(event.target.checked)} />
        Featured
      </label>
      <label className="check-field">
        <input type="checkbox" checked={hidden} onChange={(event) => setHidden(event.target.checked)} />
        Hidden
      </label>
      <ApiFormError error={formError} />
      <button type="submit" disabled={pending || categories.length === 0}>
        {pending ? pendingLabel : submitLabel}
      </button>
    </form>
  )
}

function inputFromProduct(product: AdminProduct, hidden: boolean): AdminProductInput {
  return {
    categoryId: product.category.id,
    name: product.name,
    description: product.description ?? undefined,
    price: product.price,
    stock: product.stock,
    campusPickupNotes: product.campusPickupNotes ?? undefined,
    featured: product.featured,
    hidden,
  }
}

function parseProductForm(fields: {
  categoryId: string
  name: string
  description: string
  price: string
  stock: string
  campusPickupNotes: string
  featured: boolean
  hidden: boolean
}): AdminProductInput | ApiError {
  const details: string[] = []
  const categoryId = Number(fields.categoryId)
  if (!Number.isSafeInteger(categoryId) || categoryId < 1) {
    details.push('categoryId must not be null')
  }
  if (fields.name.trim() === '') {
    details.push('name must not be blank')
  }
  const price = Number(fields.price)
  if (fields.price.trim() === '' || !Number.isFinite(price) || price < 0) {
    details.push('price must be greater than or equal to 0.00')
  }
  const stock = Number(fields.stock)
  if (fields.stock.trim() === '' || !Number.isSafeInteger(stock) || stock < 0) {
    details.push('stock must be greater than or equal to 0')
  }
  if (details.length > 0) {
    return new ApiError(400, 'Validation failed', 'Bad Request', details)
  }
  return {
    categoryId,
    name: fields.name.trim(),
    description: fields.description,
    price,
    stock,
    campusPickupNotes: fields.campusPickupNotes,
    featured: fields.featured,
    hidden: fields.hidden,
  }
}

function fieldId(product: AdminProduct | null, name: string): string {
  return product === null ? `create-${name}` : `edit-${product.id}-${name}`
}

type AdminState =
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'ready'; products: AdminProduct[]; categories: Category[] }

type LoadedAdmin =
  | { status: 'error'; message: string }
  | { status: 'ready'; products: AdminProduct[]; categories: Category[] }

function adminView(loaded: LoadedAdmin | null): AdminState {
  if (loaded === null) {
    return { status: 'loading' }
  }
  return loaded
}

function requestMessage(error: unknown): string {
  if (error instanceof ApiError || error instanceof Error) {
    return error.message
  }
  return 'Products could not be loaded.'
}
