import { Link } from 'react-router-dom';
import './ProductCard.css';

export default function ProductCard({ product }) {
  const image = product.imageUrls?.[0] || 'https://via.placeholder.com/250x300?text=Product';
  const price = product.price?.toFixed(2) ?? '0.00';
  const mrp = product.mrp?.toFixed(2) ?? '0.00';

  return (
    <article className="product-card">
      <Link to={`/products/${product.id}`}>
        <img src={image} alt={product.name} />
      </Link>
      <div className="product-meta">
        <p className="product-brand">{product.brand}</p>
        <h3 className="product-name">
          <Link to={`/products/${product.id}`}>{product.name}</Link>
        </h3>
        <div className="product-pricing">
          <span className="price">₹{price}</span>
          <span className="mrp">₹{mrp}</span>
        </div>
      </div>
    </article>
  );
}
