import { useState } from 'react';
import { Plus, Trash2, Tag } from 'lucide-react';
import { useStore } from '../../hooks/useStore';
import { toast } from 'sonner';
import { Category } from '../../data/mockData';

type AdminCategoriesProps = {
  categories?: Category[];
  onAdd?: (cat: Category) => void;
  onDelete?: (id: string) => void;
};

export default function AdminCategories({
  categories: externalCats,
  onAdd = () => {},
  onDelete = () => {},
}: AdminCategoriesProps) {
  const { products } = useStore();
  const [internalCats, setInternalCats] = useState<Category[]>([
    { id: `eyeglasses`, name: `Eyeglasses`, icon: `glasses`, count: 48 },
    { id: `sunglasses`, name: `Sunglasses`, icon: `sun`, count: 32 },
    { id: `lenses`, name: `Lenses`, icon: `eye`, count: 24 },
    { id: `accessories`, name: `Accessories`, icon: `package`, count: 18 },
  ]);
  const [newName, setNewName] = useState(``);
  const [newIcon, setNewIcon] = useState(`tag`);

  const cats = externalCats ?? internalCats;

  const handleAdd = () => {
    if (!newName.trim()) {
      toast.error(`Category name is required`);
      return;
    }
    const cat: Category = {
      id: newName.toLowerCase().replace(/\s+/g, `-`),
      name: newName.trim(),
      icon: newIcon || `tag`,
      count: 0,
    };
    if (externalCats) {
      onAdd(cat);
    } else {
      setInternalCats((prev) => [...prev, cat]);
    }
    setNewName(``);
    setNewIcon(`tag`);
    toast.success(`Category "${cat.name}" added`);
  };

  const handleDelete = (id: string, name: string) => {
    const inUse = products.some((p) => p.category === id);
    if (inUse) {
      toast.error(`Cannot delete — products are assigned to this category`);
      return;
    }
    if (externalCats) {
      onDelete(id);
    } else {
      setInternalCats((prev) => prev.filter((c) => c.id !== id));
    }
    toast.success(`"${name}" removed`);
  };

  const inputClass = `flex-1 bg-transparent text-sm text-foreground placeholder-muted-foreground outline-none`;

  return (
    <div data-cmp="AdminCategories" className="p-5">
      <div className="mb-4">
        <h2 className="text-base font-bold text-foreground">Categories</h2>
        <p className="text-xs text-muted-foreground">{cats.length} categories</p>
      </div>

      {/* Add new category */}
      <div
        className="rounded-2xl border border-dashed border-primary/40 p-4 mb-5"
        style={{ background: `var(--card)` }}
      >
        <p className="text-xs font-semibold text-muted-foreground mb-3 uppercase tracking-wide">Add New Category</p>
        <div className="flex gap-2">
          <div
            className="flex items-center gap-2 flex-1 px-3 py-2.5 rounded-xl border border-border"
            style={{ background: `var(--secondary)` }}
          >
            <Tag size={14} className="text-muted-foreground flex-shrink-0" />
            <input
              value={newName}
              onChange={(e) => setNewName(e.target.value)}
              onKeyDown={(e) => e.key === `Enter` && handleAdd()}
              placeholder="Category name..."
              className={inputClass}
            />
          </div>
          <button
            onClick={handleAdd}
            className="px-4 py-2.5 rounded-xl text-sm font-semibold text-primary-foreground flex items-center gap-1.5"
            style={{ background: `var(--primary)` }}
          >
            <Plus size={14} /> Add
          </button>
        </div>
      </div>

      {/* Category list */}
      <div className="rounded-2xl border border-border overflow-hidden" style={{ background: `var(--card)` }}>
        {cats.length === 0 ? (
          <div className="py-10 text-center text-sm text-muted-foreground">No categories</div>
        ) : (
          cats.map((cat, i) => {
            const productCount = products.filter((p) => p.category === cat.id).length;
            return (
              <div
                key={cat.id}
                className="flex items-center gap-3 px-4 py-3.5"
                style={{ borderTop: i > 0 ? `1px solid var(--border)` : undefined }}
              >
                <div
                  className="w-10 h-10 rounded-xl flex items-center justify-center flex-shrink-0"
                  style={{ background: `var(--accent)` }}
                >
                  <Tag size={16} style={{ color: `var(--primary)` }} />
                </div>
                <div className="flex-1">
                  <p className="text-sm font-semibold text-foreground">{cat.name}</p>
                  <p className="text-[11px] text-muted-foreground">{productCount} product{productCount !== 1 ? `s` : ``}</p>
                </div>
                <span
                  className="text-xs font-bold px-2.5 py-1 rounded-xl mr-2"
                  style={{ background: `var(--secondary)`, color: `var(--muted-foreground)` }}
                >
                  {cat.count}
                </span>
                <button
                  onClick={() => handleDelete(cat.id, cat.name)}
                  className="w-8 h-8 rounded-xl flex items-center justify-center"
                  style={{ background: `var(--secondary)` }}
                >
                  <Trash2 size={14} style={{ color: `var(--destructive)` }} />
                </button>
              </div>
            );
          })
        )}
      </div>
    </div>
  );
}
