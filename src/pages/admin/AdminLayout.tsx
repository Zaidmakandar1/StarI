import { useState } from 'react';
import {
  LayoutDashboard,
  Package,
  ClipboardList,
  Tag,
  Users,
  LogOut,
  ChevronRight,
  Menu,
  X,
} from 'lucide-react';
import { navigateTo, logoutUser } from '../../store/appStore';
import { useStore } from '../../hooks/useStore';
import { toast } from 'sonner';

type AdminTab = `dashboard` | `products` | `orders` | `categories` | `users`;

const NAV_ITEMS: { id: AdminTab; label: string; icon: React.ReactNode }[] = [
  { id: `dashboard`, label: `Dashboard`, icon: <LayoutDashboard size={18} /> },
  { id: `products`, label: `Products`, icon: <Package size={18} /> },
  { id: `orders`, label: `Orders`, icon: <ClipboardList size={18} /> },
  { id: `categories`, label: `Categories`, icon: <Tag size={18} /> },
  { id: `users`, label: `Users`, icon: <Users size={18} /> },
];

type AdminLayoutProps = {
  activeTab?: AdminTab;
  children?: React.ReactNode;
  onTabChange?: (tab: AdminTab) => void;
};

export default function AdminLayout({
  activeTab = `dashboard`,
  children = null,
  onTabChange = () => {},
}: AdminLayoutProps) {
  const { currentUser } = useStore();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const handleLogout = () => {
    logoutUser();
    toast.success(`Logged out`);
  };

  return (
    <div data-cmp="AdminLayout" className="flex h-full" style={{ background: `var(--background)` }}>
      {/* Sidebar */}
      <div
        className="flex flex-col flex-shrink-0 border-r border-border transition-all duration-200"
        style={{
          width: sidebarOpen ? `200px` : `64px`,
          background: `var(--card)`,
        }}
      >
        {/* Logo + toggle */}
        <div className="flex items-center justify-between px-3 py-4 border-b border-border">
          {sidebarOpen && (
            <span className="text-sm font-bold text-foreground tracking-wide">OptiAdmin</span>
          )}
          <button
            onClick={() => setSidebarOpen(!sidebarOpen)}
            className="w-9 h-9 rounded-xl flex items-center justify-center transition-colors hover:bg-secondary ml-auto"
          >
            {sidebarOpen ? (
              <X size={16} className="text-muted-foreground" />
            ) : (
              <Menu size={16} className="text-muted-foreground" />
            )}
          </button>
        </div>

        {/* Nav Items */}
        <nav className="flex-1 flex flex-col gap-1 p-2 pt-3">
          {NAV_ITEMS.map((item) => {
            const isActive = activeTab === item.id;
            return (
              <button
                key={item.id}
                onClick={() => onTabChange(item.id)}
                className="flex items-center gap-3 px-2.5 py-2.5 rounded-xl transition-colors w-full text-left"
                style={{
                  background: isActive ? `var(--accent)` : `transparent`,
                  color: isActive ? `var(--primary)` : `var(--muted-foreground)`,
                }}
              >
                <span className="flex-shrink-0">{item.icon}</span>
                {sidebarOpen && (
                  <span className="text-xs font-medium truncate">{item.label}</span>
                )}
              </button>
            );
          })}
        </nav>

        {/* User info */}
        <div className="p-2 pt-0 border-t border-border">
          {sidebarOpen && currentUser && (
            <div className="px-2 py-2 mb-1">
              <p className="text-xs font-semibold text-foreground truncate">{currentUser.name}</p>
              <p className="text-[10px] text-muted-foreground truncate">{currentUser.email}</p>
            </div>
          )}
          <button
            onClick={() => navigateTo(`home`)}
            className="flex items-center gap-3 px-2.5 py-2.5 rounded-xl transition-colors w-full text-left hover:bg-secondary"
            style={{ color: `var(--muted-foreground)` }}
          >
            <ChevronRight size={16} className="flex-shrink-0" style={{ transform: `rotate(180deg)` }} />
            {sidebarOpen && <span className="text-xs">Back to Shop</span>}
          </button>
          <button
            onClick={handleLogout}
            className="flex items-center gap-3 px-2.5 py-2.5 rounded-xl transition-colors w-full text-left hover:bg-secondary"
            style={{ color: `var(--destructive)` }}
          >
            <LogOut size={16} className="flex-shrink-0" />
            {sidebarOpen && <span className="text-xs">Logout</span>}
          </button>
        </div>
      </div>

      {/* Main content */}
      <div className="flex-1 flex flex-col overflow-hidden">
        {/* Top bar */}
        <div
          className="flex items-center justify-between px-5 py-3 border-b border-border"
          style={{ background: `var(--card)` }}
        >
          <div>
            <h1 className="text-sm font-bold text-foreground capitalize">{activeTab}</h1>
            <p className="text-[11px] text-muted-foreground">OptiStore Admin Panel</p>
          </div>
          <div className="flex items-center gap-2">
            <img
              src={currentUser?.avatar}
              alt={currentUser?.name}
              className="w-8 h-8 rounded-xl object-cover"
              onError={(e) => {
                (e.target as HTMLImageElement).src = `https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100&h=100&fit=crop`;
              }}
            />
          </div>
        </div>

        {/* Page content */}
        <div className="flex-1 overflow-y-auto">
          <div data-px-slot>{children}</div>
        </div>
      </div>
    </div>
  );
}
