import { get } from '../api/client.ts'

export type Category = {
  id: number
  code: string
  name: string
  sortOrder: number | null
}

export type CategorySummary = {
  id: number
  code: string
  name: string
}

export type Product = {
  id: number
  name: string
  description: string | null
  price: number
  stock: number
  campusPickupNotes: string | null
  featured: boolean
  category: CategorySummary
}

export function loadCategories(): Promise<Category[]> {
  return get<unknown>('/api/categories').then(parseCategories)
}

export function loadProducts(categoryId?: number): Promise<Product[]> {
  const path = categoryId === undefined ? '/api/products' : `/api/products?categoryId=${categoryId}`
  return get<unknown>(path).then(parseProducts)
}

export function loadProduct(productId: number): Promise<Product> {
  return get<unknown>(`/api/products/${productId}`).then(parseProduct)
}

export function formatPrice(price: number): string {
  return price.toFixed(2)
}

export function filterProducts(products: Product[], query: string): Product[] {
  const needle = query.trim().toLowerCase()
  if (needle.length === 0) {
    return []
  }
  return products.filter((product) => {
    const description = product.description ?? ''
    return product.name.toLowerCase().includes(needle) || description.toLowerCase().includes(needle)
  })
}

function parseCategories(value: unknown): Category[] {
  if (!Array.isArray(value) || !value.every(isCategory)) {
    throw new Error('Category response was incomplete')
  }
  return value
}

function parseProducts(value: unknown): Product[] {
  if (!Array.isArray(value) || !value.every(isProduct)) {
    throw new Error('Product response was incomplete')
  }
  return value
}

function parseProduct(value: unknown): Product {
  if (!isProduct(value)) {
    throw new Error('Product response was incomplete')
  }
  return value
}

function isCategory(value: unknown): value is Category {
  return (
    isRecord(value) &&
    Number.isInteger(value.id) &&
    typeof value.code === 'string' &&
    typeof value.name === 'string' &&
    (value.sortOrder === null || Number.isInteger(value.sortOrder))
  )
}

function isProduct(value: unknown): value is Product {
  return (
    isRecord(value) &&
    Number.isInteger(value.id) &&
    typeof value.name === 'string' &&
    (value.description === null || typeof value.description === 'string') &&
    typeof value.price === 'number' &&
    Number.isFinite(value.price) &&
    isStock(value.stock) &&
    (value.campusPickupNotes === null || typeof value.campusPickupNotes === 'string') &&
    typeof value.featured === 'boolean' &&
    isCategorySummary(value.category)
  )
}

function isStock(value: unknown): value is number {
  return typeof value === 'number' && Number.isInteger(value) && value >= 0
}

function isCategorySummary(value: unknown): value is CategorySummary {
  return (
    isRecord(value) &&
    Number.isInteger(value.id) &&
    typeof value.code === 'string' &&
    typeof value.name === 'string'
  )
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null
}
