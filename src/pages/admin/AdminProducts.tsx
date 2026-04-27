import { useState } from 'react';
import { Plus, Search, Edit2, Trash2, X, Check } from 'lucide-react';
import { useStore } from '../../hooks/useStore';
import { addProduct, updateProduct, deleteProduct } from '../../store/appStore';
import { Product, CATEGORIES } from '../../data/mockData';
import { toast } from 'sonner';

type FormState = Omit<Product, `id` | `rating` | `reviewCount` | `images` | `specifications`>;

const emptyForm: FormState = {
  name: ``,
  price: 0,
  originalPrice: undefined,
  category: `eyeglasses`,
  stock: 0,
  imageUrl: ``,
  description: ``,
  brand: ``,
};

export default function AdminProducts() {
  const { products } = useStore();
  const [search, setSearch] = useState(``);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [form, setForm] = useState<FormState>(emptyForm);

  const filtered = products.filter(
    (p) =>
      p.name.toLowerCase().includes(search.toLowerCase()) ||
      p.brand.toLowerCase().includes(search.toLowerCase())
  );

  const openAdd = () => {
    setEditingId(null);
    setForm(emptyForm);
    setModalOpen(true);
  };

  const openEdit = (p: Product) => {
    setEditingId(p.id);
    setForm({
      name: p.name,
      price: p.price,
      originalPrice: p.originalPrice,
      category: p.category,
      stock: p.stock,
      imageUrl: p.imageUrl,
      description: p.description,
      brand: p.brand,
    });
    setModalOpen(true);
  };

  const handleSave = () => {
    if (!form.name || !form.brand || form.price <= 0) {
      toast.error(`Please fill in all required fields`);
      return;
    }
    if (editingId) {
      const existing = products.find((p) => p.id === editingId)!;
      updateProduct({ ...existing, ...form });
      toast.success(`Product updated`);
    } else {
      const newProduct: Product = {
        ...form,
        id: `p${Date.now()}`,
        rating: 0,
        reviewCount: 0,
        images: form.imageUrl ? [form.imageUrl] : [],
        specifications: [],
      };
      addProduct(newProduct);
      toast.success(`Product added`);
    }
    setModalOpen(false);
  };

  const handleDelete = (id: string, name: string) => {
    deleteProduct(id);
    console.log(`Deleted product: ${name} (${id})`);
    toast.success(`${name} deleted`);
  };

  const Field = ({
    label,
    children,
  }: {
    label: string;
    children: React.ReactNode;
  }) => (
    <div className="flex flex-col gap-1">
      <label className="text-[11px] font-semibold text-muted-foreground uppercase tracking-wide">{label}</label>
      <div data-px-slot>{children}</div>
    </div>
  );

  const inputClass = `w-full rounded-xl border border-border px-3 py-2.5 text-sm text-foreground outline-none focus:border-primary transition-colors`;
  const inputStyle = { background: `var(--secondary)` };

  return (
    <div data-cmp="AdminProducts" className="p-5">
      {/* Header */}
      <div className="flex items-center justify-between mb-4">
        <div>
          <h2 className="text-base font-bold text-foreground">Products</h2>
          <p className="text-xs text-muted-foreground">{products.length} total</p>
        </div>
        <button
          onClick={openAdd}
          className="flex items-center gap-2 px-4 py-2.5 rounded-xl text-xs font-semibold text-primary-foreground"
          style={{ background: `var(--primary)` }}
        >
          <Plus size={14} /> Add Product
        </button>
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
          placeholder="Search products..."
          className="flex-1 bg-transparent text-sm text-foreground placeholder-muted-foreground outline-none"
        />
      </div>

      {/* Table */}
      <div className="rounded-2xl border border-border overflow-hidden" style={{ background: `var(--card)` }}>
        <div
          className="flex items-center gap-3 px-4 py-2.5 border-b border-border"
          style={{ background: `var(--secondary)` }}
        >
          <span className="text-[11px] font-semibold text-muted-foreground w-12">Image</span>
          <span className="text-[11px] font-semibold text-muted-foreground flex-1">Name</span>
          <span className="text-[11px] font-semibold text-muted-foreground w-20 text-right">Price</span>
          <span className="text-[11px] font-semibold text-muted-foreground w-14 text-right">Stock</span>
          <span className="text-[11px] font-semibold text-muted-foreground w-16 text-right">Actions</span>
        </div>

        {filtered.length === 0 ? (
          <div className="py-10 text-center text-sm text-muted-foreground">No products found</div>
        ) : (
          filtered.map((product, i) => (
            <div
              key={product.id}
              className="flex items-center gap-3 px-4 py-3"
              style={{ borderTop: i > 0 ? `1px solid var(--border)` : undefined }}
            >
              <img
                src={product.imageUrl}
                alt={product.name}
                className="w-12 h-12 rounded-xl object-cover flex-shrink-0"
                onError={(e) => {
                  (e.target as HTMLImageElement).src = `https://images.unsplash.com/photo-1574258495973-f010dfbb5371?w=100&h=100&fit=crop`;
                }}
              />
              <div className="flex-1 min-w-0">
                <p className="text-xs font-semibold text-foreground truncate">{product.name}</p>
                <p className="text-[11px] text-muted-foreground">{product.brand} · {product.category}</p>
              </div>
              <span className="text-xs font-bold text-foreground w-20 text-right">₹{product.price.toLocaleString()}</span>
              <span
                className="text-[11px] font-medium w-14 text-right"
                style={{ color: product.stock < 10 ? `var(--destructive)` : `var(--status-confirmed)` }}
              >
                {product.stock}
              </span>
              <div className="flex items-center gap-1 w-16 justify-end">
                <button
                  onClick={() => openEdit(product)}
                  className="w-7 h-7 rounded-lg flex items-center justify-center"
                  style={{ background: `var(--accent)` }}
                >
                  <Edit2 size={12} style={{ color: `var(--primary)` }} />
                </button>
                <button
                  onClick={() => handleDelete(product.id, product.name)}
                  className="w-7 h-7 rounded-lg flex items-center justify-center"
                  style={{ background: `var(--secondary)` }}
                >
                  <Trash2 size={12} style={{ color: `var(--destructive)` }} />
                </button>
              </div>
            </div>
          ))
        )}
      </div>

      {/* Modal */}
      {modalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center px-4" style={{ background: `rgba(0,0,0,0.6)` }}>
          <div
            className="w-full max-w-md rounded-2xl border border-border overflow-hidden shadow-custom"
            style={{ background: `var(--card)` }}
          >
            <div className="flex items-center justify-between px-5 py-4 border-b border-border">
              <p className="text-sm font-bold text-foreground">{editingId ? `Edit Product` : `Add Product`}</p>
              <button
                onClick={() => setModalOpen(false)}
                className="w-8 h-8 rounded-xl flex items-center justify-center"
                style={{ background: `var(--secondary)` }}
              >
                <X size={14} className="text-muted-foreground" />
              </button>
            </div>

            <div className="p-5 flex flex-col gap-3 max-h-[70vh] overflow-y-auto">
              <Field label="Product Name *">
                <input
                  value={form.name}
                  onChange={(e) => setForm({ ...form, name: e.target.value })}
                  placeholder="e.g. Titan Airflex"
                  className={inputClass}
                  style={inputStyle}
                />
              </Field>

              <Field label="Brand *">
                <input
                  value={form.brand}
                  onChange={(e) => setForm({ ...form, brand: e.target.value })}
                  placeholder="e.g. Titan"
                  className={inputClass}
                  style={inputStyle}
                />
              </Field>

              <div className="flex gap-3">
                <Field label="Price (₹) *">
                  <input
                    type="number"
                    value={form.price || ``}
                    onChange={(e) => setForm({ ...form, price: Number(e.target.value) })}
                    placeholder="2499"
                    className={inputClass}
                    style={inputStyle}
                  />
                </Field>
                <Field label="Original Price">
                  <input
                    type="number"
                    value={form.originalPrice || ``}
                    onChange={(e) => setForm({ ...form, originalPrice: Number(e.target.value) || undefined })}
                    placeholder="3000"
                    className={inputClass}
                    style={inputStyle}
                  />
                </Field>
              </div>

              <div className="flex gap-3">
                <Field label="Category">
                  <select
                    value={form.category}
                    onChange={(e) => setForm({ ...form, category: e.target.value })}
                    className={inputClass}
                    style={inputStyle}
                  >
                    {CATEGORIES.map((c) => (
                      <option key={c.id} value={c.id}>{c.name}</option>
                    ))}
                  </select>
                </Field>
                <Field label="Stock">
                  <input
                    type="number"
                    value={form.stock || ``}
                    onChange={(e) => setForm({ ...form, stock: Number(e.target.value) })}
                    placeholder="10"
                    className={inputClass}
                    style={inputStyle}
                  />
                </Field>
              </div>

              <Field label="Image URL">
                <input
                  value={form.imageUrl}
                  onChange={(e) => setForm({ ...form, imageUrl: e.target.value })}
                  placeholder="https://..."
                  className={inputClass}
                  style={inputStyle}
                />
              </Field>

              <Field label="Description">
                <textarea
                  value={form.description}
                  onChange={(e) => setForm({ ...form, description: e.target.value })}
                  placeholder="Product description..."
                  rows={3}
                  className={`${inputClass} resize-none`}
                  style={inputStyle}
                />
              </Field>
            </div>

            <div className="flex gap-3 px-5 py-4 border-t border-border">
              <button
                onClick={() => setModalOpen(false)}
                className="flex-1 py-3 rounded-xl text-sm font-semibold text-muted-foreground border border-border"
                style={{ background: `var(--secondary)` }}
              >
                Cancel
              </button>
              <button
                onClick={handleSave}
                className="flex-1 py-3 rounded-xl text-sm font-semibold text-primary-foreground flex items-center justify-center gap-2"
                style={{ background: `var(--primary)` }}
              >
                <Check size={14} /> {editingId ? `Save Changes` : `Add Product`}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
