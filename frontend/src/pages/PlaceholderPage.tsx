export function PlaceholderPage({ title, children }: { title: string; children: string }) {
  return (
    <section className="page">
      <h1>{title}</h1>
      <p>{children}</p>
    </section>
  )
}
