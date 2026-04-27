import { useState } from 'react';
import { Search, ChevronDown } from 'lucide-react';
import { useStore } from '../../hooks/useStore';
import { updateOrderStatus } from '../../store/appStore';
import { Order } from '../../data/mockData';
import StatusBadge from '../../components/StatusBadge';
import { toast } from 'sonner';

const STATUS_FLOW: Record<`Confirmed` | `Shipped` | `Delivered`, (`Confirmed` | `Shipped` | `Delivered`) | null> = {
  Confirmed: `Shipped`,
  Shipped: `Delivered`,
  Delivered: null,
};

export default function AdminOrders() {
  const { allOrders } = useStore();
  const [search, setSearch] = useState(``);
  const [statusFilter, setStatusFilter] = useState<`all` | `Confirmed` | `Shipped` | `Delivered`>(`all`);

  const filtered = allOrders.filter((o) => {
    const matchSearch =
      o.id.toLowerCase().includes(search.toLowerCase()) ||
      o.address.city.toLowerCase().includes(search.toLowerCase());
    const matchStatus = statusFilter === `all` || o.status === statusFilter;
    return matchSearch && matchStatus;
  });

  const handleAdvanceStatus = (order: Order) => {
    const next = STATUS_FLOW[order.status];
    if (!next) return;
    updateOrderStatus(order.id, next);
    console.log(`Order ${order.id} status updated: ${order.status} → ${next}`);
    toast.success(`Order ${order.id} → ${next}`);
  };

  return (
    <div data-cmp="AdminOrders" className="p-5">
      {/* Header */}
      <div className="mb-4">
        <h2 className="text-base font-bold text-foreground">Orders</h2>
        <p className="text-xs text-muted-foreground">{allOrders.length} total</p>
      </div>

      {/* Filters */}
      <div className="flex gap-3 mb-4">
        <div
          className="flex items-center gap-2 px-3 py-2.5 rounded-xl border border-border flex-1"
          style={{ background: `var(--card)` }}
        >
          <Search size={14} className="text-muted-foreground" />
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search orders..."
            className="flex-1 bg-transparent text-sm text-foreground placeholder-muted-foreground outline-none"
          />
        </div>

        <div
          className="relative flex items-center gap-2 px-3 py-2.5 rounded-xl border border-border"
          style={{ background: `var(--card)` }}
        >
          <select
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value as typeof statusFilter)}
            className="bg-transparent text-sm text-foreground outline-none appearance-none pr-5"
          >
            <option value="all">All</option>
            <option value="Confirmed">Confirmed</option>
            <option value="Shipped">Shipped</option>
            <option value="Delivered">Delivered</option>
          </select>
          <ChevronDown size={12} className="text-muted-foreground absolute right-3 pointer-events-none" />
        </div>
      </div>

      {/* Orders */}
      <div className="flex flex-col gap-3">
        {filtered.length === 0 ? (
          <div className="py-10 text-center text-sm text-muted-foreground">No orders found</div>
        ) : (
          filtered.map((order) => (
            <div
              key={order.id}
              className="rounded-2xl border border-border overflow-hidden"
              style={{ background: `var(--card)` }}
            >
              {/* Header row */}
              <div
                className="flex items-center justify-between px-4 py-3"
                style={{ background: `var(--secondary)` }}
              >
                <div>
                  <p className="text-xs font-bold text-foreground">{order.id}</p>
                  <p className="text-[11px] text-muted-foreground">{order.placedAt} · User {order.userId}</p>
                </div>
                <div className="flex items-center gap-2">
                  <StatusBadge status={order.status} />
                </div>
              </div>

              {/* Items preview */}
              <div className="px-4 py-3">
                {order.items.map((item, i) => (
                  <div
                    key={item.product.id}
                    className="flex items-center gap-3"
                    style={{ marginTop: i > 0 ? `8px` : 0 }}
                  >
                    <img
                      src={item.product.imageUrl}
                      className="w-10 h-10 rounded-xl object-cover"
                      alt={item.product.name}
                      onError={(e) => {
                        (e.target as HTMLImageElement).src = `https://images.unsplash.com/photo-1574258495973-f010dfbb5371?w=100&h=100&fit=crop`;
                      }}
                    />
                    <div className="flex-1">
                      <p className="text-xs text-foreground truncate">{item.product.name}</p>
                      <p className="text-[11px] text-muted-foreground">Qty: {item.quantity}</p>
                    </div>
                    <span className="text-xs font-semibold text-foreground">₹{(item.product.price * item.quantity).toLocaleString()}</span>
                  </div>
                ))}
              </div>

              {/* Footer row */}
              <div className="flex items-center justify-between px-4 py-3 border-t border-border">
                <div>
                  <p className="text-[11px] text-muted-foreground">{order.address.city} · {order.paymentMethod}</p>
                  <p className="text-sm font-bold text-foreground">₹{order.total.toLocaleString()}</p>
                </div>
                {STATUS_FLOW[order.status] && (
                  <button
                    onClick={() => handleAdvanceStatus(order)}
                    className="px-4 py-2 rounded-xl text-xs font-semibold text-primary-foreground"
                    style={{ background: `var(--primary)` }}
                  >
                    Mark as {STATUS_FLOW[order.status]}
                  </button>
                )}
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
