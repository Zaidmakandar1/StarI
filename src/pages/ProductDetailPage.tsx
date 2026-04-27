import { useState } from 'react';
import {
  ArrowLeft,
  Heart,
  Star,
  ShoppingCart,
  Zap,
  ChevronLeft,
  ChevronRight,
  Package,
  Shield,
  Truck,
} from 'lucide-react';
import { useStore } from '../hooks/useStore';
import { navigateTo, addToCart, toggleWishlist } from '../store/appStore';
import { toast } from 'sonner';

export default function ProductDetailPage() {
  const { products, selectedProductId, wishlist } = useStore();
  const product = products.find((p) => p.id === selectedProductId);
  const [imgIdx, setImgIdx] = useState(0);
  const [qty, setQty] = useState(1);
  const [activeTab, setActiveTab] = useState<`desc` | `specs`>(`desc`);

  if (!product) {
    return (
      <div className="flex-1 flex items-center justify-center text-muted-foreground text-sm">
        Product not found
      </div>
    );
  }

  const isWishlisted = wishlist.includes(product.id);
  const images = product.images.length > 0 ? product.images : [product.imageUrl];
  const discount = product.originalPrice
    ? Math.round(((product.originalPrice - product.price) / product.originalPrice) * 100)
    : 0;

  const handleAddToCart = () => {
    addToCart(product, qty);
    toast.success(`Added to cart`);
  };

  const handleBuyNow = () => {
    addToCart(product, qty);
    navigateTo(`checkout`);
  };

  return (
    <div data-cmp="ProductDetailPage" className="flex flex-col flex-1 overflow-hidden">
      {/* Scrollable content */}
      <div className="flex-1 overflow-y-auto pb-28">
        {/* Image Carousel */}
        <div className="relative" style={{ background: `var(--card)` }}>
          {/* Back button */}
          <button
            onClick={() => navigateTo(`home`)}
            className="absolute top-4 left-4 z-10 w-9 h-9 rounded-xl flex items-center justify-center"
            style={{ background: `var(--secondary)` }}
          >
            <ArrowLeft size={18} className="text-foreground" />
          </button>

          {/* Wishlist button */}
          <button
            onClick={() => toggleWishlist(product.id)}
            className="absolute top-4 right-4 z-10 w-9 h-9 rounded-xl flex items-center justify-center"
            style={{ background: `var(--secondary)` }}
          >
            <Heart
              size={18}
              style={{
                fill: isWishlisted ? `var(--destructive)` : `none`,
                color: isWishlisted ? `var(--destructive)` : `var(--foreground)`,
              }}
            />
          </button>

          {/* Image */}
          <div className="w-full" style={{ height: `280px` }}>
            <img
              src={images[imgIdx]}
              alt={product.name}
              className="w-full h-full object-cover"
              onError={(e) => {
                (e.target as HTMLImageElement).src = `https://images.unsplash.com/photo-1574258495973-f010dfbb5371?w=600&h=400&fit=crop`;
              }}
            />
          </div>

          {/* Nav arrows */}
          {images.length > 1 && (
            <>
              <button
                onClick={() => setImgIdx((i) => (i - 1 + images.length) % images.length)}
                className="absolute left-3 top-1/2 -translate-y-1/2 w-8 h-8 rounded-full flex items-center justify-center"
                style={{ background: `var(--secondary)` }}
              >
                <ChevronLeft size={16} className="text-foreground" />
              </button>
              <button
                onClick={() => setImgIdx((i) => (i + 1) % images.length)}
                className="absolute right-3 top-1/2 -translate-y-1/2 w-8 h-8 rounded-full flex items-center justify-center"
                style={{ background: `var(--secondary)` }}
              >
                <ChevronRight size={16} className="text-foreground" />
              </button>
            </>
          )}

          {/* Dots */}
          {images.length > 1 && (
            <div className="absolute bottom-3 left-1/2 -translate-x-1/2 flex gap-1.5">
              {images.map((_, i) => (
                <button
                  key={i}
                  onClick={() => setImgIdx(i)}
                  className="rounded-full transition-all"
                  style={{
                    width: i === imgIdx ? `16px` : `6px`,
                    height: `6px`,
                    background: i === imgIdx ? `var(--primary)` : `var(--muted-foreground)`,
                  }}
                />
              ))}
            </div>
          )}
        </div>

        {/* Thumbnails */}
        {images.length > 1 && (
          <div
            className="flex gap-2 px-4 py-3 border-b border-border overflow-x-auto scrollbar-hide"
            style={{ background: `var(--card)` }}
          >
            {images.map((img, i) => (
              <button
                key={i}
                onClick={() => setImgIdx(i)}
                className="flex-shrink-0 w-14 h-14 rounded-xl overflow-hidden border-2 transition-colors"
                style={{ borderColor: i === imgIdx ? `var(--primary)` : `var(--border)` }}
              >
                <img src={img} alt="" className="w-full h-full object-cover" />
              </button>
            ))}
          </div>
        )}

        {/* Product Info */}
        <div className="px-4 pt-4 pb-3" style={{ background: `var(--card)` }}>
          <div className="flex items-start justify-between">
            <div className="flex-1">
              <p className="text-xs text-muted-foreground mb-0.5">{product.brand}</p>
              <h1 className="text-lg font-bold text-foreground leading-snug">{product.name}</h1>
            </div>
          </div>

          <div className="flex items-center gap-2 mt-2">
            <div className="flex items-center gap-1 px-2 py-0.5 rounded-lg" style={{ background: `var(--accent)` }}>
              <Star size={12} style={{ fill: `var(--star-color)`, color: `var(--star-color)` }} />
              <span className="text-xs font-semibold" style={{ color: `var(--accent-foreground)` }}>
                {product.rating}
              </span>
            </div>
            <span className="text-xs text-muted-foreground">{product.reviewCount} reviews</span>
            <span className="text-xs text-muted-foreground">•</span>
            <span
              className="text-xs font-medium"
              style={{ color: product.stock > 5 ? `var(--status-confirmed)` : `var(--destructive)` }}
            >
              {product.stock > 5 ? `In Stock` : product.stock === 0 ? `Out of Stock` : `Only ${product.stock} left`}
            </span>
          </div>

          {/* Price */}
          <div className="flex items-center gap-3 mt-3">
            <span className="text-2xl font-bold text-foreground">₹{product.price.toLocaleString()}</span>
            {product.originalPrice && (
              <>
                <span className="text-sm text-muted-foreground line-through">
                  ₹{product.originalPrice.toLocaleString()}
                </span>
                <span
                  className="text-xs font-bold px-2 py-0.5 rounded-lg"
                  style={{ background: `var(--status-confirmed)`, color: `#d4f5ee` }}
                >
                  {discount}% OFF
                </span>
              </>
            )}
          </div>
        </div>

        {/* Quantity */}
        <div className="px-4 py-3 flex items-center gap-4 border-t border-border">
          <span className="text-sm text-muted-foreground">Quantity</span>
          <div className="flex items-center gap-3">
            <button
              onClick={() => setQty((q) => Math.max(1, q - 1))}
              className="w-8 h-8 rounded-xl flex items-center justify-center border border-border text-foreground font-bold"
              style={{ background: `var(--secondary)` }}
            >
              -
            </button>
            <span className="text-sm font-semibold text-foreground w-6 text-center">{qty}</span>
            <button
              onClick={() => setQty((q) => Math.min(product.stock, q + 1))}
              className="w-8 h-8 rounded-xl flex items-center justify-center border border-border text-foreground font-bold"
              style={{ background: `var(--secondary)` }}
            >
              +
            </button>
          </div>
        </div>

        {/* Delivery info */}
        <div className="px-4 py-3 border-t border-border flex gap-4">
          {[
            { icon: <Truck size={14} />, label: `Free Delivery` },
            { icon: <Shield size={14} />, label: `1 Year Warranty` },
            { icon: <Package size={14} />, label: `Easy Returns` },
          ].map((item) => (
            <div key={item.label} className="flex items-center gap-1.5 flex-1">
              <span style={{ color: `var(--primary)` }}>{item.icon}</span>
              <span className="text-[11px] text-muted-foreground">{item.label}</span>
            </div>
          ))}
        </div>

        {/* Description / Specs tabs */}
        <div className="px-4 pt-4">
          <div className="flex gap-1 mb-4 p-1 rounded-xl" style={{ background: `var(--card)` }}>
            <button
              onClick={() => setActiveTab(`desc`)}
              className="flex-1 py-2 rounded-lg text-xs font-medium transition-colors"
              style={{
                background: activeTab === `desc` ? `var(--primary)` : `transparent`,
                color: activeTab === `desc` ? `var(--primary-foreground)` : `var(--muted-foreground)`,
              }}
            >
              Description
            </button>
            <button
              onClick={() => setActiveTab(`specs`)}
              className="flex-1 py-2 rounded-lg text-xs font-medium transition-colors"
              style={{
                background: activeTab === `specs` ? `var(--primary)` : `transparent`,
                color: activeTab === `specs` ? `var(--primary-foreground)` : `var(--muted-foreground)`,
              }}
            >
              Specifications
            </button>
          </div>

          {activeTab === `desc` ? (
            <p className="text-sm text-muted-foreground leading-relaxed">{product.description}</p>
          ) : (
            <div className="flex flex-col gap-0 rounded-xl overflow-hidden border border-border">
              {product.specifications.map((spec, i) => (
                <div
                  key={i}
                  className="flex items-center px-4 py-2.5"
                  style={{ background: i % 2 === 0 ? `var(--card)` : `var(--secondary)` }}
                >
                  <span className="text-xs text-muted-foreground w-36">{spec.label}</span>
                  <span className="text-xs font-medium text-foreground">{spec.value}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Sticky bottom bar */}
      <div
        className="absolute bottom-0 left-0 right-0 px-4 py-3 flex gap-3 border-t border-border"
        style={{ background: `var(--card)` }}
      >
        <button
          onClick={handleAddToCart}
          className="flex-1 flex items-center justify-center gap-2 py-3.5 rounded-xl border border-primary text-sm font-semibold transition-opacity hover:opacity-80"
          style={{ color: `var(--primary)` }}
        >
          <ShoppingCart size={16} />
          Add to Cart
        </button>
        <button
          onClick={handleBuyNow}
          className="flex-1 flex items-center justify-center gap-2 py-3.5 rounded-xl text-sm font-semibold transition-opacity hover:opacity-80"
          style={{ background: `var(--primary)`, color: `var(--primary-foreground)` }}
        >
          <Zap size={16} />
          Buy Now
        </button>
      </div>
    </div>
  );
}
