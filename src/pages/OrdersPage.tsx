import { Package, ChevronRight, Calendar, MapPin, CreditCard } from 'lucide-react';
import { useStore } from '../hooks/useStore';
import StatusBadge from '../components/StatusBadge';

export default function OrdersPage() {
  const { orders } = useStore();

  if (orders.length === 0) {
    return (
      <div
        data-cmp="OrdersPage"
        className="flex-1 flex flex-col items-center justify-center px-6 pb-20"
      >
        <div
          className="w-20 h-20 rounded-full flex items-center justify-center mb-5"
          style={{ background: `var(--card)` }}
        >
          <Package size={36} className="text-muted-foreground" />
        </div>
        <p className="text-base font-semibold text-foreground mb-2">No orders yet</p>
        <p className="text-sm text-muted-foreground text-center">
          Your orders will appear here once you make a purchase
        </p>
      </div>
    );
  }

  return (
    <div data-cmp="OrdersPage" className="flex flex-col flex-1 overflow-hidden">
      {/* Header */}
      <div className="px-4 pt-5 pb-4 border-b border-border" style={{ background: `var(--card)` }}>
        <h1 className="text-lg font-bold text-foreground">My Orders</h1>
        <p className="text-xs text-muted-foreground mt-0.5">{orders.length} order{orders.length !== 1 ? `s` : ``}</p>
      </div>

      <div className="flex-1 overflow-y-auto pb-20">
        <div className="flex flex-col gap-3 p-4">
          {orders.map((order) => (
            <div
              key={order.id}
              className="rounded-2xl border border-border overflow-hidden"
              style={{ background: `var(--card)` }}
            >
              {/* Order header */}
              <div className="flex items-center justify-between px-4 py-3 border-b border-border">
                <div>
                  <p className="text-xs font-semibold text-foreground">{order.id}</p>
                  <div className="flex items-center gap-1 mt-0.5">
                    <Calendar size={11} className="text-muted-foreground" />
                    <span className="text-[11px] text-muted-foreground">{order.placedAt}</span>
                  </div>
                </div>
                <StatusBadge status={order.status} />
              </div>

              {/* Items */}
              <div className="px-4 py-3">
                {order.items.map((item, i) => (
                  <div
                    key={item.product.id}
                    className="flex items-center gap-3"
                    style={{ marginTop: i > 0 ? `10px` : 0 }}
                  >
                    <img
                      src={item.product.imageUrl}
                      alt={item.product.name}
                      className="w-12 h-12 rounded-xl object-cover flex-shrink-0"
                      onError={(e) => {
                        (e.target as HTMLImageElement).src = `https://images.unsplash.com/photo-1574258495973-f010dfbb5371?w=200&h=200&fit=crop`;
                      }}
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

              {/* Footer */}
              <div
                className="flex items-center justify-between px-4 py-3 border-t border-border"
                style={{ background: `var(--secondary)` }}
              >
                <div className="flex items-center gap-3">
                  <div className="flex items-center gap-1">
                    <MapPin size={11} className="text-muted-foreground" />
                    <span className="text-[11px] text-muted-foreground">{order.address.city}</span>
                  </div>
                  <div className="flex items-center gap-1">
                    <CreditCard size={11} className="text-muted-foreground" />
                    <span className="text-[11px] text-muted-foreground">{order.paymentMethod}</span>
                  </div>
                </div>
                <div className="flex items-center gap-1">
                  <span className="text-xs font-bold text-foreground">₹{order.total.toLocaleString()}</span>
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
