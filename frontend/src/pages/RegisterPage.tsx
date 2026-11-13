import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import { useAuth } from '../auth/AuthContext.ts'
import { ApiFormError } from '../auth/ApiFormError.tsx'

export function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [loginIdentifier, setLoginIdentifier] = useState('')
  const [password, setPassword] = useState('')
  const [displayName, setDisplayName] = useState('')
  const [error, setError] = useState<unknown>(null)
  const [pending, setPending] = useState(false)

  async function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)
    setPending(true)
    try {
      await register({
        loginIdentifier,
        password,
        displayName,
      })
      navigate('/login', { replace: true, state: { registered: true } })
    } catch (caught) {
      setError(caught)
    } finally {
      setPending(false)
    }
  }

  return (
    <section className="page">
      <h1>Register</h1>
      <p>Create a student account. Registration does not sign you in.</p>
      <form className="auth-form" onSubmit={(event) => void onSubmit(event)}>
        <label htmlFor="register-login">Login identifier</label>
        <input
          id="register-login"
          name="loginIdentifier"
          autoComplete="username"
          value={loginIdentifier}
          onChange={(event) => setLoginIdentifier(event.target.value)}
          required
        />
        <label htmlFor="register-password">Password</label>
        <input
          id="register-password"
          name="password"
          type="password"
          autoComplete="new-password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          required
        />
        <label htmlFor="register-display-name">Display name</label>
        <input
          id="register-display-name"
          name="displayName"
          autoComplete="nickname"
          value={displayName}
          onChange={(event) => setDisplayName(event.target.value)}
        />
        <ApiFormError error={error} />
        <button type="submit" disabled={pending}>
          {pending ? 'Creating account…' : 'Create account'}
        </button>
      </form>
      <p>
        Already registered? <Link to="/login">Login</Link>
      </p>
    </section>
  )
}
