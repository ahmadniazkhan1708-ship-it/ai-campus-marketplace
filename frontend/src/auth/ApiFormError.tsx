import { ApiError } from '../api/client.ts'

export function ApiFormError({ error }: { error: unknown }) {
  if (error === null) {
    return null
  }
  if (!(error instanceof ApiError)) {
    const message = error instanceof Error ? error.message : 'The request failed.'
    return (
      <p className="form-error" role="alert">
        {message}
      </p>
    )
  }

  return (
    <div className="form-error" role="alert">
      <p>{error.message}</p>
      {error.details !== undefined && error.details.length > 0 ? (
        <ul>
          {error.details.map((detail, index) => (
            <li key={`${detail}-${index}`}>{detail}</li>
          ))}
        </ul>
      ) : null}
    </div>
  )
}
