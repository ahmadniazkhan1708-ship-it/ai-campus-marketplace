import { Link } from 'react-router'
import { formatPrice, type Product } from '../catalogue/catalogue.ts'

export function ProductList({ products }: { products: Product[] }) {
  if (products.length === 0) {
    return <p>No products are available yet.</p>
  }

  return (
    <ul className="product-grid">
      {products.map((product) => (
        <li key={product.id}>
          <article className="product-card">
            <h2>
              <Link to={`/products/${product.id}`}>{product.name}</Link>
            </h2>
            {product.featured ? <p className="badge">Featured</p> : null}
            <p className="price">{formatPrice(product.price)}</p>
            <p>{product.category.name}</p>
            <p>{product.stock} in stock</p>
          </article>
        </li>
      ))}
    </ul>
  )
}
