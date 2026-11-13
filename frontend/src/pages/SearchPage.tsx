import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router'
import { ApiError } from '../api/client.ts'
import { filterProducts, loadProducts, type Product } from '../catalogue/catalogue.ts'
import { ProductList } from '../catalogue/ProductList.tsx'

type SearchResult = {
  query: string
  products: Product[]
} | {
  query: string
  message: string
}

export function SearchPage() {
  const [params] = useSearchParams()
  const query = (params.get('q') ?? '').trim()
  const [result, setResult] = useState<SearchResult | null>(null)

  useEffect(() => {
    if (query.length === 0) {
      return
    }
    let cancelled = false
    loadProducts()
      .then((products) => {
        if (!cancelled) {
          setResult({ query, products })
        }
      })
      .catch((error: unknown) => {
        if (!cancelled) {
          setResult({ query, message: searchError(error) })
        }
      })
    return () => {
      cancelled = true
    }
  }, [query])

  const view = searchView(query, result)

  return (
    <section className="catalogue">
      <h1>Search</h1>
      {view.status === 'prompt' ? <p>Enter a product name or description to search the catalogue.</p> : null}
      {view.status === 'loading' ? <p>Searching…</p> : null}
      {view.status === 'error' ? <p className="form-error">{view.message}</p> : null}
      {view.status === 'ready' ? <SearchResults query={query} products={view.products} /> : null}
    </section>
  )
}

function SearchResults({ query, products }: { query: string; products: Product[] }) {
  const matches = filterProducts(products, query)
  const countLabel = matches.length === 1 ? '1 product' : `${matches.length} products`

  return (
    <>
      <p>
        Results for “{query}”. {countLabel}.
      </p>
      {matches.length === 0 ? <p>No products match this search.</p> : <ProductList products={matches} />}
    </>
  )
}

function searchView(query: string, result: SearchResult | null):
  | { status: 'prompt' }
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'ready'; products: Product[] } {
  if (query.length === 0) {
    return { status: 'prompt' }
  }
  if (result === null || result.query !== query) {
    return { status: 'loading' }
  }
  if ('message' in result) {
    return { status: 'error', message: result.message }
  }
  return { status: 'ready', products: result.products }
}

function searchError(error: unknown): string {
  if (error instanceof ApiError || error instanceof Error) {
    return error.message
  }
  return 'Search could not be loaded.'
}
