import { useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { useAuth } from '../auth/AuthContext.ts'
import { ApiFormError } from '../auth/ApiFormError.tsx'

export function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [loginIdentifier, setLoginIdentifier] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<unknown>(null)
  const [pending, setPending] = useState(false)
  const registered = isRegisteredNotice(location.state)

  async function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)
    setPending(true)
    try {
      const user = await login({ loginIdentifier, password })
      if (user.role === 'CAMPUS_ADMINISTRATOR') {
        navigate('/admin/products', { replace: true })
        return
      }
      navigate('/', { replace: true })
    } catch (caught) {
      setError(caught)
    } finally {
      setPending(false)
    }
  }

  return (
    <section className="page">
      <h1>Login</h1>
      {registered ? <p className="form-note">Account created. Sign in to continue.</p> : null}
      <form className="auth-form" onSubmit={(event) => void onSubmit(event)}>
        <label htmlFor="login-identifier">Login identifier</label>
        <input
          id="login-identifier"
          name="loginIdentifier"
          autoComplete="username"
          value={loginIdentifier}
          onChange={(event) => setLoginIdentifier(event.target.value)}
          required
        />
        <label htmlFor="login-password">Password</label>
        <input
          id="login-password"
          name="password"
          type="password"
          autoComplete="current-password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          required
        />
        <ApiFormError error={error} />
        <button type="submit" disabled={pending}>
          {pending ? 'Signing in…' : 'Sign in'}
        </button>
      </form>
      <p>
        Need an account? <Link to="/register">Register</Link>
      </p>
    </section>
  )
}

function isRegisteredNotice(state: unknown): boolean {
  return typeof state === 'object' && state !== null && 'registered' in state && state.registered === true
}
