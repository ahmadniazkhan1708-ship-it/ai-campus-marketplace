import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { ApiError } from '../api/client.ts'
import { loadCategories, loadProducts, type Category, type Product } from '../catalogue/catalogue.ts'
import { ProductList } from '../catalogue/ProductList.tsx'

type HomeState =
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'ready'; categories: Category[]; products: Product[] }

export function HomePage() {
  const [state, setState] = useState<HomeState>({ status: 'loading' })

  useEffect(() => {
    let cancelled = false
    Promise.all([loadCategories(), loadProducts()])
      .then(([categories, products]) => {
        if (!cancelled) {
          setState({ status: 'ready', categories, products })
        }
      })
      .catch((error: unknown) => {
        if (!cancelled) {
          setState({ status: 'error', message: catalogueError(error) })
        }
      })
    return () => {
      cancelled = true
    }
  }, [])

  return (
    <section className="catalogue">
      <h1>Campus Marketplace</h1>
      {state.status === 'loading' ? <p>Loading catalogue…</p> : null}
      {state.status === 'error' ? <p className="form-error">{state.message}</p> : null}
      {state.status === 'ready' ? <CatalogueHome categories={state.categories} products={state.products} /> : null}
    </section>
  )
}

function CatalogueHome({ categories, products }: { categories: Category[]; products: Product[] }) {
  const featured = products.filter((product) => product.featured)
  const listing = featured.length > 0 ? featured : products

  return (
    <>
      <h2>Categories</h2>
      {categories.length === 0 ? <p>No categories are available yet.</p> : null}
      {categories.length > 0 ? (
        <nav aria-label="Categories" className="category-nav">
          {categories.map((category) => (
            <Link key={category.id} to={`/categories/${category.id}`}>
              {category.name}
            </Link>
          ))}
        </nav>
      ) : null}
      <h2>{featured.length > 0 ? 'Featured' : 'Products'}</h2>
      <ProductList products={listing} />
    </>
  )
}

function catalogueError(error: unknown): string {
  if (error instanceof ApiError || error instanceof Error) {
    return error.message
  }
  return 'The catalogue could not be loaded.'
}
