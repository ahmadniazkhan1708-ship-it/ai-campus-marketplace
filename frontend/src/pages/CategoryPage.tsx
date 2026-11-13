import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { ApiError } from '../api/client.ts'
import { loadCategories, loadProducts, type Category, type Product } from '../catalogue/catalogue.ts'
import { ProductList } from '../catalogue/ProductList.tsx'

type CategoryState =
  | { status: 'loading' }
  | { status: 'invalid' }
  | { status: 'error'; message: string }
  | { status: 'ready'; category: Category; products: Product[] }

type LoadedCategory =
  | { categoryId: number; status: 'invalid' }
  | { categoryId: number; status: 'error'; message: string }
  | { categoryId: number; status: 'ready'; category: Category; products: Product[] }

export function CategoryPage() {
  const { categoryId: rawCategoryId } = useParams()
  const categoryId = parseRouteId(rawCategoryId)
  const [loaded, setLoaded] = useState<LoadedCategory | null>(null)
  const state = categoryView(categoryId, loaded)

  useEffect(() => {
    if (categoryId === null) {
      return
    }
    let cancelled = false
    Promise.all([loadCategories(), loadProducts(categoryId)])
      .then(([categories, products]) => {
        if (cancelled) {
          return
        }
        const category = categories.find((item) => item.id === categoryId)
        if (category === undefined) {
          setLoaded({ categoryId, status: 'invalid' })
          return
        }
        setLoaded({ categoryId, status: 'ready', category, products })
      })
      .catch((error: unknown) => {
        if (!cancelled) {
          setLoaded({ categoryId, status: 'error', message: catalogueError(error) })
        }
      })
    return () => {
      cancelled = true
    }
  }, [categoryId])

  return (
    <section className="catalogue">
      <p>
        <Link to="/">Back to home</Link>
      </p>
      {categoryId === null ? (
        <>
          <h1>Category not found</h1>
          <p>This category does not exist.</p>
        </>
      ) : null}
      {categoryId !== null && state.status === 'invalid' ? (
        <>
          <h1>Category not found</h1>
          <p>This category does not exist.</p>
        </>
      ) : null}
      {categoryId !== null && state.status === 'loading' ? <p>Loading category…</p> : null}
      {categoryId !== null && state.status === 'error' ? <p className="form-error">{state.message}</p> : null}
      {categoryId !== null && state.status === 'ready' ? (
        <>
          <h1>{state.category.name}</h1>
          {state.products.length === 0 ? <p>No products are in this category yet.</p> : <ProductList products={state.products} />}
        </>
      ) : null}
    </section>
  )
}

function categoryView(categoryId: number | null, loaded: LoadedCategory | null): CategoryState {
  if (categoryId === null) {
    return { status: 'invalid' }
  }
  if (loaded === null || loaded.categoryId !== categoryId) {
    return { status: 'loading' }
  }
  if (loaded.status === 'invalid') {
    return { status: 'invalid' }
  }
  if (loaded.status === 'error') {
    return { status: 'error', message: loaded.message }
  }
  return { status: 'ready', category: loaded.category, products: loaded.products }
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
  return 'The catalogue could not be loaded.'
}
