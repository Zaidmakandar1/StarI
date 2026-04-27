import { useState } from 'react';
import { Search, ChevronDown, ChevronUp, User, Shield } from 'lucide-react';
import { useStore } from '../../hooks/useStore';
import { ALL_USERS } from '../../data/mockData';
import StatusBadge from '../../components/StatusBadge';

export default function AdminUsers() {
  const { allOrders } = useStore();
  const [search, setSearch] = useState(``);
  const [expandedId, setExpandedId] = useState<string | null>(null);

  const filtered = ALL_USERS.filter(
    (u) =>
      u.name.toLowerCase().includes(search.toLowerCase()) ||
      u.email.toLowerCase().includes(search.toLowerCase())
  );

  const getUserOrders = (userId: string) => allOrders.filter((o) => o.userId === userId);

  return (
    <div data-cmp="AdminUsers" className="p-5">
      <div className="mb-4">
        <h2 className="text-base font-bold text-foreground">Users</h2>
        <p className="text-xs text-muted-foreground">{ALL_USERS.length} registered</p>
      </div>

      {/* Search */}
      <div
        className="flex items-center gap-2 px-3 py-2.5 rounded-xl border border-border mb-4"
        style={{ background: `var(--card)` }}
      >
        <Search size={14} className="text-muted-foreground" />
        <input
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder="Search users..."
          className="flex-1 bg-transparent text-sm text-foreground placeholder-muted-foreground outline-none"
        />
      </div>

      {/* User list */}
      <div className="flex flex-col gap-3">
        {filtered.map((user) => {
          const userOrders = getUserOrders(user.id);
          const isExpanded = expandedId === user.id;
          const totalSpent = userOrders.reduce((s, o) => s + o.total, 0);

          return (
            <div
              key={user.id}
              className="rounded-2xl border border-border overflow-hidden"
              style={{ background: `var(--card)` }}
            >
              <button
                onClick={() => setExpandedId(isExpanded ? null : user.id)}
                className="w-full flex items-center gap-3 px-4 py-3.5 transition-colors hover:bg-secondary"
              >
                <div className="relative flex-shrink-0">
                  <img
                    src={user.avatar}
                    alt={user.name}
                    className="w-10 h-10 rounded-xl object-cover"
                    onError={(e) => {
                      (e.target as HTMLImageElement).src = `https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&h=100&fit=crop`;
                    }}
                  />
                  {user.role === `admin` && (
                    <div
                      className="absolute -bottom-1 -right-1 w-5 h-5 rounded-full flex items-center justify-center border-2 border-card"
                      style={{ background: `var(--primary)` }}
                    >
                      <Shield size={9} className="text-primary-foreground" />
                    </div>
                  )}
                </div>
                <div className="flex-1 text-left">
                  <div className="flex items-center gap-2">
                    <p className="text-sm font-semibold text-foreground">{user.name}</p>
                    {user.role === `admin` && (
                      <span className="text-[10px] font-bold px-1.5 py-0.5 rounded badge-muted">Admin</span>
                    )}
                  </div>
                  <p className="text-[11px] text-muted-foreground">{user.email}</p>
                </div>
                <div className="text-right mr-2">
                  <p className="text-xs font-bold text-foreground">{userOrders.length} orders</p>
                  <p className="text-[11px] text-muted-foreground">₹{totalSpent.toLocaleString()}</p>
                </div>
                {isExpanded ? (
                  <ChevronUp size={14} className="text-muted-foreground flex-shrink-0" />
                ) : (
                  <ChevronDown size={14} className="text-muted-foreground flex-shrink-0" />
                )}
              </button>

              {isExpanded && (
                <div className="border-t border-border">
                  {/* User details */}
                  <div
                    className="px-4 py-3 flex gap-4 border-b border-border"
                    style={{ background: `var(--secondary)` }}
                  >
                    <div>
                      <p className="text-[11px] text-muted-foreground">Phone</p>
                      <p className="text-xs font-medium text-foreground">{user.phone}</p>
                    </div>
                    <div>
                      <p className="text-[11px] text-muted-foreground">Joined</p>
                      <p className="text-xs font-medium text-foreground">{user.joinedAt}</p>
                    </div>
                    <div>
                      <p className="text-[11px] text-muted-foreground">Total Spent</p>
                      <p className="text-xs font-bold text-foreground">₹{totalSpent.toLocaleString()}</p>
                    </div>
                  </div>

                  {/* Orders */}
                  {userOrders.length === 0 ? (
                    <div className="px-4 py-4 text-xs text-muted-foreground text-center">No orders yet</div>
                  ) : (
                    userOrders.map((order, i) => (
                      <div
                        key={order.id}
                        className="flex items-center gap-3 px-4 py-3"
                        style={{ borderTop: i > 0 ? `1px solid var(--border)` : undefined }}
                      >
                        <div className="flex-1">
                          <p className="text-xs font-semibold text-foreground">{order.id}</p>
                          <p className="text-[11px] text-muted-foreground">
                            {order.items.length} item{order.items.length !== 1 ? `s` : ``} · {order.placedAt}
                          </p>
                        </div>
                        <span className="text-xs font-bold text-foreground mr-2">₹{order.total.toLocaleString()}</span>
                        <StatusBadge status={order.status} />
                      </div>
                    ))
                  )}
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}
