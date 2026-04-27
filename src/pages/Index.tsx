import { useStore } from '../hooks/useStore';
import AuthPage from './AuthPage';
import HomePage from './HomePage';
import SearchPage from './SearchPage';
import ProductDetailPage from './ProductDetailPage';
import CartPage from './CartPage';
import CheckoutPage from './CheckoutPage';
import OrdersPage from './OrdersPage';
import ProfilePage from './ProfilePage';
import AdminPanel from './admin/AdminPanel';
import BottomNav from '../components/BottomNav';

export default function Index() {
  const { currentPage, currentUser } = useStore();

  console.log(`[Index] currentPage=${currentPage}, user=${currentUser?.email ?? `none`}`);

  // Not logged in
  if (!currentUser || currentPage === `auth`) {
    return (
      <div className="mobile-panel">
        <AuthPage />
      </div>
    );
  }

  // Admin panel — full width, no bottom nav
  if (currentPage === `admin` && currentUser.role === `admin`) {
    return (
      <div
        className="w-full"
        style={{ height: `100vh`, background: `var(--background)` }}
      >
        <AdminPanel />
      </div>
    );
  }

  // User app shell with bottom nav
  const renderPage = () => {
    switch (currentPage) {
      case `home`:
        return <HomePage />;
      case `search`:
        return <SearchPage />;
      case `product`:
        return <ProductDetailPage />;
      case `cart`:
        return <CartPage />;
      case `checkout`:
        return <CheckoutPage />;
      case `orders`:
        return <OrdersPage />;
      case `profile`:
        return <ProfilePage />;
      default:
        return <HomePage />;
    }
  };

  const showBottomNav = ![`product`, `checkout`].includes(currentPage);

  return (
    <div className="mobile-panel">
      <div className="flex flex-col h-full relative overflow-hidden">
        <div className="flex-1 flex flex-col overflow-hidden">
          {renderPage()}
        </div>
        {showBottomNav && <BottomNav />}
      </div>
    </div>
  );
}
