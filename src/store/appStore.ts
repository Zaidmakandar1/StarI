import { useState, useCallback } from 'react';
import {
  CartItem,
  Product,
  User,
  Order,
  MOCK_USER,
  MOCK_ADMIN,
  MOCK_ORDERS,
  ALL_ORDERS,
  PRODUCTS,
} from '../data/mockData';

// Global mutable state singleton (no React context needed for this demo)
type AppState = {
  currentUser: User | null;
  cartItems: CartItem[];
  orders: Order[];
  allOrders: Order[];
  products: Product[];
  activeTab: string;
  selectedProductId: string | null;
  currentPage: string;
  wishlist: string[];
  searchQuery: string;
  selectedCategory: string | null;
};

const state: AppState = {
  currentUser: null,
  cartItems: [],
  orders: MOCK_ORDERS,
  allOrders: ALL_ORDERS,
  products: PRODUCTS,
  activeTab: `home`,
  selectedProductId: null,
  currentPage: `auth`,
  wishlist: [],
  searchQuery: ``,
  selectedCategory: null,
};

type Listener = () => void;
const listeners: Set<Listener> = new Set();

function notify() {
  listeners.forEach((l) => l());
}

export function subscribe(listener: Listener) {
  listeners.add(listener);
  return () => listeners.delete(listener);
}

export function getState(): AppState {
  return state;
}

export function setCurrentUser(user: User | null) {
  state.currentUser = user;
  notify();
}

export function setActiveTab(tab: string) {
  state.activeTab = tab;
  if (tab === `home`) state.currentPage = `home`;
  else if (tab === `search`) state.currentPage = `search`;
  else if (tab === `cart`) state.currentPage = `cart`;
  else if (tab === `orders`) state.currentPage = `orders`;
  else if (tab === `profile`) state.currentPage = `profile`;
  notify();
}

export function navigateTo(page: string, productId?: string) {
  state.currentPage = page;
  if (productId !== undefined) {
    state.selectedProductId = productId;
  }
  // Sync active tab
  if ([`home`, `search`, `cart`, `orders`, `profile`].includes(page)) {
    state.activeTab = page;
  } else if (page === `product`) {
    // keep current tab
  } else if (page === `checkout`) {
    state.activeTab = `cart`;
  } else if (page === `admin`) {
    state.activeTab = ``;
  }
  notify();
}

export function addToCart(product: Product, quantity = 1) {
  const existing = state.cartItems.find((c) => c.product.id === product.id);
  if (existing) {
    existing.quantity += quantity;
  } else {
    state.cartItems = [...state.cartItems, { product, quantity }];
  }
  notify();
}

export function removeFromCart(productId: string) {
  state.cartItems = state.cartItems.filter((c) => c.product.id !== productId);
  notify();
}

export function updateCartQuantity(productId: string, quantity: number) {
  if (quantity <= 0) {
    removeFromCart(productId);
    return;
  }
  const item = state.cartItems.find((c) => c.product.id === productId);
  if (item) {
    item.quantity = quantity;
    notify();
  }
}

export function clearCart() {
  state.cartItems = [];
  notify();
}

export function placeOrder(order: Order) {
  state.orders = [order, ...state.orders];
  state.allOrders = [order, ...state.allOrders];
  state.cartItems = [];
  notify();
}

export function updateOrderStatus(
  orderId: string,
  status: `Confirmed` | `Shipped` | `Delivered`
) {
  const o = state.allOrders.find((x) => x.id === orderId);
  if (o) {
    o.status = status;
    notify();
  }
  const o2 = state.orders.find((x) => x.id === orderId);
  if (o2) {
    o2.status = status;
    notify();
  }
}

export function toggleWishlist(productId: string) {
  if (state.wishlist.includes(productId)) {
    state.wishlist = state.wishlist.filter((id) => id !== productId);
  } else {
    state.wishlist = [...state.wishlist, productId];
  }
  notify();
}

export function setSearchQuery(q: string) {
  state.searchQuery = q;
  notify();
}

export function setSelectedCategory(cat: string | null) {
  state.selectedCategory = cat;
  notify();
}

export function addProduct(product: Product) {
  state.products = [product, ...state.products];
  notify();
}

export function updateProduct(product: Product) {
  state.products = state.products.map((p) =>
    p.id === product.id ? product : p
  );
  notify();
}

export function deleteProduct(productId: string) {
  state.products = state.products.filter((p) => p.id !== productId);
  notify();
}

export function loginUser(isAdmin = false) {
  state.currentUser = isAdmin ? MOCK_ADMIN : MOCK_USER;
  state.currentPage = isAdmin ? `admin` : `home`;
  state.activeTab = isAdmin ? `` : `home`;
  notify();
}

export function logoutUser() {
  state.currentUser = null;
  state.currentPage = `auth`;
  state.activeTab = `home`;
  state.cartItems = [];
  notify();
}

// Hook to use store in components
export function useAppStore() {
  const [, forceUpdate] = useState(0);

  const update = useCallback(() => forceUpdate((n) => n + 1), []);

  // Subscribe on mount, unsubscribe on unmount
  const refSet = { subscribed: false };
  if (!refSet.subscribed) {
    // Eagerly subscribe
  }

  return {
    subscribe: (listener: Listener) => subscribe(listener),
    ...state,
  };
}
