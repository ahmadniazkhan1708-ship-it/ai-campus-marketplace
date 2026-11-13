import { useState, type FormEvent } from 'react'
import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router'
import { ApiError } from '../api/client.ts'
import { useAuth } from '../auth/AuthContext.ts'

export function AppLayout() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [logoutError, setLogoutError] = useState<string | null>(null)

  async function onLogout() {
    setLogoutError(null)
    try {
      await logout()
      await navigate('/')
    } catch (error) {
      setLogoutError(error instanceof ApiError ? error.message : 'Logout failed')
    }
  }

  return (
    <div className="shell">
      <header className="site-header">
        <Link className="brand" to="/">
          Campus Marketplace
        </Link>
        <nav aria-label="Main">
          <NavLink to="/" end>
            Home
          </NavLink>
          {user === null ? <GuestLinks /> : null}
          {user?.role === 'STUDENT_SHOPPER' ? <StudentLinks /> : null}
          {user?.role === 'CAMPUS_ADMINISTRATOR' ? <AdministratorLinks /> : null}
          {user !== null ? (
            <button type="button" onClick={() => void onLogout()}>
              Logout
            </button>
          ) : null}
        </nav>
        <CatalogueSearch />
        {user !== null ? (
          <p className="signed-in">
            Signed in as {user.displayName ?? user.loginIdentifier}
          </p>
        ) : null}
        {logoutError !== null ? <p className="form-error">{logoutError}</p> : null}
      </header>
      <main className="site-main">
        <Outlet />
      </main>
    </div>
  )
}

function CatalogueSearch() {
  const location = useLocation()
  const navigate = useNavigate()
  const submittedQuery = new URLSearchParams(location.search).get('q') ?? ''

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    const query = String(data.get('q') ?? '').trim()
    if (query.length === 0) {
      navigate('/')
      return
    }
    navigate(`/search?q=${encodeURIComponent(query)}`)
  }

  return (
    <form className="search-form" role="search" onSubmit={onSubmit} key={submittedQuery}>
      <label htmlFor="catalogue-search">Search</label>
      <input
        id="catalogue-search"
        name="q"
        type="search"
        defaultValue={submittedQuery}
        placeholder="Name or description"
      />
      <button type="submit">Search</button>
    </form>
  )
}

function GuestLinks() {
  return (
    <>
      <NavLink to="/login">Login</NavLink>
      <NavLink to="/register">Register</NavLink>
    </>
  )
}

function StudentLinks() {
  return (
    <>
      <NavLink to="/account">Account</NavLink>
      <NavLink to="/cart">Cart</NavLink>
      <NavLink to="/orders" end>
        My Orders
      </NavLink>
    </>
  )
}

function AdministratorLinks() {
  return (
    <>
      <NavLink to="/admin/products">Admin Products</NavLink>
      <NavLink to="/admin/orders">Admin Orders</NavLink>
    </>
  )
}
