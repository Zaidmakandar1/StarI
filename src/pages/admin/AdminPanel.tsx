import { useState } from 'react';
import AdminLayout from './AdminLayout';
import AdminDashboard from './AdminDashboard';
import AdminProducts from './AdminProducts';
import AdminOrders from './AdminOrders';
import AdminCategories from './AdminCategories';
import AdminUsers from './AdminUsers';

type AdminTab = `dashboard` | `products` | `orders` | `categories` | `users`;

export default function AdminPanel() {
  const [activeTab, setActiveTab] = useState<AdminTab>(`dashboard`);

  const handleTabChange = (tab: AdminTab) => {
    console.log(`Admin tab: ${tab}`);
    setActiveTab(tab);
  };

  return (
    <div data-cmp="AdminPanel" className="h-full flex">
      <AdminLayout activeTab={activeTab} onTabChange={handleTabChange}>
        {activeTab === `dashboard` && (
          <AdminDashboard onNavigate={handleTabChange} />
        )}
        {activeTab === `products` && <AdminProducts />}
        {activeTab === `orders` && <AdminOrders />}
        {activeTab === `categories` && <AdminCategories />}
        {activeTab === `users` && <AdminUsers />}
      </AdminLayout>
    </div>
  );
}
