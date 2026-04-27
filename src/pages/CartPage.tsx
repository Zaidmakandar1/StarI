import { ShoppingCart, Trash2, Plus, Minus, ArrowRight, Tag } from 'lucide-react';
import { useStore } from '../hooks/useStore';
import { removeFromCart, updateCartQuantity, navigateTo } from '../store/appStore';

export default function CartPage() {
  const { cartItems } = useStore();

  const subtotal = cartItems.reduce((sum, item) => sum + item.product.price * item.quantity, 0);
  const savings = cartItems.reduce((sum, item) => {
    const orig = item.product.originalPrice || item.product.price;
    return sum + (orig - item.product.price) * item.quantity;
  }, 0);
  const deliveryFee = subtotal > 0 && subtotal < 999 ? 49 : 0;
  const total = subtotal + deliveryFee;

  if (cartItems.length === 0) {
    return (
      <div
        data-cmp="CartPage"
        className="flex-1 flex flex-col items-center justify-center px-6 pb-20"
      >
        <div
          className="w-20 h-20 rounded-full flex items-center justify-center mb-5"
          style={{ background: `var(--card)` }}
        >
          <ShoppingCart size={36} className="text-muted-foreground" />
        </div>
        <p className="text-base font-semibold text-foreground mb-2">Your cart is empty</p>
        <p className="text-sm text-muted-foreground text-center mb-6">
          Browse products and add items to your cart
        </p>
        <button
          onClick={() => navigateTo(`home`)}
          className="px-8 py-3 rounded-xl text-sm font-semibold text-primary-foreground"
          style={{ background: `var(--primary)` }}
        >
          Start Shopping
        </button>
      </div>
    );
  }

  return (
    <div data-cmp="CartPage" className="flex flex-col flex-1 overflow-hidden">
      {/* Header */}
      <div className="px-4 pt-5 pb-4 border-b border-border" style={{ background: `var(--card)` }}>
        <h1 className="text-lg font-bold text-foreground">Cart</h1>
        <p className="text-xs text-muted-foreground mt-0.5">{cartItems.length} item{cartItems.length !== 1 ? `s` : ``}</p>
      </div>

      <div className="flex-1 overflow-y-auto pb-32">
        {/* Cart Items */}
        <div className="flex flex-col gap-3 p-4">
          {cartItems.map((item) => (
            <div
              key={item.product.id}
              className="rounded-2xl border border-border p-3 flex gap-3"
              style={{ background: `var(--card)` }}
            >
              <img
                src={item.product.imageUrl}
                alt={item.product.name}
                className="w-20 h-20 rounded-xl object-cover flex-shrink-0"
                onError={(e) => {
                  (e.target as HTMLImageElement).src = `https://images.unsplash.com/photo-1574258495973-f010dfbb5371?w=200&h=200&fit=crop`;
                }}
              />
              <div className="flex-1 flex flex-col justify-between">
                <div>
                  <p className="text-[11px] text-muted-foreground">{item.product.brand}</p>
                  <p className="text-sm font-medium text-foreground line-clamp-1">{item.product.name}</p>
                  <div className="flex items-center gap-2 mt-1">
                    <span className="text-sm font-bold text-foreground">₹{item.product.price.toLocaleString()}</span>
                    {item.product.originalPrice && (
                      <span className="text-[11px] text-muted-foreground line-through">
                        ₹{item.product.originalPrice.toLocaleString()}
                      </span>
                    )}
                  </div>
                </div>
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-2">
                    <button
                      onClick={() => updateCartQuantity(item.product.id, item.quantity - 1)}
                      className="w-7 h-7 rounded-lg flex items-center justify-center border border-border"
                      style={{ background: `var(--secondary)` }}
                    >
                      <Minus size={12} className="text-foreground" />
                    </button>
                    <span className="text-sm font-semibold text-foreground w-5 text-center">{item.quantity}</span>
                    <button
                      onClick={() => updateCartQuantity(item.product.id, item.quantity + 1)}
                      className="w-7 h-7 rounded-lg flex items-center justify-center border border-border"
                      style={{ background: `var(--secondary)` }}
                    >
                      <Plus size={12} className="text-foreground" />
                    </button>
                  </div>
                  <button
                    onClick={() => removeFromCart(item.product.id)}
                    className="w-7 h-7 rounded-lg flex items-center justify-center"
                    style={{ background: `var(--secondary)` }}
                  >
                    <Trash2 size={13} style={{ color: `var(--destructive)` }} />
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>

        {/* Coupon */}
        <div className="mx-4 mb-4 rounded-2xl border border-dashed border-border p-3 flex items-center gap-3"
          style={{ background: `var(--card)` }}>
          <Tag size={16} style={{ color: `var(--primary)` }} />
          <input
            placeholder="Enter coupon code"
            className="flex-1 bg-transparent text-sm text-foreground placeholder-muted-foreground outline-none"
          />
          <button className="text-xs font-semibold" style={{ color: `var(--primary)` }}>Apply</button>
        </div>

        {/* Price Summary */}
        <div className="mx-4 rounded-2xl border border-border p-4" style={{ background: `var(--card)` }}>
          <p className="text-sm font-semibold text-foreground mb-3">Price Details</p>
          <div className="flex flex-col gap-2">
            <div className="flex justify-between">
              <span className="text-xs text-muted-foreground">Subtotal ({cartItems.length} items)</span>
              <span className="text-xs text-foreground">₹{subtotal.toLocaleString()}</span>
            </div>
            {savings > 0 && (
              <div className="flex justify-between">
                <span className="text-xs text-muted-foreground">Discount</span>
                <span className="text-xs" style={{ color: `var(--status-confirmed)` }}>-₹{savings.toLocaleString()}</span>
              </div>
            )}
            <div className="flex justify-between">
              <span className="text-xs text-muted-foreground">Delivery</span>
              <span className="text-xs" style={{ color: deliveryFee === 0 ? `var(--status-confirmed)` : `var(--foreground)` }}>
                {deliveryFee === 0 ? `FREE` : `₹${deliveryFee}`}
              </span>
            </div>
            <div className="h-px my-1" style={{ background: `var(--border)` }} />
            <div className="flex justify-between">
              <span className="text-sm font-semibold text-foreground">Total</span>
              <span className="text-sm font-bold text-foreground">₹{total.toLocaleString()}</span>
            </div>
          </div>
        </div>
      </div>

      {/* Checkout button */}
      <div
        className="absolute bottom-0 left-0 right-0 px-4 py-4 border-t border-border"
        style={{ background: `var(--card)` }}
      >
        <button
          onClick={() => navigateTo(`checkout`)}
          className="w-full flex items-center justify-between py-4 px-5 rounded-xl text-sm font-semibold text-primary-foreground transition-opacity hover:opacity-90"
          style={{ background: `var(--primary)` }}
        >
          <span>Proceed to Checkout</span>
          <div className="flex items-center gap-2">
            <span>₹{total.toLocaleString()}</span>
            <ArrowRight size={16} />
          </div>
        </button>
      </div>
    </div>
  );
}
