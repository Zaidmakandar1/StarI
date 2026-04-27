export type Category = {
  id: string;
  name: string;
  icon: string;
  count: number;
};

export type Product = {
  id: string;
  name: string;
  price: number;
  originalPrice?: number;
  category: string;
  stock: number;
  imageUrl: string;
  rating: number;
  reviewCount: number;
  description: string;
  brand: string;
  specifications: { label: string; value: string }[];
  images: string[];
};

export type CartItem = {
  product: Product;
  quantity: number;
};

export type Address = {
  id: string;
  label: string;
  line1: string;
  line2: string;
  city: string;
  pincode: string;
  isDefault: boolean;
};

export type Order = {
  id: string;
  userId: string;
  items: { product: Product; quantity: number }[];
  total: number;
  status: `Confirmed` | `Shipped` | `Delivered`;
  address: Address;
  placedAt: string;
  paymentMethod: string;
};

export type User = {
  id: string;
  name: string;
  email: string;
  phone: string;
  role: `user` | `admin`;
  avatar: string;
  joinedAt: string;
};

export const CATEGORIES: Category[] = [
  { id: `eyeglasses`, name: `Eyeglasses`, icon: `glasses`, count: 48 },
  { id: `sunglasses`, name: `Sunglasses`, icon: `sun`, count: 32 },
  { id: `lenses`, name: `Lenses`, icon: `eye`, count: 24 },
  { id: `accessories`, name: `Accessories`, icon: `package`, count: 18 },
];

export const PRODUCTS: Product[] = [
  {
    id: `p1`,
    name: `Titan Airflex Classic`,
    price: 2499,
    originalPrice: 3200,
    category: `eyeglasses`,
    stock: 15,
    imageUrl: `https://images.unsplash.com/photo-1574258495973-f010dfbb5371?w=400&h=300&fit=crop`,
    rating: 4.5,
    reviewCount: 128,
    description: `Lightweight titanium frame with flexible hinges. Perfect for everyday wear with a classic rectangular shape that suits all face types.`,
    brand: `Titan`,
    specifications: [
      { label: `Frame Material`, value: `Titanium` },
      { label: `Lens Width`, value: `52mm` },
      { label: `Bridge Width`, value: `18mm` },
      { label: `Temple Length`, value: `140mm` },
      { label: `Weight`, value: `12g` },
      { label: `Gender`, value: `Unisex` },
    ],
    images: [
      `https://images.unsplash.com/photo-1574258495973-f010dfbb5371?w=600&h=400&fit=crop`,
      `https://images.unsplash.com/photo-1508296695146-257a814070b4?w=600&h=400&fit=crop`,
      `https://images.unsplash.com/photo-1511499767150-a48a237f0083?w=600&h=400&fit=crop`,
    ],
  },
  {
    id: `p2`,
    name: `Ray-Ban Aviator Pro`,
    price: 5999,
    originalPrice: 7500,
    category: `sunglasses`,
    stock: 8,
    imageUrl: `https://images.unsplash.com/photo-1511499767150-a48a237f0083?w=400&h=300&fit=crop`,
    rating: 4.8,
    reviewCount: 342,
    description: `Iconic aviator sunglasses with UV400 protection. Premium metal frame with polarized lenses for superior clarity and eye protection.`,
    brand: `Ray-Ban`,
    specifications: [
      { label: `Frame Material`, value: `Metal` },
      { label: `Lens Type`, value: `Polarized` },
      { label: `UV Protection`, value: `UV400` },
      { label: `Lens Width`, value: `58mm` },
      { label: `Weight`, value: `28g` },
      { label: `Gender`, value: `Unisex` },
    ],
    images: [
      `https://images.unsplash.com/photo-1511499767150-a48a237f0083?w=600&h=400&fit=crop`,
      `https://images.unsplash.com/photo-1473496169904-658ba7574b0d?w=600&h=400&fit=crop`,
      `https://images.unsplash.com/photo-1574258495973-f010dfbb5371?w=600&h=400&fit=crop`,
    ],
  },
  {
    id: `p3`,
    name: `Acuvue Oasys Monthly`,
    price: 1299,
    originalPrice: 1600,
    category: `lenses`,
    stock: 50,
    imageUrl: `https://images.unsplash.com/photo-1582015752624-e8b1e4e9e6b5?w=400&h=300&fit=crop`,
    rating: 4.6,
    reviewCount: 215,
    description: `Monthly disposable contact lenses with HydraLuxe technology for all-day moisture and clarity. Suitable for extended wear.`,
    brand: `Acuvue`,
    specifications: [
      { label: `Type`, value: `Monthly Disposable` },
      { label: `Water Content`, value: `38%` },
      { label: `Base Curve`, value: `8.4mm` },
      { label: `Diameter`, value: `14.0mm` },
      { label: `Pack Size`, value: `6 lenses` },
      { label: `UV Block`, value: `Yes` },
    ],
    images: [
      `https://images.unsplash.com/photo-1582015752624-e8b1e4e9e6b5?w=600&h=400&fit=crop`,
      `https://images.unsplash.com/photo-1631549916768-4119b2e5f926?w=600&h=400&fit=crop`,
    ],
  },
  {
    id: `p4`,
    name: `Oakley Fuel Cell`,
    price: 8499,
    originalPrice: 10000,
    category: `sunglasses`,
    stock: 5,
    imageUrl: `https://images.unsplash.com/photo-1473496169904-658ba7574b0d?w=400&h=300&fit=crop`,
    rating: 4.7,
    reviewCount: 89,
    description: `Performance sunglasses with Prizm lens technology. Designed for active lifestyles with a wrap-around fit.`,
    brand: `Oakley`,
    specifications: [
      { label: `Frame Material`, value: `O Matter` },
      { label: `Lens Tech`, value: `Prizm` },
      { label: `UV Protection`, value: `UV400` },
      { label: `Lens Width`, value: `62mm` },
      { label: `Weight`, value: `32g` },
      { label: `Gender`, value: `Men` },
    ],
    images: [
      `https://images.unsplash.com/photo-1473496169904-658ba7574b0d?w=600&h=400&fit=crop`,
      `https://images.unsplash.com/photo-1511499767150-a48a237f0083?w=600&h=400&fit=crop`,
    ],
  },
  {
    id: `p5`,
    name: `Fastrack Urban Slim`,
    price: 1799,
    category: `eyeglasses`,
    stock: 22,
    imageUrl: `https://images.unsplash.com/photo-1508296695146-257a814070b4?w=400&h=300&fit=crop`,
    rating: 4.2,
    reviewCount: 67,
    description: `Slim acetate frame with a contemporary design. Lightweight and durable, ideal for students and young professionals.`,
    brand: `Fastrack`,
    specifications: [
      { label: `Frame Material`, value: `Acetate` },
      { label: `Lens Width`, value: `50mm` },
      { label: `Bridge Width`, value: `16mm` },
      { label: `Temple Length`, value: `138mm` },
      { label: `Weight`, value: `18g` },
      { label: `Gender`, value: `Unisex` },
    ],
    images: [
      `https://images.unsplash.com/photo-1508296695146-257a814070b4?w=600&h=400&fit=crop`,
      `https://images.unsplash.com/photo-1574258495973-f010dfbb5371?w=600&h=400&fit=crop`,
    ],
  },
  {
    id: `p6`,
    name: `Lens Case Pro Set`,
    price: 299,
    category: `accessories`,
    stock: 100,
    imageUrl: `https://images.unsplash.com/photo-1607462109225-6b64ae2dd3cb?w=400&h=300&fit=crop`,
    rating: 4.1,
    reviewCount: 44,
    description: `Premium lens care kit including hard case, microfiber cloth, cleaning spray, and lens screwdriver set.`,
    brand: `ClearVision`,
    specifications: [
      { label: `Includes`, value: `Case, Cloth, Spray` },
      { label: `Material`, value: `ABS Plastic` },
      { label: `Cloth Size`, value: `15x15 cm` },
      { label: `Spray Volume`, value: `30ml` },
    ],
    images: [
      `https://images.unsplash.com/photo-1607462109225-6b64ae2dd3cb?w=600&h=400&fit=crop`,
    ],
  },
  {
    id: `p7`,
    name: `Lenskart Blueprint`,
    price: 3299,
    originalPrice: 3999,
    category: `eyeglasses`,
    stock: 12,
    imageUrl: `https://images.unsplash.com/photo-1574258495973-f010dfbb5371?w=400&h=300&fit=crop`,
    rating: 4.4,
    reviewCount: 156,
    description: `Blue light blocking lenses in a modern rectangular frame. Ideal for extended screen time. Anti-glare coating included.`,
    brand: `Lenskart`,
    specifications: [
      { label: `Frame Material`, value: `TR90` },
      { label: `Lens Coating`, value: `Anti-Blue Light` },
      { label: `Lens Width`, value: `54mm` },
      { label: `Bridge Width`, value: `17mm` },
      { label: `Weight`, value: `15g` },
      { label: `Gender`, value: `Unisex` },
    ],
    images: [
      `https://images.unsplash.com/photo-1574258495973-f010dfbb5371?w=600&h=400&fit=crop`,
      `https://images.unsplash.com/photo-1508296695146-257a814070b4?w=600&h=400&fit=crop`,
    ],
  },
  {
    id: `p8`,
    name: `Bausch + Lomb Ultra`,
    price: 1899,
    originalPrice: 2200,
    category: `lenses`,
    stock: 35,
    imageUrl: `https://images.unsplash.com/photo-1631549916768-4119b2e5f926?w=400&h=300&fit=crop`,
    rating: 4.5,
    reviewCount: 198,
    description: `Ultra comfort monthly lenses with MoistureSeal technology. For dry eyes and extended screen use environments.`,
    brand: `Bausch + Lomb`,
    specifications: [
      { label: `Type`, value: `Monthly Disposable` },
      { label: `Water Content`, value: `46%` },
      { label: `Base Curve`, value: `8.5mm` },
      { label: `Diameter`, value: `14.2mm` },
      { label: `Pack Size`, value: `3 lenses` },
    ],
    images: [
      `https://images.unsplash.com/photo-1631549916768-4119b2e5f926?w=600&h=400&fit=crop`,
      `https://images.unsplash.com/photo-1582015752624-e8b1e4e9e6b5?w=600&h=400&fit=crop`,
    ],
  },
];

export const MOCK_USER: User = {
  id: `u1`,
  name: `Arjun Sharma`,
  email: `arjun.sharma@email.com`,
  phone: `+91 98765 43210`,
  role: `user`,
  avatar: `https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&h=100&fit=crop`,
  joinedAt: `2023-08-15`,
};

export const MOCK_ADMIN: User = {
  id: `a1`,
  name: `Admin User`,
  email: `admin@optistore.com`,
  phone: `+91 99999 00001`,
  role: `admin`,
  avatar: `https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100&h=100&fit=crop`,
  joinedAt: `2022-01-01`,
};

export const MOCK_ADDRESSES: Address[] = [
  {
    id: `addr1`,
    label: `Home`,
    line1: `42, MG Road`,
    line2: `Koramangala`,
    city: `Bangalore`,
    pincode: `560034`,
    isDefault: true,
  },
  {
    id: `addr2`,
    label: `Office`,
    line1: `101, Prestige Tech Park`,
    line2: `Outer Ring Road`,
    city: `Bangalore`,
    pincode: `560103`,
    isDefault: false,
  },
];

export const MOCK_ORDERS: Order[] = [
  {
    id: `ORD-2024-001`,
    userId: `u1`,
    items: [
      { product: PRODUCTS[0], quantity: 1 },
      { product: PRODUCTS[5], quantity: 2 },
    ],
    total: 3097,
    status: `Delivered`,
    address: MOCK_ADDRESSES[0],
    placedAt: `2024-05-10`,
    paymentMethod: `UPI`,
  },
  {
    id: `ORD-2024-002`,
    userId: `u1`,
    items: [{ product: PRODUCTS[1], quantity: 1 }],
    total: 5999,
    status: `Shipped`,
    address: MOCK_ADDRESSES[0],
    placedAt: `2024-06-01`,
    paymentMethod: `Credit Card`,
  },
  {
    id: `ORD-2024-003`,
    userId: `u1`,
    items: [{ product: PRODUCTS[2], quantity: 2 }],
    total: 2598,
    status: `Confirmed`,
    address: MOCK_ADDRESSES[1],
    placedAt: `2024-06-15`,
    paymentMethod: `COD`,
  },
];

export const ALL_ORDERS: Order[] = [
  ...MOCK_ORDERS,
  {
    id: `ORD-2024-004`,
    userId: `u2`,
    items: [{ product: PRODUCTS[3], quantity: 1 }],
    total: 8499,
    status: `Confirmed`,
    address: MOCK_ADDRESSES[0],
    placedAt: `2024-06-18`,
    paymentMethod: `Net Banking`,
  },
  {
    id: `ORD-2024-005`,
    userId: `u3`,
    items: [
      { product: PRODUCTS[6], quantity: 1 },
      { product: PRODUCTS[7], quantity: 1 },
    ],
    total: 5198,
    status: `Shipped`,
    address: MOCK_ADDRESSES[1],
    placedAt: `2024-06-20`,
    paymentMethod: `UPI`,
  },
];

export const ALL_USERS: User[] = [
  MOCK_USER,
  {
    id: `u2`,
    name: `Priya Nair`,
    email: `priya.nair@email.com`,
    phone: `+91 87654 32109`,
    role: `user`,
    avatar: `https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100&h=100&fit=crop`,
    joinedAt: `2023-11-20`,
  },
  {
    id: `u3`,
    name: `Rahul Verma`,
    email: `rahul.v@email.com`,
    phone: `+91 76543 21098`,
    role: `user`,
    avatar: `https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=100&h=100&fit=crop`,
    joinedAt: `2024-01-05`,
  },
];
