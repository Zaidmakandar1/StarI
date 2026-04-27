import { Search, MapPin, Bell, ChevronDown, Glasses, Sun, Eye, Package } from 'lucide-react';
import { useStore } from '../hooks/useStore';
import { navigateTo, setActiveTab, setSelectedCategory } from '../store/appStore';
import ProductCard from '../components/ProductCard';
import { CATEGORIES } from '../data/mockData';

const CATEGORY_ICONS: Record<string, React.ReactNode> = {
  eyeglasses: <Glasses size={20} />,
  sunglasses: <Sun size={20} />,
  lenses: <Eye size={20} />,
  accessories: <Package size={20} />,
};

const BANNERS = [
  { title: `Monsoon Sale`, subtitle: `Up to 40% off on all eyewear`, tag: `SALE` },
  { title: `New Arrivals`, subtitle: `Premium titanium frames just landed`, tag: `NEW` },
];

export default function HomePage() {
  const { products, currentUser, selectedCategory } = useStore();

  const filteredProducts = selectedCategory
    ? products.filter((p) => p.category === selectedCategory)
    : products;

  const handleCategoryClick = (catId: string) => {
    setSelectedCategory(selectedCategory === catId ? null : catId);
  };

  const handleSearchFocus = () => {
    setActiveTab(`search`);
  };

  return (
    <div data-cmp="HomePage" className="flex flex-col flex-1 overflow-y-auto pb-20">
      {/* Top Bar */}
      <div className="px-4 pt-5 pb-3 flex items-center justify-between" style={{ background: `var(--card)` }}>
        <div>
          <div className="flex items-center gap-1 mb-0.5">
            <MapPin size={12} style={{ color: `var(--primary)` }} />
            <span className="text-[11px] text-muted-foreground">Deliver to</span>
            <ChevronDown size={11} className="text-muted-foreground" />
          </div>
          <p className="text-sm font-semibold text-foreground">Bangalore, KA</p>
        </div>
        <div className="flex items-center gap-3">
          <button
            onClick={handleSearchFocus}
            className="w-9 h-9 rounded-xl flex items-center justify-center"
            style={{ background: `var(--secondary)` }}
          >
            <Search size={17} className="text-foreground" />
          </button>
          <button
            className="w-9 h-9 rounded-xl flex items-center justify-center relative"
            style={{ background: `var(--secondary)` }}
          >
            <Bell size={17} className="text-foreground" />
            <span className="absolute top-1.5 right-1.5 w-1.5 h-1.5 rounded-full"
              style={{ background: `var(--primary)` }} />
          </button>
        </div>
      </div>

      {/* Search Bar */}
      <div className="px-4 pt-3 pb-4" style={{ background: `var(--card)` }}>
        <button
          onClick={handleSearchFocus}
          className="w-full flex items-center gap-3 px-4 py-3 rounded-xl border border-border"
          style={{ background: `var(--input)` }}
        >
          <Search size={16} className="text-muted-foreground" />
          <span className="text-sm text-muted-foreground">Search eyewear, lenses...</span>
        </button>
      </div>

      {/* Banner */}
      <div className="px-4 pb-5">
        <div className="flex gap-3 overflow-x-auto scrollbar-hide">
          {BANNERS.map((b, i) => (
            <div
              key={i}
              className="flex-shrink-0 rounded-2xl px-5 py-4 flex flex-col justify-between"
              style={{
                width: `280px`,
                minHeight: `110px`,
                background: i === 0 ? `var(--accent)` : `var(--secondary)`,
                border: `1px solid var(--border)`,
              }}
            >
              <span
                className="text-[10px] font-bold px-2 py-0.5 rounded self-start"
                style={{ background: `var(--primary)`, color: `var(--primary-foreground)` }}
              >
                {b.tag}
              </span>
              <div>
                <p className="text-base font-bold text-foreground">{b.title}</p>
                <p className="text-xs text-muted-foreground mt-0.5">{b.subtitle}</p>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Categories */}
      <div className="px-4 mb-5">
        <p className="text-sm font-semibold text-foreground mb-3">Categories</p>
        <div className="flex gap-3 overflow-x-auto scrollbar-hide">
          {CATEGORIES.map((cat) => {
            const isActive = selectedCategory === cat.id;
            return (
              <button
                key={cat.id}
                onClick={() => handleCategoryClick(cat.id)}
                className="flex-shrink-0 flex flex-col items-center gap-2 px-4 py-3 rounded-2xl border transition-all duration-150"
                style={{
                  background: isActive ? `var(--accent)` : `var(--card)`,
                  borderColor: isActive ? `var(--primary)` : `var(--border)`,
                  minWidth: `76px`,
                }}
              >
                <div
                  className="w-10 h-10 rounded-xl flex items-center justify-center"
                  style={{
                    background: isActive ? `var(--primary)` : `var(--secondary)`,
                    color: isActive ? `var(--primary-foreground)` : `var(--muted-foreground)`,
                  }}
                >
                  {CATEGORY_ICONS[cat.id]}
                </div>
                <span
                  className="text-[11px] font-medium"
                  style={{ color: isActive ? `var(--accent-foreground)` : `var(--foreground)` }}
                >
                  {cat.name}
                </span>
              </button>
            );
          })}
        </div>
      </div>

      {/* Products */}
      <div className="px-4">
        <div className="flex items-center justify-between mb-3">
          <p className="text-sm font-semibold text-foreground">
            {selectedCategory
              ? CATEGORIES.find((c) => c.id === selectedCategory)?.name
              : `Featured Products`}
          </p>
          <button
            className="text-xs font-medium"
            style={{ color: `var(--primary)` }}
            onClick={() => setSelectedCategory(null)}
          >
            {selectedCategory ? `Clear` : `See all`}
          </button>
        </div>
        <div className="flex flex-wrap gap-3">
          {filteredProducts.map((product) => (
            <div key={product.id} style={{ width: `calc(50% - 6px)` }}>
              <ProductCard product={product} />
            </div>
          ))}
        </div>
        {filteredProducts.length === 0 && (
          <div className="text-center py-12 text-muted-foreground text-sm">
            No products in this category
          </div>
        )}
      </div>
    </div>
  );
}
