import { Search, X, SlidersHorizontal, Star } from 'lucide-react';
import { useState, useRef, useEffect } from 'react';
import { useStore } from '../hooks/useStore';
import { navigateTo, setSearchQuery } from '../store/appStore';
import ProductCard from '../components/ProductCard';
import { CATEGORIES } from '../data/mockData';

const RECENT_SEARCHES = [`Ray-Ban Aviator`, `Contact Lenses`, `Blue Light Glasses`, `Titanium Frame`];
const SORT_OPTIONS = [`Relevance`, `Price: Low to High`, `Price: High to Low`, `Rating`, `Newest`];

export default function SearchPage() {
  const { products, searchQuery } = useStore();
  const [localQuery, setLocalQuery] = useState(searchQuery);
  const [activeSort, setActiveSort] = useState(`Relevance`);
  const [showSort, setShowSort] = useState(false);
  const [selectedCat, setSelectedCat] = useState<string | null>(null);
  const [minRating, setMinRating] = useState(0);
  const inputRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    inputRef.current?.focus();
  }, []);

  const filtered = products.filter((p) => {
    const q = localQuery.toLowerCase();
    const matchesQuery =
      !q ||
      p.name.toLowerCase().includes(q) ||
      p.brand.toLowerCase().includes(q) ||
      p.category.toLowerCase().includes(q);
    const matchesCat = !selectedCat || p.category === selectedCat;
    const matchesRating = p.rating >= minRating;
    return matchesQuery && matchesCat && matchesRating;
  });

  const sorted = [...filtered].sort((a, b) => {
    if (activeSort === `Price: Low to High`) return a.price - b.price;
    if (activeSort === `Price: High to Low`) return b.price - a.price;
    if (activeSort === `Rating`) return b.rating - a.rating;
    return 0;
  });

  const handleRecentClick = (term: string) => {
    setLocalQuery(term);
    setSearchQuery(term);
  };

  const clearSearch = () => {
    setLocalQuery(``);
    setSearchQuery(``);
    inputRef.current?.focus();
  };

  return (
    <div data-cmp="SearchPage" className="flex flex-col flex-1 overflow-hidden">
      {/* Search input */}
      <div className="px-4 pt-5 pb-3" style={{ background: `var(--card)` }}>
        <div
          className="flex items-center gap-3 px-4 py-3 rounded-xl border border-border"
          style={{ background: `var(--input)` }}
        >
          <Search size={16} className="text-muted-foreground flex-shrink-0" />
          <input
            ref={inputRef}
            value={localQuery}
            onChange={(e) => {
              setLocalQuery(e.target.value);
              setSearchQuery(e.target.value);
            }}
            placeholder="Search eyewear, lenses..."
            className="flex-1 bg-transparent text-sm text-foreground placeholder-muted-foreground outline-none"
          />
          {localQuery && (
            <button onClick={clearSearch}>
              <X size={14} className="text-muted-foreground" />
            </button>
          )}
        </div>
      </div>

      {/* Filters row */}
      <div
        className="px-4 py-2 flex items-center gap-2 overflow-x-auto scrollbar-hide border-b border-border"
        style={{ background: `var(--card)` }}
      >
        {/* Sort */}
        <div className="relative">
          <button
            onClick={() => setShowSort(!showSort)}
            className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl border border-border text-xs font-medium text-foreground flex-shrink-0"
            style={{ background: `var(--secondary)` }}
          >
            <SlidersHorizontal size={12} />
            {activeSort}
          </button>
          {showSort && (
            <div
              className="absolute top-9 left-0 z-20 w-48 rounded-xl border border-border overflow-hidden shadow-custom"
              style={{ background: `var(--card)` }}
            >
              {SORT_OPTIONS.map((opt) => (
                <button
                  key={opt}
                  onClick={() => {
                    setActiveSort(opt);
                    setShowSort(false);
                  }}
                  className="w-full text-left px-4 py-2.5 text-xs text-foreground transition-colors hover:bg-secondary"
                  style={{
                    background: activeSort === opt ? `var(--accent)` : undefined,
                    color: activeSort === opt ? `var(--accent-foreground)` : undefined,
                  }}
                >
                  {opt}
                </button>
              ))}
            </div>
          )}
        </div>

        {/* Category filters */}
        {CATEGORIES.map((cat) => (
          <button
            key={cat.id}
            onClick={() => setSelectedCat(selectedCat === cat.id ? null : cat.id)}
            className="flex-shrink-0 px-3 py-1.5 rounded-xl border text-xs font-medium transition-colors"
            style={{
              borderColor: selectedCat === cat.id ? `var(--primary)` : `var(--border)`,
              background: selectedCat === cat.id ? `var(--accent)` : `var(--secondary)`,
              color: selectedCat === cat.id ? `var(--accent-foreground)` : `var(--foreground)`,
            }}
          >
            {cat.name}
          </button>
        ))}

        {/* Rating */}
        {[4, 3].map((r) => (
          <button
            key={r}
            onClick={() => setMinRating(minRating === r ? 0 : r)}
            className="flex-shrink-0 flex items-center gap-1 px-3 py-1.5 rounded-xl border text-xs font-medium transition-colors"
            style={{
              borderColor: minRating === r ? `var(--primary)` : `var(--border)`,
              background: minRating === r ? `var(--accent)` : `var(--secondary)`,
              color: minRating === r ? `var(--accent-foreground)` : `var(--foreground)`,
            }}
          >
            <Star size={10} style={{ fill: `var(--star-color)`, color: `var(--star-color)` }} />
            {r}+
          </button>
        ))}
      </div>

      {/* Results / Recent searches */}
      <div className="flex-1 overflow-y-auto pb-20">
        {!localQuery ? (
          <div className="px-4 pt-5">
            <p className="text-xs font-semibold text-muted-foreground uppercase tracking-wider mb-3">Recent Searches</p>
            <div className="flex flex-col gap-1">
              {RECENT_SEARCHES.map((term) => (
                <button
                  key={term}
                  onClick={() => handleRecentClick(term)}
                  className="flex items-center gap-3 px-3 py-3 rounded-xl text-sm text-foreground transition-colors hover:bg-card border border-transparent hover:border-border"
                >
                  <Search size={14} className="text-muted-foreground" />
                  {term}
                </button>
              ))}
            </div>
          </div>
        ) : (
          <div className="px-4 pt-4">
            <p className="text-xs text-muted-foreground mb-3">
              {sorted.length} result{sorted.length !== 1 ? `s` : ``} for &quot;{localQuery}&quot;
            </p>
            <div className="flex flex-wrap gap-3">
              {sorted.map((product) => (
                <div key={product.id} style={{ width: `calc(50% - 6px)` }}>
                  <ProductCard product={product} />
                </div>
              ))}
            </div>
            {sorted.length === 0 && (
              <div className="text-center py-16 text-muted-foreground">
                <Search size={40} className="mx-auto mb-3 opacity-30" />
                <p className="text-sm">No results found</p>
                <p className="text-xs mt-1">Try different keywords or filters</p>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
