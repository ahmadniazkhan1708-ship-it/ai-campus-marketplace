import { get, post } from '../api/client.ts'

export type AdminOrderStatus = 'PENDING' | 'CONFIRMED' | 'READY_FOR_PICKUP' | 'COMPLETED' | 'CANCELLED'

export type AdminOrderItem = {
  id: number
  productId: number
  productNameSnapshot: string
  unitPriceSnapshot: number
  quantity: number
}

export type AdminOrderStudent = {
  id: number
  loginIdentifier: string
  displayName: string | null
}

export type AdminOrder = {
  id: number
  status: AdminOrderStatus
  pickupPoint: string
  remark: string | null
  simulatedPaymentCompleted: boolean
  items: AdminOrderItem[]
  createdAt: string
  updatedAt: string
  student: AdminOrderStudent
}

export function loadAdminOrders(): Promise<AdminOrder[]> {
  return get<unknown>('/api/admin/orders').then(parseAdminOrders)
}

export function loadAdminOrder(orderId: number): Promise<AdminOrder> {
  return get<unknown>(`/api/admin/orders/${orderId}`).then(parseAdminOrder)
}

export function markReadyForPickup(orderId: number): Promise<AdminOrder> {
  return post<unknown>(`/api/admin/orders/${orderId}/status`, { status: 'READY_FOR_PICKUP' }).then(parseAdminOrder)
}

export function adminOrderTotal(order: AdminOrder): number {
  return roundMoney(order.items.reduce((sum, item) => sum + item.unitPriceSnapshot * item.quantity, 0))
}

export function adminLineSubtotal(item: AdminOrderItem): number {
  return roundMoney(item.unitPriceSnapshot * item.quantity)
}

function parseAdminOrders(value: unknown): AdminOrder[] {
  if (!Array.isArray(value) || !value.every(isAdminOrder)) {
    throw new Error('Order response was incomplete')
  }
  return value
}

function parseAdminOrder(value: unknown): AdminOrder {
  if (!isAdminOrder(value)) {
    throw new Error('Order response was incomplete')
  }
  return value
}

function isAdminOrder(value: unknown): value is AdminOrder {
  return (
    isRecord(value) &&
    Number.isSafeInteger(value.id) &&
    isAdminOrderStatus(value.status) &&
    typeof value.pickupPoint === 'string' &&
    (value.remark === null || typeof value.remark === 'string') &&
    typeof value.simulatedPaymentCompleted === 'boolean' &&
    Array.isArray(value.items) &&
    value.items.every(isAdminOrderItem) &&
    typeof value.createdAt === 'string' &&
    value.createdAt.length > 0 &&
    typeof value.updatedAt === 'string' &&
    value.updatedAt.length > 0 &&
    isStudent(value.student)
  )
}

function isAdminOrderItem(value: unknown): value is AdminOrderItem {
  return (
    isRecord(value) &&
    Number.isSafeInteger(value.id) &&
    Number.isSafeInteger(value.productId) &&
    typeof value.productNameSnapshot === 'string' &&
    typeof value.unitPriceSnapshot === 'number' &&
    Number.isFinite(value.unitPriceSnapshot) &&
    typeof value.quantity === 'number' &&
    Number.isSafeInteger(value.quantity) &&
    value.quantity >= 1
  )
}

function isStudent(value: unknown): value is AdminOrderStudent {
  return (
    isRecord(value) &&
    Number.isSafeInteger(value.id) &&
    typeof value.loginIdentifier === 'string' &&
    value.loginIdentifier.length > 0 &&
    (value.displayName === null || typeof value.displayName === 'string')
  )
}

function isAdminOrderStatus(value: unknown): value is AdminOrderStatus {
  return (
    value === 'PENDING' ||
    value === 'CONFIRMED' ||
    value === 'READY_FOR_PICKUP' ||
    value === 'COMPLETED' ||
    value === 'CANCELLED'
  )
}

function roundMoney(value: number): number {
  return Math.round(value * 100) / 100
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null
}
