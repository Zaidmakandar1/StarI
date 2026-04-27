import {
  User,
  Package,
  MapPin,
  Heart,
  ChevronRight,
  LogOut,
  Edit2,
  Shield,
  Bell,
  HelpCircle,
  Settings,
} from 'lucide-react';
import { useStore } from '../hooks/useStore';
import { logoutUser, navigateTo } from '../store/appStore';
import { toast } from 'sonner';

type MenuItem = {
  icon: React.ReactNode;
  label: string;
  badge?: string;
  action?: () => void;
};

export default function ProfilePage() {
  const { currentUser, orders, wishlist } = useStore();

  if (!currentUser) return null;

  const handleLogout = () => {
    logoutUser();
    toast.success(`Logged out successfully`);
  };

  const menuGroups: { title: string; items: MenuItem[] }[] = [
    {
      title: `Shopping`,
      items: [
        {
          icon: <Package size={17} />,
          label: `My Orders`,
          badge: String(orders.length),
          action: () => navigateTo(`orders`),
        },
        {
          icon: <MapPin size={17} />,
          label: `Saved Addresses`,
          badge: `2`,
          action: () => {},
        },
        {
          icon: <Heart size={17} />,
          label: `Wishlist`,
          badge: wishlist.length > 0 ? String(wishlist.length) : undefined,
          action: () => {},
        },
      ],
    },
    {
      title: `Account`,
      items: [
        { icon: <Bell size={17} />, label: `Notifications`, action: () => {} },
        { icon: <Shield size={17} />, label: `Privacy & Security`, action: () => {} },
        { icon: <Settings size={17} />, label: `Settings`, action: () => {} },
        { icon: <HelpCircle size={17} />, label: `Help & Support`, action: () => {} },
      ],
    },
  ];

  return (
    <div data-cmp="ProfilePage" className="flex flex-col flex-1 overflow-hidden">
      <div className="flex-1 overflow-y-auto pb-20">
        {/* Header */}
        <div className="px-4 pt-6 pb-5" style={{ background: `var(--card)` }}>
          <div className="flex items-center gap-4">
            <div className="relative">
              <img
                src={currentUser.avatar}
                alt={currentUser.name}
                className="w-16 h-16 rounded-2xl object-cover"
                onError={(e) => {
                  (e.target as HTMLImageElement).src = `https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&h=100&fit=crop`;
                }}
              />
              <button
                className="absolute -bottom-1 -right-1 w-6 h-6 rounded-full flex items-center justify-center border-2 border-card"
                style={{ background: `var(--primary)` }}
              >
                <Edit2 size={10} className="text-primary-foreground" />
              </button>
            </div>
            <div className="flex-1">
              <h1 className="text-base font-bold text-foreground">{currentUser.name}</h1>
              <p className="text-xs text-muted-foreground mt-0.5">{currentUser.email}</p>
              <p className="text-xs text-muted-foreground">{currentUser.phone}</p>
            </div>
          </div>

          {/* Stats */}
          <div className="flex gap-3 mt-4">
            {[
              { label: `Orders`, value: orders.length },
              { label: `Wishlist`, value: wishlist.length },
              { label: `Addresses`, value: 2 },
            ].map((stat) => (
              <div
                key={stat.label}
                className="flex-1 rounded-xl px-3 py-2.5 text-center"
                style={{ background: `var(--secondary)` }}
              >
                <p className="text-base font-bold text-foreground">{stat.value}</p>
                <p className="text-[11px] text-muted-foreground">{stat.label}</p>
              </div>
            ))}
          </div>
        </div>

        {/* Admin panel access */}
        {currentUser.role === `admin` && (
          <div className="mx-4 mt-4">
            <button
              onClick={() => navigateTo(`admin`)}
              className="w-full flex items-center gap-3 px-4 py-3.5 rounded-2xl border border-primary/40 transition-opacity hover:opacity-80"
              style={{ background: `var(--accent)` }}
            >
              <Shield size={18} style={{ color: `var(--primary)` }} />
              <div className="flex-1 text-left">
                <p className="text-sm font-semibold" style={{ color: `var(--accent-foreground)` }}>Admin Panel</p>
                <p className="text-[11px] text-muted-foreground">Manage products, orders & users</p>
              </div>
              <ChevronRight size={14} className="text-muted-foreground" />
            </button>
          </div>
        )}

        {/* Menu groups */}
        {menuGroups.map((group) => (
          <div key={group.title} className="mt-4 px-4">
            <p className="text-[11px] font-semibold text-muted-foreground uppercase tracking-wider mb-2">
              {group.title}
            </p>
            <div className="rounded-2xl border border-border overflow-hidden" style={{ background: `var(--card)` }}>
              {group.items.map((item, i) => (
                <button
                  key={item.label}
                  onClick={item.action}
                  className="w-full flex items-center gap-3 px-4 py-3.5 transition-colors hover:bg-secondary"
                  style={{ borderTop: i > 0 ? `1px solid var(--border)` : undefined }}
                >
                  <span className="text-muted-foreground">{item.icon}</span>
                  <span className="flex-1 text-left text-sm text-foreground">{item.label}</span>
                  {item.badge && (
                    <span
                      className="text-[10px] font-bold px-1.5 py-0.5 rounded-full min-w-[20px] text-center"
                      style={{ background: `var(--accent)`, color: `var(--accent-foreground)` }}
                    >
                      {item.badge}
                    </span>
                  )}
                  <ChevronRight size={14} className="text-muted-foreground" />
                </button>
              ))}
            </div>
          </div>
        ))}

        {/* Logout */}
        <div className="mx-4 mt-4 mb-4">
          <button
            onClick={handleLogout}
            className="w-full flex items-center gap-3 px-4 py-3.5 rounded-2xl border border-destructive/30 transition-opacity hover:opacity-80"
            style={{ background: `var(--card)` }}
          >
            <LogOut size={17} style={{ color: `var(--destructive)` }} />
            <span className="text-sm font-medium" style={{ color: `var(--destructive)` }}>Log Out</span>
          </button>
        </div>
      </div>
    </div>
  );
}
