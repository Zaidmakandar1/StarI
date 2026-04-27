import { Star, Heart } from 'lucide-react';
import { Product } from '../data/mockData';
import { navigateTo, toggleWishlist } from '../store/appStore';
import { useStore } from '../hooks/useStore';

type ProductCardProps = {
  product?: Product;
};

const PLACEHOLDER: Product = {
  id: ``,
  name: `Product Name`,
  price: 999,
  category: `eyeglasses`,
  stock: 1,
  imageUrl: `https://images.unsplash.com/photo-1574258495973-f010dfbb5371?w=400&h=300&fit=crop`,
  rating: 4.0,
  reviewCount: 0,
  description: ``,
  brand: `Brand`,
  specifications: [],
  images: [],
};

export default function ProductCard({ product = PLACEHOLDER }: ProductCardProps) {
  const { wishlist } = useStore();
  const isWishlisted = wishlist.includes(product.id);
  const discount = product.originalPrice
    ? Math.round(((product.originalPrice - product.price) / product.originalPrice) * 100)
    : 0;

  const handleClick = () => {
    if (product.id) navigateTo(`product`, product.id);
  };

  const handleWishlist = (e: React.MouseEvent) => {
    e.stopPropagation();
    if (product.id) toggleWishlist(product.id);
  };

  return (
    <div
      data-cmp="ProductCard"
      onClick={handleClick}
      className="rounded-2xl border border-border overflow-hidden cursor-pointer transition-all duration-150 hover:border-primary/40 active:scale-95"
      style={{ background: `var(--card)` }}
    >
      {/* Image */}
      <div className="relative w-full" style={{ paddingTop: `75%` }}>
        <img
          src={product.imageUrl}
          alt={product.name}
          className="absolute inset-0 w-full h-full object-cover"
          onError={(e) => {
            (e.target as HTMLImageElement).src = `https://images.unsplash.com/photo-1574258495973-f010dfbb5371?w=400&h=300&fit=crop`;
          }}
        />
        {discount > 0 && (
          <span className="absolute top-2 left-2 text-[10px] font-bold px-1.5 py-0.5 rounded"
            style={{ background: `var(--status-confirmed)`, color: `var(--primary-foreground)` }}>
            -{discount}%
          </span>
        )}
        <button
          onClick={handleWishlist}
          className="absolute top-2 right-2 w-7 h-7 rounded-full flex items-center justify-center transition-colors"
          style={{ background: `var(--secondary)` }}
        >
          <Heart
            size={14}
            style={{
              fill: isWishlisted ? `var(--destructive)` : `none`,
              color: isWishlisted ? `var(--destructive)` : `var(--muted-foreground)`,
            }}
          />
        </button>
      </div>
      {/* Info */}
      <div className="p-3">
        <p className="text-[11px] text-muted-foreground mb-0.5">{product.brand}</p>
        <p className="text-sm font-medium text-foreground line-clamp-1">{product.name}</p>
        <div className="flex items-center gap-1 mt-1">
          <Star size={11} className="star-color" style={{ fill: `var(--star-color)` }} />
          <span className="text-[11px] text-muted-foreground">
            {product.rating} ({product.reviewCount})
          </span>
        </div>
        <div className="flex items-center gap-2 mt-2">
          <span className="text-sm font-bold text-foreground">₹{product.price.toLocaleString()}</span>
          {product.originalPrice && (
            <span className="text-[11px] text-muted-foreground line-through">
              ₹{product.originalPrice.toLocaleString()}
            </span>
          )}
        </div>
      </div>
    </div>
  );
}
