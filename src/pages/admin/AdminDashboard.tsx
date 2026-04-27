import { Package, ClipboardList, Users, TrendingUp, ArrowRight } from 'lucide-react';
import { useStore } from '../../hooks/useStore';
import StatusBadge from '../../components/StatusBadge';

type AdminDashboardProps = {
  onNavigate?: (tab: `products` | `orders` | `categories` | `users`) => void;
};

export default function AdminDashboard({ onNavigate = () => {} }: AdminDashboardProps) {
  const { products, allOrders } = useStore();

  const revenue = allOrders.reduce((s, o) => s + o.total, 0);
  const confirmedOrders = allOrders.filter((o) => o.status === `Confirmed`).length;
  const shippedOrders = allOrders.filter((o) => o.status === `Shipped`).length;
  const deliveredOrders = allOrders.filter((o) => o.status === `Delivered`).length;

  const stats = [
    {
      label: `Total Products`,
      value: products.length,
      icon: <Package size={20} />,
      action: () => onNavigate(`products`),
    },
    {
      label: `Total Orders`,
      value: allOrders.length,
      icon: <ClipboardList size={20} />,
      action: () => onNavigate(`orders`),
    },
    {
      label: `Revenue`,
      value: `₹${(revenue / 1000).toFixed(1)}K`,
      icon: <TrendingUp size={20} />,
      action: () => {},
    },
    {
      label: `Customers`,
      value: 3,
      icon: <Users size={20} />,
      action: () => onNavigate(`users`),
    },
  ];

  return (
    <div data-cmp="AdminDashboard" className="p-5">
      <div className="mb-5">
        <h2 className="text-base font-bold text-foreground">Overview</h2>
        <p className="text-xs text-muted-foreground mt-0.5">All-time metrics</p>
      </div>

      {/* Stats */}
      <div className="flex gap-3 flex-wrap mb-6">
        {stats.map((stat) => (
          <button
            key={stat.label}
            onClick={stat.action}
            className="flex-1 min-w-[140px] rounded-2xl border border-border p-4 text-left transition-colors hover:bg-secondary"
            style={{ background: `var(--card)` }}
          >
            <div
              className="w-10 h-10 rounded-xl flex items-center justify-center mb-3"
              style={{ background: `var(--accent)`, color: `var(--primary)` }}
            >
              {stat.icon}
            </div>
            <p className="text-xl font-bold text-foreground">{stat.value}</p>
            <p className="text-xs text-muted-foreground mt-0.5">{stat.label}</p>
          </button>
        ))}
      </div>

      {/* Order status breakdown */}
      <div className="rounded-2xl border border-border p-4 mb-5" style={{ background: `var(--card)` }}>
        <p className="text-sm font-semibold text-foreground mb-3">Order Breakdown</p>
        <div className="flex gap-3">
          {[
            { label: `Confirmed`, value: confirmedOrders, color: `var(--status-confirmed)` },
            { label: `Shipped`, value: shippedOrders, color: `var(--status-shipped)` },
            { label: `Delivered`, value: deliveredOrders, color: `var(--status-delivered)` },
          ].map((item) => (
            <div
              key={item.label}
              className="flex-1 rounded-xl p-3 text-center"
              style={{ background: `var(--secondary)` }}
            >
              <p className="text-lg font-bold" style={{ color: item.color }}>{item.value}</p>
              <p className="text-[11px] text-muted-foreground">{item.label}</p>
            </div>
          ))}
        </div>
      </div>

      {/* Recent orders */}
      <div className="rounded-2xl border border-border" style={{ background: `var(--card)` }}>
        <div className="flex items-center justify-between px-4 py-3 border-b border-border">
          <p className="text-sm font-semibold text-foreground">Recent Orders</p>
          <button
            onClick={() => onNavigate(`orders`)}
            className="flex items-center gap-1 text-xs font-medium"
            style={{ color: `var(--primary)` }}
          >
            View all <ArrowRight size={12} />
          </button>
        </div>
        {allOrders.slice(0, 4).map((order, i) => (
          <div
            key={order.id}
            className="flex items-center gap-3 px-4 py-3"
            style={{ borderTop: i > 0 ? `1px solid var(--border)` : undefined }}
          >
            <div className="flex-1">
              <p className="text-xs font-semibold text-foreground">{order.id}</p>
              <p className="text-[11px] text-muted-foreground">{order.placedAt}</p>
            </div>
            <p className="text-xs font-bold text-foreground mr-2">₹{order.total.toLocaleString()}</p>
            <StatusBadge status={order.status} />
          </div>
        ))}
      </div>
    </div>
  );
}
