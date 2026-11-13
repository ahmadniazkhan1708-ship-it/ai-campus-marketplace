import { get, post } from '../api/client.ts'

export type OrderStatus = 'PENDING' | 'CONFIRMED' | 'READY_FOR_PICKUP' | 'COMPLETED' | 'CANCELLED'

export type OrderItem = {
  id: number
  productId: number
  productNameSnapshot: string
  unitPriceSnapshot: number
  quantity: number
}

export type Order = {
  id: number
  userId: number
  status: OrderStatus
  pickupPoint: string
  remark: string | null
  simulatedPaymentCompleted: boolean
  items: OrderItem[]
  createdAt: string
  updatedAt: string
}

export function loadOrders(userId: number): Promise<Order[]> {
  return get<unknown>(`/api/orders/${userId}`).then(parseOrders)
}

export function loadOrder(userId: number, orderId: number): Promise<Order> {
  return get<unknown>(orderPath(userId, orderId)).then(parseOrder)
}

export function checkoutOrder(userId: number, pickupPoint: string, remark: string): Promise<Order> {
  const body: { pickupPoint: string; remark?: string } = { pickupPoint }
  if (remark.trim() !== '') {
    body.remark = remark.trim()
  }
  return post<unknown>(`/api/orders/${userId}/checkout`, body).then(parseOrder)
}

export function payOrder(userId: number, orderId: number): Promise<Order> {
  return post<unknown>(`${orderPath(userId, orderId)}/pay`).then(parseOrder)
}

export function cancelOrder(userId: number, orderId: number): Promise<Order> {
  return post<unknown>(`${orderPath(userId, orderId)}/cancel`).then(parseOrder)
}

export function receiveOrder(userId: number, orderId: number): Promise<Order> {
  return post<unknown>(`${orderPath(userId, orderId)}/receive`).then(parseOrder)
}

export function formatOrderDate(value: string): string {
  const parsed = new Date(value)
  if (Number.isNaN(parsed.getTime())) {
    return value
  }
  return parsed.toLocaleString()
}

export function orderTotal(order: Order): number {
  return roundMoney(order.items.reduce((sum, item) => sum + item.unitPriceSnapshot * item.quantity, 0))
}

export function orderLineSubtotal(item: OrderItem): number {
  return roundMoney(item.unitPriceSnapshot * item.quantity)
}

function orderPath(userId: number, orderId: number): string {
  return `/api/orders/${userId}/${orderId}`
}

function parseOrders(value: unknown): Order[] {
  if (!Array.isArray(value) || !value.every(isOrder)) {
    throw new Error('Order response was incomplete')
  }
  return value
}

function parseOrder(value: unknown): Order {
  if (!isOrder(value)) {
    throw new Error('Order response was incomplete')
  }
  return value
}

function isOrder(value: unknown): value is Order {
  return (
    isRecord(value) &&
    Number.isSafeInteger(value.id) &&
    Number.isSafeInteger(value.userId) &&
    isOrderStatus(value.status) &&
    typeof value.pickupPoint === 'string' &&
    (value.remark === null || typeof value.remark === 'string') &&
    typeof value.simulatedPaymentCompleted === 'boolean' &&
    Array.isArray(value.items) &&
    value.items.every(isOrderItem) &&
    typeof value.createdAt === 'string' &&
    value.createdAt.length > 0 &&
    typeof value.updatedAt === 'string' &&
    value.updatedAt.length > 0
  )
}

function isOrderItem(value: unknown): value is OrderItem {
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

function isOrderStatus(value: unknown): value is OrderStatus {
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
