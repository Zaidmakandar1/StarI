import { Home, Search, ShoppingCart, Package, User } from 'lucide-react';
import { useStore } from '../hooks/useStore';
import { setActiveTab } from '../store/appStore';

type NavItem = {
  id: string;
  label: string;
  icon: React.ReactNode;
};

export default function BottomNav() {
  const { activeTab, cartItems } = useStore();

  const cartCount = cartItems.reduce((sum, item) => sum + item.quantity, 0);

  const items: NavItem[] = [
    { id: `home`, label: `Home`, icon: <Home size={20} /> },
    { id: `search`, label: `Search`, icon: <Search size={20} /> },
    {
      id: `cart`,
      label: `Cart`,
      icon: (
        <div className="relative">
          <ShoppingCart size={20} />
          {cartCount > 0 && (
            <span className="absolute -top-2 -right-2 text-primary-foreground text-[9px] font-bold rounded-full w-4 h-4 flex items-center justify-center"
              style={{ background: `var(--primary)` }}>
              {cartCount > 9 ? `9+` : cartCount}
            </span>
          )}
        </div>
      ),
    },
    { id: `orders`, label: `Orders`, icon: <Package size={20} /> },
    { id: `profile`, label: `Profile`, icon: <User size={20} /> },
  ];

  return (
    <nav
      data-cmp="BottomNav"
      className="flex items-center border-t border-border"
      style={{ background: `var(--card)` }}
    >
      {items.map((item) => {
        const isActive = activeTab === item.id;
        return (
          <button
            key={item.id}
            onClick={() => setActiveTab(item.id)}
            className="flex flex-col items-center justify-center gap-1 flex-1 py-3 transition-colors duration-150"
            style={{
              color: isActive ? `var(--primary)` : `var(--muted-foreground)`,
            }}
          >
            {item.icon}
            <span className="text-[10px] font-medium">{item.label}</span>
          </button>
        );
      })}
    </nav>
  );
}
