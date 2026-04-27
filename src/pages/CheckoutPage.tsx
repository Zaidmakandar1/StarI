import { useState } from 'react';
import { ArrowLeft, MapPin, CreditCard, Smartphone, Banknote, ChevronRight, CheckCircle } from 'lucide-react';
import { useStore } from '../hooks/useStore';
import { navigateTo, placeOrder } from '../store/appStore';
import { MOCK_ADDRESSES, Order } from '../data/mockData';
import { toast } from 'sonner';

const PAYMENT_METHODS = [
  { id: `upi`, label: `UPI`, icon: <Smartphone size={16} /> },
  { id: `card`, label: `Credit / Debit Card`, icon: <CreditCard size={16} /> },
  { id: `cod`, label: `Cash on Delivery`, icon: <Banknote size={16} /> },
];

export default function CheckoutPage() {
  const { cartItems, currentUser } = useStore();
  const [selectedAddress, setSelectedAddress] = useState(MOCK_ADDRESSES[0].id);
  const [selectedPayment, setSelectedPayment] = useState(`upi`);
  const [placing, setPlacing] = useState(false);
  const [step, setStep] = useState<`address` | `payment` | `summary`>(`address`);

  const subtotal = cartItems.reduce((sum, item) => sum + item.product.price * item.quantity, 0);
  const deliveryFee = subtotal < 999 ? 49 : 0;
  const total = subtotal + deliveryFee;

  const address = MOCK_ADDRESSES.find((a) => a.id === selectedAddress) || MOCK_ADDRESSES[0];

  const handlePlaceOrder = () => {
    setPlacing(true);
    console.log(`Placing order...`, { cartItems, total, selectedPayment });
    setTimeout(() => {
      const order: Order = {
        id: `ORD-2024-${String(Date.now()).slice(-4)}`,
        userId: currentUser?.id || `u1`,
        items: cartItems.map((c) => ({ product: c.product, quantity: c.quantity })),
        total,
        status: `Confirmed`,
        address,
        placedAt: new Date().toISOString().split(`T`)[0],
        paymentMethod: PAYMENT_METHODS.find((p) => p.id === selectedPayment)?.label || `UPI`,
      };
      placeOrder(order);
      setPlacing(false);
      navigateTo(`orders`);
      toast.success(`Order placed successfully!`);
    }, 1200);
  };

  const stepLabels = [`address`, `payment`, `summary`];
  const stepIdx = stepLabels.indexOf(step);

  return (
    <div data-cmp="CheckoutPage" className="flex flex-col flex-1 overflow-hidden">
      {/* Header */}
      <div className="px-4 pt-5 pb-4 border-b border-border flex items-center gap-3"
        style={{ background: `var(--card)` }}>
        <button
          onClick={() => {
            if (step === `address`) navigateTo(`cart`);
            else if (step === `payment`) setStep(`address`);
            else setStep(`payment`);
          }}
          className="w-9 h-9 rounded-xl flex items-center justify-center"
          style={{ background: `var(--secondary)` }}
        >
          <ArrowLeft size={17} className="text-foreground" />
        </button>
        <div>
          <h1 className="text-base font-bold text-foreground">Checkout</h1>
          <p className="text-[11px] text-muted-foreground capitalize">{step}</p>
        </div>
      </div>

      {/* Step indicator */}
      <div className="px-4 py-3 flex items-center gap-2" style={{ background: `var(--card)` }}>
        {[`Address`, `Payment`, `Summary`].map((s, i) => (
          <div key={s} className="flex items-center gap-2 flex-1">
            <div className="flex items-center gap-1.5">
              <div
                className="w-6 h-6 rounded-full flex items-center justify-center text-[10px] font-bold"
                style={{
                  background: i <= stepIdx ? `var(--primary)` : `var(--secondary)`,
                  color: i <= stepIdx ? `var(--primary-foreground)` : `var(--muted-foreground)`,
                }}
              >
                {i < stepIdx ? <CheckCircle size={12} /> : i + 1}
              </div>
              <span
                className="text-[11px] font-medium"
                style={{ color: i <= stepIdx ? `var(--primary)` : `var(--muted-foreground)` }}
              >
                {s}
              </span>
            </div>
            {i < 2 && (
              <div
                className="flex-1 h-px"
                style={{ background: i < stepIdx ? `var(--primary)` : `var(--border)` }}
              />
            )}
          </div>
        ))}
      </div>

      <div className="flex-1 overflow-y-auto pb-28 px-4 pt-4">
        {step === `address` && (
          <div>
            <p className="text-sm font-semibold text-foreground mb-3">Select Delivery Address</p>
            <div className="flex flex-col gap-3">
              {MOCK_ADDRESSES.map((addr) => (
                <button
                  key={addr.id}
                  onClick={() => setSelectedAddress(addr.id)}
                  className="w-full text-left rounded-2xl p-4 border-2 transition-colors"
                  style={{
                    background: `var(--card)`,
                    borderColor: selectedAddress === addr.id ? `var(--primary)` : `var(--border)`,
                  }}
                >
                  <div className="flex items-start gap-3">
                    <div
                      className="w-8 h-8 rounded-xl flex items-center justify-center flex-shrink-0"
                      style={{
                        background: selectedAddress === addr.id ? `var(--accent)` : `var(--secondary)`,
                      }}
                    >
                      <MapPin size={14} style={{ color: `var(--primary)` }} />
                    </div>
                    <div>
                      <div className="flex items-center gap-2 mb-0.5">
                        <span className="text-xs font-semibold text-foreground">{addr.label}</span>
                        {addr.isDefault && (
                          <span className="text-[10px] px-1.5 py-0.5 rounded font-medium badge-muted">Default</span>
                        )}
                      </div>
                      <p className="text-xs text-muted-foreground">{addr.line1}, {addr.line2}</p>
                      <p className="text-xs text-muted-foreground">{addr.city} - {addr.pincode}</p>
                    </div>
                  </div>
                </button>
              ))}
            </div>
          </div>
        )}

        {step === `payment` && (
          <div>
            <p className="text-sm font-semibold text-foreground mb-3">Payment Method</p>
            <div className="flex flex-col gap-3">
              {PAYMENT_METHODS.map((pm) => (
                <button
                  key={pm.id}
                  onClick={() => setSelectedPayment(pm.id)}
                  className="w-full text-left rounded-2xl p-4 border-2 transition-colors flex items-center gap-3"
                  style={{
                    background: `var(--card)`,
                    borderColor: selectedPayment === pm.id ? `var(--primary)` : `var(--border)`,
                  }}
                >
                  <div
                    className="w-9 h-9 rounded-xl flex items-center justify-center flex-shrink-0"
                    style={{
                      background: selectedPayment === pm.id ? `var(--accent)` : `var(--secondary)`,
                      color: `var(--primary)`,
                    }}
                  >
                    {pm.icon}
                  </div>
                  <span className="text-sm font-medium text-foreground">{pm.label}</span>
                  {selectedPayment === pm.id && (
                    <CheckCircle size={16} className="ml-auto" style={{ color: `var(--primary)` }} />
                  )}
                </button>
              ))}
            </div>
          </div>
        )}

        {step === `summary` && (
          <div>
            <p className="text-sm font-semibold text-foreground mb-3">Order Summary</p>
            {/* Items */}
            <div className="rounded-2xl border border-border overflow-hidden mb-4" style={{ background: `var(--card)` }}>
              {cartItems.map((item, i) => (
                <div
                  key={item.product.id}
                  className="flex items-center gap-3 px-4 py-3"
                  style={{ borderTop: i > 0 ? `1px solid var(--border)` : undefined }}
                >
                  <img
                    src={item.product.imageUrl}
                    className="w-12 h-12 rounded-xl object-cover flex-shrink-0"
                    alt={item.product.name}
                  />
                  <div className="flex-1">
                    <p className="text-xs font-medium text-foreground line-clamp-1">{item.product.name}</p>
                    <p className="text-[11px] text-muted-foreground">Qty: {item.quantity}</p>
                  </div>
                  <span className="text-xs font-semibold text-foreground">
                    ₹{(item.product.price * item.quantity).toLocaleString()}
                  </span>
                </div>
              ))}
            </div>

            {/* Address */}
            <div className="rounded-2xl border border-border p-4 mb-4" style={{ background: `var(--card)` }}>
              <p className="text-xs font-semibold text-muted-foreground mb-1.5">Deliver to</p>
              <p className="text-sm font-medium text-foreground">{address.label}</p>
              <p className="text-xs text-muted-foreground">{address.line1}, {address.line2}</p>
              <p className="text-xs text-muted-foreground">{address.city} - {address.pincode}</p>
            </div>

            {/* Totals */}
            <div className="rounded-2xl border border-border p-4" style={{ background: `var(--card)` }}>
              <div className="flex flex-col gap-2">
                <div className="flex justify-between">
                  <span className="text-xs text-muted-foreground">Subtotal</span>
                  <span className="text-xs text-foreground">₹{subtotal.toLocaleString()}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-xs text-muted-foreground">Delivery</span>
                  <span className="text-xs" style={{ color: deliveryFee === 0 ? `var(--status-confirmed)` : `var(--foreground)` }}>
                    {deliveryFee === 0 ? `FREE` : `₹${deliveryFee}`}
                  </span>
                </div>
                <div className="h-px" style={{ background: `var(--border)` }} />
                <div className="flex justify-between">
                  <span className="text-sm font-bold text-foreground">Total</span>
                  <span className="text-sm font-bold text-foreground">₹{total.toLocaleString()}</span>
                </div>
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Bottom CTA */}
      <div className="absolute bottom-0 left-0 right-0 px-4 py-4 border-t border-border" style={{ background: `var(--card)` }}>
        <button
          onClick={() => {
            if (step === `address`) setStep(`payment`);
            else if (step === `payment`) setStep(`summary`);
            else handlePlaceOrder();
          }}
          disabled={placing}
          className="w-full flex items-center justify-between py-4 px-5 rounded-xl text-sm font-semibold text-primary-foreground transition-opacity hover:opacity-90 disabled:opacity-60"
          style={{ background: `var(--primary)` }}
        >
          <span>{placing ? `Placing Order...` : step === `summary` ? `Place Order` : `Continue`}</span>
          <ChevronRight size={16} />
        </button>
      </div>
    </div>
  );
}
