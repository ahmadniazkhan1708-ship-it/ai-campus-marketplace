import { BrowserRouter, Route, Routes } from 'react-router'
import { AuthProvider } from './auth/AuthProvider.tsx'
import { AppLayout } from './layout/AppLayout.tsx'
import { AccountPage } from './pages/AccountPage.tsx'
import { AdminOrderDetailPage } from './pages/AdminOrderDetailPage.tsx'
import { AdminOrdersPage } from './pages/AdminOrdersPage.tsx'
import { AdminProductsPage } from './pages/AdminProductsPage.tsx'
import { CartPage } from './pages/CartPage.tsx'
import { CheckoutPage } from './pages/CheckoutPage.tsx'
import { CategoryPage } from './pages/CategoryPage.tsx'
import { HomePage } from './pages/HomePage.tsx'
import { LoginPage } from './pages/LoginPage.tsx'
import { ProductPage } from './pages/ProductPage.tsx'
import { SearchPage } from './pages/SearchPage.tsx'
import { NotFoundPage } from './pages/NotFoundPage.tsx'
import { OrderDetailPage } from './pages/OrderDetailPage.tsx'
import { OrdersPage } from './pages/OrdersPage.tsx'
import { PaymentPage } from './pages/PaymentPage.tsx'
import { RegisterPage } from './pages/RegisterPage.tsx'
import { RequireRole } from './routes/RequireRole.tsx'

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route element={<AppLayout />}>
            <Route index element={<HomePage />} />
            <Route path="categories/:categoryId" element={<CategoryPage />} />
            <Route path="products/:productId" element={<ProductPage />} />
            <Route path="search" element={<SearchPage />} />
            <Route path="login" element={<LoginPage />} />
            <Route path="register" element={<RegisterPage />} />
            <Route
              path="account"
              element={
                <RequireRole role="STUDENT_SHOPPER">
                  <AccountPage />
                </RequireRole>
              }
            />
            <Route
              path="cart"
              element={
                <RequireRole role="STUDENT_SHOPPER">
                  <CartPage />
                </RequireRole>
              }
            />
            <Route
              path="checkout"
              element={
                <RequireRole role="STUDENT_SHOPPER">
                  <CheckoutPage />
                </RequireRole>
              }
            />
            <Route
              path="orders"
              element={
                <RequireRole role="STUDENT_SHOPPER">
                  <OrdersPage />
                </RequireRole>
              }
            />
            <Route
              path="orders/:orderId"
              element={
                <RequireRole role="STUDENT_SHOPPER">
                  <OrderDetailPage />
                </RequireRole>
              }
            />
            <Route
              path="orders/:orderId/payment"
              element={
                <RequireRole role="STUDENT_SHOPPER">
                  <PaymentPage />
                </RequireRole>
              }
            />
            <Route
              path="admin/products"
              element={
                <RequireRole role="CAMPUS_ADMINISTRATOR">
                  <AdminProductsPage />
                </RequireRole>
              }
            />
            <Route
              path="admin/orders"
              element={
                <RequireRole role="CAMPUS_ADMINISTRATOR">
                  <AdminOrdersPage />
                </RequireRole>
              }
            />
            <Route
              path="admin/orders/:orderId"
              element={
                <RequireRole role="CAMPUS_ADMINISTRATOR">
                  <AdminOrderDetailPage />
                </RequireRole>
              }
            />
            <Route path="*" element={<NotFoundPage />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}
