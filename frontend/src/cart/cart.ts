import { get, post, put, remove } from '../api/client.ts'

export type CartItem = {
  id: number
  productId: number
  productName: string
  unitPrice: number
  quantity: number
  stock: number
}

export type Cart = {
  id: number
  userId: number
  items: CartItem[]
}

export function loadCart(userId: number): Promise<Cart> {
  return get<unknown>(cartPath(userId)).then(parseCart)
}

export function addCartItem(userId: number, productId: number, quantity: number): Promise<Cart> {
  return post<unknown>(`${cartPath(userId)}/items`, { productId, quantity }).then(parseCart)
}

export function updateCartItem(userId: number, itemId: number, quantity: number): Promise<Cart> {
  return put<unknown>(`${cartPath(userId)}/items/${itemId}`, { quantity }).then(parseCart)
}

export function removeCartItem(userId: number, itemId: number): Promise<void> {
  return remove<void>(`${cartPath(userId)}/items/${itemId}`)
}

export function parseQuantity(value: string): number | null {
  const trimmed = value.trim()
  if (!/^[1-9]\d*$/.test(trimmed)) {
    return null
  }
  const parsed = Number(trimmed)
  return Number.isSafeInteger(parsed) ? parsed : null
}

export function lineSubtotal(item: CartItem): number {
  return roundMoney(item.unitPrice * item.quantity)
}

export function cartTotal(cart: Cart): number {
  return roundMoney(cart.items.reduce((sum, item) => sum + item.unitPrice * item.quantity, 0))
}

function cartPath(userId: number): string {
  return `/api/cart/${userId}`
}

function parseCart(value: unknown): Cart {
  if (!isCart(value)) {
    throw new Error('Cart response was incomplete')
  }
  return value
}

function isCart(value: unknown): value is Cart {
  return (
    isRecord(value) &&
    Number.isSafeInteger(value.id) &&
    Number.isSafeInteger(value.userId) &&
    Array.isArray(value.items) &&
    value.items.every(isCartItem)
  )
}

function isCartItem(value: unknown): value is CartItem {
  return (
    isRecord(value) &&
    Number.isSafeInteger(value.id) &&
    Number.isSafeInteger(value.productId) &&
    typeof value.productName === 'string' &&
    typeof value.unitPrice === 'number' &&
    Number.isFinite(value.unitPrice) &&
    isQuantity(value.quantity) &&
    isStock(value.stock)
  )
}

function isQuantity(value: unknown): value is number {
  return typeof value === 'number' && Number.isSafeInteger(value) && value >= 1
}

function isStock(value: unknown): value is number {
  return typeof value === 'number' && Number.isSafeInteger(value) && value >= 0
}

function roundMoney(value: number): number {
  return Math.round(value * 100) / 100
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null
}
