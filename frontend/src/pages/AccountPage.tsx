import { useAuth } from '../auth/AuthContext.ts'

export function AccountPage() {
  const { user } = useAuth()
  if (user === null) {
    return null
  }

  return (
    <section className="page">
      <h1>Account</h1>
      <dl className="account-details">
        <div>
          <dt>Display name</dt>
          <dd>{user.displayName ?? 'Not provided'}</dd>
        </div>
        <div>
          <dt>Login identifier</dt>
          <dd>{user.loginIdentifier}</dd>
        </div>
        <div>
          <dt>Role</dt>
          <dd>{user.role}</dd>
        </div>
      </dl>
    </section>
  )
}
