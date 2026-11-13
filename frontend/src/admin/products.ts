import { get, post, put } from '../api/client.ts'
import type { CategorySummary } from '../catalogue/catalogue.ts'

export type AdminProduct = {
  id: number
  category: CategorySummary
  name: string
  description: string | null
  price: number
  stock: number
  campusPickupNotes: string | null
  featured: boolean
  hidden: boolean
}

export type AdminProductInput = {
  categoryId: number
  name: string
  description?: string
  price: number
  stock: number
  campusPickupNotes?: string
  featured: boolean
  hidden: boolean
}

export function loadAdminProducts(): Promise<AdminProduct[]> {
  return get<unknown>('/api/admin/products').then(parseAdminProducts)
}

export function createAdminProduct(input: AdminProductInput): Promise<AdminProduct> {
  return post<unknown>('/api/admin/products', requestBody(input)).then(parseAdminProduct)
}

export function updateAdminProduct(productId: number, input: AdminProductInput): Promise<AdminProduct> {
  return put<unknown>(`/api/admin/products/${productId}`, requestBody(input)).then(parseAdminProduct)
}

function requestBody(input: AdminProductInput): AdminProductInput {
  const body: AdminProductInput = {
    categoryId: input.categoryId,
    name: input.name,
    price: input.price,
    stock: input.stock,
    featured: input.featured,
    hidden: input.hidden,
  }
  if (input.description !== undefined && input.description.trim() !== '') {
    body.description = input.description.trim()
  }
  if (input.campusPickupNotes !== undefined && input.campusPickupNotes.trim() !== '') {
    body.campusPickupNotes = input.campusPickupNotes.trim()
  }
  return body
}

function parseAdminProducts(value: unknown): AdminProduct[] {
  if (!Array.isArray(value) || !value.every(isAdminProduct)) {
    throw new Error('Product response was incomplete')
  }
  return value
}

function parseAdminProduct(value: unknown): AdminProduct {
  if (!isAdminProduct(value)) {
    throw new Error('Product response was incomplete')
  }
  return value
}

function isAdminProduct(value: unknown): value is AdminProduct {
  return (
    isRecord(value) &&
    Number.isSafeInteger(value.id) &&
    isCategorySummary(value.category) &&
    typeof value.name === 'string' &&
    (value.description === null || typeof value.description === 'string') &&
    typeof value.price === 'number' &&
    Number.isFinite(value.price) &&
    typeof value.stock === 'number' &&
    Number.isSafeInteger(value.stock) &&
    value.stock >= 0 &&
    (value.campusPickupNotes === null || typeof value.campusPickupNotes === 'string') &&
    typeof value.featured === 'boolean' &&
    typeof value.hidden === 'boolean'
  )
}

function isCategorySummary(value: unknown): value is CategorySummary {
  return (
    isRecord(value) &&
    Number.isSafeInteger(value.id) &&
    typeof value.code === 'string' &&
    typeof value.name === 'string'
  )
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null
}
