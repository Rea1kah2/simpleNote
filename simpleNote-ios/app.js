/**
 * SimpleNote PWA — Core Application Logic
 * Zero-friction personal expense journal.
 * Modern SVG Icons & Natural Gesture Sheet Dismiss.
 */

// MARK: - Modern SVG Icon Library (45 Curated Clean Outline 1.8px Icons)
const SVG_ICONS = {
  utensils: '<path d="M18 2v6a3 3 0 0 1-3 3 3 3 0 0 1-3-3V2"/><path d="M15 11v11"/><path d="M5 2v4a3 3 0 0 0 3 3v13"/><path d="M9 2v4"/>',
  coffee: '<path d="M18 8h1a4 4 0 0 1 0 8h-1"/><path d="M2 8h16v9a4 4 0 0 1-4 4H6a4 4 0 0 1-4-4V8z"/><line x1="6" y1="1" x2="6" y2="4"/><line x1="10" y1="1" x2="10" y2="4"/><line x1="14" y1="1" x2="14" y2="4"/>',
  pizza: '<path d="M15 11h.01"/><path d="M11 15h.01"/><path d="M16 16h.01"/><path d="M2 16l20 6-6-20A20 20 0 0 0 2 16z"/>',
  cake: '<path d="M20 21v-8a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v8"/><path d="M4 16s2-1 4-1 4 1 4 1 2-1 4-1 4 1 4 1"/><line x1="2" y1="21" x2="22" y2="21"/><line x1="12" y1="7" x2="12" y2="11"/><circle cx="12" cy="4" r="1"/>',
  beer: '<path d="M17 11h1a3 3 0 0 1 0 6h-1"/><path d="M5 6h12v12a3 3 0 0 1-3 3H8a3 3 0 0 1-3-3V6z"/><line x1="9" y1="10" x2="9" y2="17"/><line x1="13" y1="10" x2="13" y2="17"/>',
  apple: '<path d="M12 20.94c1.5 0 2.75 1.06 4 1.06 3 0 6-8 6-12.22A4.91 4.91 0 0 0 17 5c-2.22 0-4 1.44-5 2-1-.56-2.78-2-5-2a4.9 4.9 0 0 0-5 4.78C2 14 5 22 8 22c1.25 0 2.5-1.06 4-1.06z"/><path d="M10 2c1 .5 2 2 2 5"/>',
  car: '<path d="M5 17h14m-12 0a2 2 0 1 1-4 0 2 2 0 0 1 4 0zm14 0a2 2 0 1 1-4 0 2 2 0 0 1 4 0zm-15-5l1.6-4.8A2 2 0 0 1 5.5 6h13a2 2 0 0 1 1.9 1.2L22 12v5H2v-5z"/>',
  bike: '<circle cx="5.5" cy="17.5" r="3.5"/><circle cx="18.5" cy="17.5" r="3.5"/><path d="M15 6a1 1 0 1 0 0-2 1 1 0 0 0 0 2zm-3 11.5L9 11l3-4h3l3 4.5"/><path d="M5.5 17.5L9 11"/>',
  bus: '<rect x="4" y="3" width="16" height="16" rx="2"/><path d="M4 11h16"/><path d="M8 15h.01"/><path d="M16 15h.01"/><path d="M6 19v2"/><path d="M18 19v2"/>',
  train: '<rect x="4" y="3" width="16" height="15" rx="2"/><path d="M4 11h16"/><circle cx="8" cy="15" r="1"/><circle cx="16" cy="15" r="1"/><path d="M8 18l-3 3"/><path d="M16 18l3 3"/>',
  fuel: '<line x1="3" y1="22" x2="15" y2="22"/><rect x="4" y="4" width="10" height="18" rx="1"/><path d="M14 9h2a2 2 0 0 1 2 2v7a2 2 0 0 0 2 2h0a2 2 0 0 0 2-2V9l-3-3"/><line x1="7" y1="8" x2="11" y2="8"/>',
  plane: '<path d="M17.8 19.2L16 11l3.5-3.5C21 6 21.5 4 21 3.5c-.5-.5-2.5 0-4 1.5L13.5 8.5 5.3 6.7c-.9-.2-1.6.4-1.4 1.3l1.8 5.7-3.2 3.2 1.4 1.4 4.3-1.4 4.3 4.3 1.4-1.4-1.4-4.3 5.7 1.8c.9.2 1.5-.5 1.3-1.4z"/>',
  'map-pin': '<path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/>',
  'shopping-bag': '<path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"/><line x1="3" y1="6" x2="21" y2="6"/><path d="M16 10a4 4 0 0 1-8 0"/>',
  'shopping-cart': '<circle cx="9" cy="21" r="1"/><circle cx="20" cy="21" r="1"/><path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/>',
  tag: '<path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"/><line x1="7" y1="7" x2="7.01" y2="7"/>',
  package: '<line x1="16.5" y1="9.4" x2="7.5" y2="4.21"/><path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/><polyline points="3.27 6.96 12 12.01 20.73 6.96"/><line x1="12" y1="22.08" x2="12" y2="12"/>',
  shirt: '<path d="M20.38 3.46L16 2a4 4 0 0 1-8 0L3.62 3.46a2 2 0 0 0-1.34 2.23l.58 3.47a1 1 0 0 0 .99.84H6v10c0 1.1.9 2 2 2h8a2 2 0 0 0 2-2V10h2.15a1 1 0 0 0 .99-.84l.58-3.47a2 2 0 0 0-1.34-2.23z"/>',
  receipt: '<path d="M4 2v20l2-1 2 1 2-1 2 1 2-1 2 1 2-1 2 1V2l-2 1-2-1-2 1-2-1-2 1-2-1-2 1z"/><line x1="8" y1="7" x2="16" y2="7"/><line x1="8" y1="11" x2="16" y2="11"/><line x1="8" y1="15" x2="12" y2="15"/>',
  'credit-card': '<rect x="1" y="4" width="22" height="16" rx="2" ry="2"/><line x1="1" y1="10" x2="23" y2="10"/>',
  wallet: '<path d="M20 7H4a2 2 0 0 0-2 2v10a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2z"/><path d="M16 3H4a2 2 0 0 0-2 2v2"/><circle cx="16" cy="14" r="1"/>',
  briefcase: '<rect x="2" y="7" width="20" height="14" rx="2" ry="2"/><path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16"/>',
  zap: '<polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>',
  droplet: '<path d="M12 2.69l5.66 5.66a8 8 0 1 1-11.31 0z"/>',
  wifi: '<path d="M5 12.55a11 11 0 0 1 14.08 0"/><path d="M1.42 9a16 16 0 0 1 21.16 0"/><path d="M8.53 16.11a6 6 0 0 1 6.95 0"/><line x1="12" y1="20" x2="12.01" y2="20"/>',
  phone: '<rect x="5" y="2" width="14" height="20" rx="2" ry="2"/><line x1="12" y1="18" x2="12.01" y2="18"/>',
  ticket: '<rect x="2" y="6" width="20" height="12" rx="2"/><line x1="12" y1="6" x2="12" y2="18" stroke-dasharray="2 2"/>',
  gamepad: '<line x1="6" y1="12" x2="10" y2="12"/><line x1="8" y1="10" x2="8" y2="14"/><line x1="15" y1="13" x2="15.01" y2="13"/><line x1="18" y1="11" x2="18.01" y2="11"/><rect x="2" y="6" width="20" height="12" rx="6"/>',
  tv: '<rect x="2" y="7" width="20" height="15" rx="2" ry="2"/><polyline points="17 2 12 7 7 2"/>',
  music: '<path d="M9 18V5l12-2v13"/><circle cx="6" cy="18" r="3"/><circle cx="18" cy="16" r="3"/>',
  camera: '<path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z"/><circle cx="12" cy="13" r="4"/>',
  pill: '<path d="M10.5 20.5l10-10a4.95 4.95 0 1 0-7-7l-10 10a4.95 4.95 0 1 0 7 7z"/><line x1="8.5" y1="8.5" x2="15.5" y2="15.5"/>',
  'heart-pulse': '<path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/><polyline points="3 12 8 12 10 9 14 15 16 12 21 12"/>',
  dumbbell: '<path d="M6.5 6.5l11 11"/><path d="M21 21l-1-1a3 3 0 0 0-4.24 0l-1.42 1.42a3 3 0 0 0 0 4.24l1 1a3 3 0 0 0 4.24 0l1.42-1.42a3 3 0 0 0 0-4.24z"/><path d="M3 3l1 1a3 3 0 0 0 4.24 0L9.66 2.58a3 3 0 0 0 0-4.24l-1-1a3 3 0 0 0-4.24 0L3 0a3 3 0 0 0 0 4.24z"/>',
  smile: '<circle cx="12" cy="12" r="10"/><path d="M8 14s1.5 2 4 2 4-2 4-2"/><line x1="9" y1="9" x2="9.01" y2="9"/><line x1="15" y1="9" x2="15.01" y2="9"/>',
  book: '<path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>',
  'graduation-cap': '<path d="M22 10v6M2 10l10-5 10 5-10 5z"/><path d="M6 12v5c3 3 9 3 12 0v-5"/>',
  users: '<path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/>',
  paw: '<circle cx="11" cy="4" r="2"/><circle cx="18" cy="8" r="2"/><circle cx="20" cy="16" r="2"/><path d="M9 10a5 5 0 0 1 5 5v3.5a3.5 3.5 0 0 1-6.84 1.05A4 4 0 0 1 4 16c0-3.3 2.7-6 5-6z"/>',
  home: '<path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/>',
  wrench: '<path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/>',
  flame: '<path d="M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38-.5-2-1-3-1.072-2.143-.224-4.054 2-6 .5 2.5 2 4.9 4 6.5 2 1.6 3 3.5 3 5.5a7 7 0 1 1-14 0c0-1.153.433-2.294 1-3a2.5 2.5 0 0 0 2.5 2.5z"/>',
  heart: '<path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>',
  gift: '<polyline points="20 12 20 22 4 22 4 12"/><rect x="2" y="7" width="20" height="5"/><line x1="12" y1="22" x2="12" y2="7"/><path d="M12 7H7.5a2.5 2.5 0 0 1 0-5C11 2 12 7 12 7z"/><path d="M12 7h4.5a2.5 2.5 0 0 0 0-5C13 2 12 7 12 7z"/>',
  sparkles: '<path d="M12 2l2.4 7.2L22 12l-7.6 2.8L12 22l-2.4-7.2L2 12l7.6-2.8z"/>'
};

const EMOJI_TO_ICON_MAP = {
  '🍜': 'utensils',
  '🍔': 'utensils',
  '🍕': 'pizza',
  '🍰': 'cake',
  '🍺': 'beer',
  '🍎': 'apple',
  '🚗': 'car',
  '🚕': 'car',
  '🚲': 'bike',
  '🏍️': 'bike',
  '🚌': 'bus',
  '🚆': 'train',
  '⛽': 'fuel',
  '🛍️': 'shopping-bag',
  '🛒': 'shopping-cart',
  '🏷️': 'tag',
  '📦': 'package',
  '👕': 'shirt',
  '🧾': 'receipt',
  '⚡️': 'zap',
  '💧': 'droplet',
  '🌐': 'wifi',
  '💳': 'credit-card',
  '👛': 'wallet',
  '💼': 'briefcase',
  '🎬': 'ticket',
  '🎮': 'gamepad',
  '📺': 'tv',
  '☕': 'coffee',
  '💊': 'pill',
  '🩺': 'heart-pulse',
  '📚': 'book',
  '🎓': 'graduation-cap',
  '🤲': 'heart',
  '❤️': 'heart',
  '🎁': 'gift',
  '💡': 'sparkles',
  '✨': 'sparkles',
  '✈️': 'plane',
  '🏋️': 'dumbbell',
  '💻': 'phone',
  '📱': 'phone',
  '🐾': 'paw',
  '🏠': 'home',
  '🔧': 'wrench',
  '🔥': 'flame',
  '🎨': 'sparkles',
  '🌿': 'apple'
};

function renderSvgIcon(iconName, size = 18) {
  const content = SVG_ICONS[iconName] || SVG_ICONS['sparkles'];
  return `<svg viewBox="0 0 24 24" width="${size}" height="${size}" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">${content}</svg>`;
}

function resolveCategoryIconName(catOrExp) {
  if (!catOrExp) return 'sparkles';

  // 1. Check direct categoryIcon property (used on expense)
  if (catOrExp.categoryIcon && SVG_ICONS[catOrExp.categoryIcon]) {
    return catOrExp.categoryIcon;
  }

  // 2. Check direct icon property (used on category object)
  if (catOrExp.icon && SVG_ICONS[catOrExp.icon]) {
    return catOrExp.icon;
  }

  // 3. If it's an expense with a categoryId, look up category in state.categories
  if (catOrExp.categoryId && typeof state !== 'undefined' && state.categories) {
    const found = state.categories.find((c) => c.id === catOrExp.categoryId);
    if (found && found.icon && SVG_ICONS[found.icon]) {
      return found.icon;
    }
    if (found && found.emoji && EMOJI_TO_ICON_MAP[found.emoji]) {
      return EMOJI_TO_ICON_MAP[found.emoji];
    }
  }

  // 4. Fallback match by category name
  const catName = catOrExp.name || catOrExp.categoryName;
  if (catName && typeof state !== 'undefined' && state.categories) {
    const found = state.categories.find((c) => c.name && c.name.toLowerCase() === catName.toLowerCase());
    if (found && found.icon && SVG_ICONS[found.icon]) {
      return found.icon;
    }
  }

  // 5. Fallback legacy emoji mapping
  const emoji = catOrExp.emoji || catOrExp.categoryEmoji;
  if (emoji && EMOJI_TO_ICON_MAP[emoji]) {
    return EMOJI_TO_ICON_MAP[emoji];
  }

  return 'sparkles';
}

function getCategoryIcon(catOrExp, size = 18) {
  const iconName = resolveCategoryIconName(catOrExp);
  return renderSvgIcon(iconName, size);
}

// MARK: - Default Constants
const DEFAULT_CATEGORIES = [
  { id: 'cat_food', name: 'Makan & Minum', icon: 'utensils', isDefault: true, type: 'expense' },
  { id: 'cat_trans', name: 'Transportasi', icon: 'car', isDefault: true, type: 'expense' },
  { id: 'cat_shop', name: 'Belanja', icon: 'shopping-bag', isDefault: true, type: 'expense' },
  { id: 'cat_bill', name: 'Tagihan', icon: 'receipt', isDefault: true, type: 'expense' },
  { id: 'cat_fun', name: 'Hiburan', icon: 'ticket', isDefault: true, type: 'expense' },
  { id: 'cat_coffee', name: 'Kopi & Jajan', icon: 'coffee', isDefault: true, type: 'expense' },
  { id: 'cat_health', name: 'Kesehatan', icon: 'pill', isDefault: true, type: 'expense' },
  { id: 'cat_edu', name: 'Pendidikan', icon: 'book', isDefault: true, type: 'expense' },
  { id: 'cat_charity', name: 'Donasi', icon: 'heart', isDefault: true, type: 'expense' },
  { id: 'cat_other', name: 'Lainnya', icon: 'sparkles', isDefault: true, type: 'expense' }
];

const DEFAULT_INCOME_CATEGORIES = [
  { id: 'inc_salary', name: 'Gaji', icon: 'briefcase', isDefault: true, type: 'income' },
  { id: 'inc_freelance', name: 'Freelance', icon: 'zap', isDefault: true, type: 'income' },
  { id: 'inc_bonus', name: 'Bonus', icon: 'gift', isDefault: true, type: 'income' },
  { id: 'inc_gift', name: 'Hadiah', icon: 'heart', isDefault: true, type: 'income' },
  { id: 'inc_business', name: 'Usaha', icon: 'home', isDefault: true, type: 'income' },
  { id: 'inc_invest', name: 'Investasi', icon: 'wallet', isDefault: true, type: 'income' },
  { id: 'inc_other', name: 'Lainnya', icon: 'sparkles', isDefault: true, type: 'income' }
];

const DEFAULT_BOOKMARKS = [
  { id: 'bm_coffee', title: 'Kopi Pagi', amount: 18000, categoryId: 'cat_coffee', categoryName: 'Kopi & Jajan', categoryIcon: 'coffee', note: 'Kopi Pagi', type: 'expense' },
  { id: 'bm_parking', title: 'Parkir', amount: 3000, categoryId: 'cat_trans', categoryName: 'Transportasi', categoryIcon: 'car', note: 'Parkir', type: 'expense' },
  { id: 'bm_lunch', title: 'Makan Siang', amount: 25000, categoryId: 'cat_food', categoryName: 'Makan & Minum', categoryIcon: 'utensils', note: 'Makan Siang', type: 'expense' },
  { id: 'bm_salary', title: 'Gaji Bulanan', amount: 5000000, categoryId: 'inc_salary', categoryName: 'Gaji', categoryIcon: 'briefcase', note: 'Gaji Bulanan', type: 'income' },
  { id: 'bm_bonus', title: 'Bonus / Proyek', amount: 500000, categoryId: 'inc_freelance', categoryName: 'Freelance', categoryIcon: 'zap', note: 'Bonus / Proyek', type: 'income' }
];

const WARM_PALETTE = [
  '#C1440E', // Terracotta primary
  '#D97706', // Amber gold
  '#EA580C', // Burnt sienna
  '#0F766E', // Deep teal
  '#4D7C0F', // Warm olive
  '#BE185D', // Dusty rose
  '#475569', // Slate ink
  '#B45309', // Warm ochre
  '#E11D48', // Crimson rose
  '#78716C'  // Warm stone
];

const MATH_OPERATORS = new Set(['+', '-', '×', '÷', '*', '/']);

// MARK: - State Management
const state = {
  appSection: 'expense', // 'expense' | 'income'
  currentTab: 'tab-today',
  todayMode: 'expense', // 'expense' | 'income'
  historyTypeFilter: 'expense', // 'expense' | 'income' | null
  statsMode: 'expense', // 'expense' | 'income'
  expenses: [],
  categories: [],
  bookmarks: [],
  budgets: { monthlyTotalBudget: 0, categoryBudgets: {} },
  tombstones: { expenses: [], categories: [], bookmarks: [] },
  budgetsDirty: false,
  budgetsUpdatedAt: null,

  // Account, Sync, Theme & Privacy State (Almi 2.0)
  user: null,
  profile: null,
  themeMode: 'light', // 'light' | 'dark' | 'system'
  lastSyncAt: null,
  pendingSyncCount: 0,
  syncStatus: 'synced', // 'synced' | 'syncing' | 'pending' | 'offline'
  deviceSessionsCount: 1,
  isAppLocked: false,

  // History Filter State
  historyMonth: new Date(),
  selectedHistoryDate: null,
  historySearchQuery: '',
  historyCategoryFilter: null,

  // Stats State
  statsMonth: new Date(),
  statsTrendMode: 'weekly',
  statsSelectedWeekId: null,
  statsSelectedDay: null,
  shouldAutoScrollDaily: false,

  // Add Expense Modal State
  addMode: 'expense', // 'expense' | 'income'
  addAmountString: '0',
  addCategory: null,
  addDate: new Date(),

  // Edit Expense Modal State
  editingExpenseId: null,
  editAmountString: '0',
  editCategory: null,
  editDate: new Date(),
  editCustomIcon: 'sparkles'
};

// MARK: - Helpers
function formatRupiah(num) {
  const rounded = Math.round(num);
  return 'Rp ' + rounded.toString().replace(/\B(?=(\d{3})+(?!\d))/g, '.');
}

function formatCompactRupiah(num) {
  if (num >= 1000000) {
    const val = (num / 1000000).toFixed(1).replace('.0', '');
    return val + 'jt';
  } else if (num >= 1000) {
    const val = (num / 1000).toFixed(0);
    return val + 'rb';
  }
  return formatRupiah(num);
}

function formatMiniCalendarAmount(num) {
  if (num >= 1000000000) {
    return (num / 1000000000).toFixed(1).replace('.0', '') + 'M';
  }
  if (num >= 1000000) {
    return (num / 1000000).toFixed(1).replace('.0', '') + 'jt';
  }
  if (num >= 1000) {
    return Math.floor(num / 1000) + 'rb';
  }
  return String(Math.round(num));
}

function hasMathOperator(expr) {
  if (!expr) return false;
  for (const ch of String(expr)) {
    if (MATH_OPERATORS.has(ch)) return true;
  }
  return false;
}

function evaluateMathExpression(expr) {
  let clean = String(expr || '').trim();
  while (clean.length > 0 && MATH_OPERATORS.has(clean[clean.length - 1])) {
    clean = clean.slice(0, -1);
  }
  if (!clean) return 0;

  const numbers = [];
  const ops = [];
  let currentNum = '';

  for (const ch of clean) {
    if (ch >= '0' && ch <= '9') {
      currentNum += ch;
    } else if (MATH_OPERATORS.has(ch)) {
      if (currentNum.length > 0) {
        numbers.push(parseFloat(currentNum) || 0);
        currentNum = '';
        ops.push(ch);
      }
    }
  }
  if (currentNum.length > 0) {
    numbers.push(parseFloat(currentNum) || 0);
  }
  if (numbers.length === 0) return 0;

  // MDAS Pass 1: × and ÷
  const reducedNums = [numbers[0]];
  const reducedOps = [];
  for (let i = 0; i < ops.length; i++) {
    if (i + 1 >= numbers.length) break;
    const op = ops[i];
    const nextVal = numbers[i + 1];
    if (op === '×' || op === '*' || op === '÷' || op === '/') {
      const prev = reducedNums.pop();
      const res = (op === '×' || op === '*') ? prev * nextVal : (nextVal === 0 ? 0 : prev / nextVal);
      reducedNums.push(res);
    } else {
      reducedOps.push(op);
      reducedNums.push(nextVal);
    }
  }

  // MDAS Pass 2: + and -
  let total = reducedNums[0];
  for (let i = 0; i < reducedOps.length; i++) {
    if (i + 1 >= reducedNums.length) break;
    total = reducedOps[i] === '+' ? total + reducedNums[i + 1] : total - reducedNums[i + 1];
  }

  const rounded = Math.round(total);
  return rounded < 0 ? 0 : rounded;
}

function formatMathExpression(expr) {
  let out = '';
  let numToken = '';
  const flushNum = () => {
    if (numToken.length > 0) {
      const n = parseInt(numToken, 10);
      out += isNaN(n) ? numToken : n.toString().replace(/\B(?=(\d{3})+(?!\d))/g, '.');
      numToken = '';
    }
  };
  for (const ch of String(expr || '')) {
    if (ch >= '0' && ch <= '9') {
      numToken += ch;
    } else if (MATH_OPERATORS.has(ch)) {
      flushNum();
      out += ` ${ch} `;
    }
  }
  flushNum();
  return out.trim();
}

function formatTime(dateObj) {
  const d = new Date(dateObj);
  const h = String(d.getHours()).padStart(2, '0');
  const m = String(d.getMinutes()).padStart(2, '0');
  return `${h}:${m}`;
}

function formatEditedTime(dateObj) {
  if (!dateObj) return '';
  const d = new Date(dateObj);
  const now = new Date();
  const isSameDay = d.getFullYear() === now.getFullYear() &&
                    d.getMonth() === now.getMonth() &&
                    d.getDate() === now.getDate();
  const timeStr = `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
  if (isSameDay) return timeStr;
  const months = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
  return `${d.getDate()} ${months[d.getMonth()]} ${timeStr}`;
}

function formatRelativeDate(dateObj) {
  const d = new Date(dateObj);
  const now = new Date();
  
  const isSameDay = d.getFullYear() === now.getFullYear() &&
                    d.getMonth() === now.getMonth() &&
                    d.getDate() === now.getDate();
  if (isSameDay) return 'Hari Ini';
  
  const yesterday = new Date(now);
  yesterday.setDate(now.getDate() - 1);
  const isYesterday = d.getFullYear() === yesterday.getFullYear() &&
                      d.getMonth() === yesterday.getMonth() &&
                      d.getDate() === yesterday.getDate();
  if (isYesterday) return 'Kemarin';

  const days = ['Minggu', 'Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu'];
  const months = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
  return `${days[d.getDay()]}, ${d.getDate()} ${months[d.getMonth()]} ${d.getFullYear()}`;
}

function getLocalDatetimeString(dateObj) {
  const d = new Date(dateObj);
  const pad = (n) => String(n).padStart(2, '0');
  const YYYY = d.getFullYear();
  const MM = pad(d.getMonth() + 1);
  const DD = pad(d.getDate());
  const hh = pad(d.getHours());
  const mm = pad(d.getMinutes());
  return `${YYYY}-${MM}-${DD}T${hh}:${mm}`;
}

// MARK: - Bottom Floating Toast Card (High Visibility & Swipeable)
let toastTimeout = null;
function showToast({ type = 'success', title, message, duration = 4000 }) {
  triggerHaptic();
  const container = document.getElementById('toast-container');
  if (!container) return;

  container.innerHTML = '';
  if (toastTimeout) {
    clearTimeout(toastTimeout);
    toastTimeout = null;
  }

  const iconSvgMap = {
    success: '<svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>',
    info: '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 20h9"/><path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"/></svg>',
    danger: '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>',
    error: '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>'
  };

  const card = document.createElement('div');
  card.className = 'bottom-toast-card';
  card.innerHTML = `
    <span class="toast-icon-badge ${type}">${iconSvgMap[type] || iconSvgMap.success}</span>
    <div class="toast-content">
      <span class="toast-title">${escapeHtml(title)}</span>
      ${message ? `<span class="toast-message">${escapeHtml(message)}</span>` : ''}
    </div>
    <button type="button" class="toast-close-btn" title="Tutup">✕</button>
  `;

  const dismiss = () => {
    if (toastTimeout) {
      clearTimeout(toastTimeout);
      toastTimeout = null;
    }
    card.classList.remove('visible');
    card.classList.add('hiding');
    setTimeout(() => {
      if (card.parentNode) card.parentNode.removeChild(card);
    }, 280);
  };

  // Close button tap
  const closeBtn = card.querySelector('.toast-close-btn');
  if (closeBtn) {
    closeBtn.addEventListener('click', (e) => {
      e.stopPropagation();
      triggerHaptic();
      dismiss();
    });
  }

  // Swipe-down to dismiss gesture
  let startY = 0;
  let currentDelta = 0;
  card.addEventListener('touchstart', (e) => {
    if (e.touches && e.touches[0]) {
      startY = e.touches[0].clientY;
      currentDelta = 0;
    }
  }, { passive: true });

  card.addEventListener('touchmove', (e) => {
    if (e.touches && e.touches[0]) {
      const delta = e.touches[0].clientY - startY;
      if (delta > 0) {
        currentDelta = delta;
        card.style.transform = `translate(-50%, ${delta}px)`;
      }
    }
  }, { passive: true });

  card.addEventListener('touchend', () => {
    if (currentDelta > 35) {
      triggerHaptic();
      dismiss();
    } else {
      card.style.transform = '';
    }
  });

  container.appendChild(card);

  requestAnimationFrame(() => {
    card.classList.add('visible');
  });

  toastTimeout = setTimeout(() => {
    dismiss();
  }, duration);
}

function formatMonthYear(dateObj) {
  const d = new Date(dateObj);
  const months = ['Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni', 'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember'];
  return `${months[d.getMonth()]} ${d.getFullYear()}`;
}

const OWNER_USER_KEY = 'almi_owner_user_id';
const SYNC_CURSOR_KEY = 'almi_last_sync_cursor';
const TOMBSTONES_KEY = 'almi_tombstones';
const BUDGET_META_KEY = 'almi_budget_meta';
const THEME_STORAGE_KEY = 'almi_theme_mode';
const APPLOCK_PIN_KEY = 'almi_applock_pin_hash';
const APPLOCK_BIO_KEY = 'almi_applock_bio_enabled';

function isNativeCapacitor() {
  return Boolean(
    typeof window !== 'undefined' &&
    window.Capacitor &&
    typeof window.Capacitor.isNativePlatform === 'function' &&
    window.Capacitor.isNativePlatform()
  );
}

function resolveEffectiveTheme(mode) {
  if (mode === 'dark') return 'dark';
  if (mode === 'system') {
    try {
      return window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
    } catch (_) {
      return 'light';
    }
  }
  return 'light';
}

function applyThemeMode(mode, persist = true) {
  const valid = ['light', 'dark', 'system'].includes(mode) ? mode : 'light';
  state.themeMode = valid;
  if (persist) {
    try { localStorage.setItem(THEME_STORAGE_KEY, valid); } catch (_) {}
  }

  const resolved = resolveEffectiveTheme(valid);
  const isDark = resolved === 'dark';
  document.documentElement.dataset.theme = resolved;

  const themeMeta = document.querySelector('meta[name="theme-color"]');
  if (themeMeta) {
    themeMeta.setAttribute('content', isDark ? '#121110' : '#F8F5F0');
  }

  const selectEl = document.getElementById('select-theme-mode');
  if (selectEl && selectEl.value !== valid) {
    selectEl.value = valid;
  }

  if (isNativeCapacitor()) {
    try {
      const StatusBar = window.Capacitor?.Plugins?.StatusBar;
      if (StatusBar) {
        StatusBar.setStyle({
          style: isDark ? 'DARK' : 'LIGHT',
          backgroundColor: isDark ? '#121110' : '#F8F5F0'
        }).catch(() => {});
      }
    } catch (_) {}
  }
}

function initThemeManager() {
  let saved = 'light';
  try { saved = localStorage.getItem(THEME_STORAGE_KEY) || 'light'; } catch (_) {}
  applyThemeMode(saved, false);

  try {
    if (window.matchMedia) {
      const mq = window.matchMedia('(prefers-color-scheme: dark)');
      const onChange = () => {
        if (state.themeMode === 'system') applyThemeMode('system', false);
      };
      if (mq.addEventListener) mq.addEventListener('change', onChange);
      else if (mq.addListener) mq.addListener(onChange);
    }
  } catch (_) {}
}

function initNativeCapacitorBridge() {
  if (!isNativeCapacitor()) return;
  applyThemeMode(state.themeMode, false);
  syncNativePrivacyShield();
}

function triggerHaptic(style = 'Light') {
  try {
    if (isNativeCapacitor() && window.Capacitor?.Plugins?.Haptics) {
      window.Capacitor.Plugins.Haptics.impact({ style }).catch(() => {});
      return;
    }
  } catch (_) {}
  if (navigator.vibrate) {
    navigator.vibrate(12);
  }
}

// MARK: - IndexedDB Storage Engine (v2 — Multi-User Offline-First)
const DB_NAME = 'simplenote_db';
const DB_VERSION = 2;
let dbInstance = null;

function openDB() {
  return new Promise((resolve) => {
    if (dbInstance) return resolve(dbInstance);
    if (!window.indexedDB) {
      console.warn('IndexedDB not supported, falling back to localStorage');
      return resolve(null);
    }

    const request = indexedDB.open(DB_NAME, DB_VERSION);
    request.onupgradeneeded = (e) => {
      const db = e.target.result;
      if (!db.objectStoreNames.contains('expenses')) {
        db.createObjectStore('expenses', { keyPath: 'id' });
      }
      if (!db.objectStoreNames.contains('categories')) {
        db.createObjectStore('categories', { keyPath: 'id' });
      }
      if (!db.objectStoreNames.contains('bookmarks')) {
        db.createObjectStore('bookmarks', { keyPath: 'id' });
      }
      if (!db.objectStoreNames.contains('meta')) {
        db.createObjectStore('meta', { keyPath: 'key' });
      }
    };
    request.onsuccess = (e) => {
      dbInstance = e.target.result;
      resolve(dbInstance);
    };
    request.onerror = (e) => {
      console.error('IndexedDB open error:', e);
      resolve(null);
    };
  });
}

function idbGetAll(storeName) {
  return new Promise((resolve) => {
    openDB().then((db) => {
      if (!db || !db.objectStoreNames.contains(storeName)) return resolve(null);
      try {
        const tx = db.transaction(storeName, 'readonly');
        const store = tx.objectStore(storeName);
        const req = store.getAll();
        req.onsuccess = () => resolve(req.result || []);
        req.onerror = () => resolve(null);
      } catch (err) {
        console.error('idbGetAll error:', err);
        resolve(null);
      }
    });
  });
}

function idbSaveAll(storeName, items) {
  return new Promise((resolve) => {
    openDB().then((db) => {
      if (!db || !db.objectStoreNames.contains(storeName)) return resolve(false);
      try {
        const tx = db.transaction(storeName, 'readwrite');
        const store = tx.objectStore(storeName);
        store.clear();
        (items || []).forEach((item) => store.put(item));
        tx.oncomplete = () => resolve(true);
        tx.onerror = () => resolve(false);
      } catch (err) {
        console.error('idbSaveAll error:', err);
        resolve(false);
      }
    });
  });
}

function idbClearAllStores() {
  return new Promise((resolve) => {
    openDB().then((db) => {
      if (!db) return resolve(true);
      try {
        const names = ['expenses', 'categories', 'bookmarks', 'meta'].filter((n) => db.objectStoreNames.contains(n));
        if (names.length === 0) return resolve(true);
        const tx = db.transaction(names, 'readwrite');
        names.forEach((n) => tx.objectStore(n).clear());
        tx.oncomplete = () => resolve(true);
        tx.onerror = () => resolve(false);
      } catch (_) {
        resolve(false);
      }
    });
  });
}

// MARK: - Multi-User Supabase Offline-First Delta Sync Engine
let isSyncing = false;
let syncDebounceTimer = null;

function ensureTombstoneBuckets() {
  if (!state.tombstones || typeof state.tombstones !== 'object') {
    state.tombstones = { expenses: [], categories: [], bookmarks: [] };
  }
  ['expenses', 'categories', 'bookmarks'].forEach((k) => {
    if (!Array.isArray(state.tombstones[k])) state.tombstones[k] = [];
  });
}

function recordTombstone(kind, item) {
  if (!item || !item.id) return;
  ensureTombstoneBuckets();
  const nowIso = new Date().toISOString();
  const list = state.tombstones[kind].filter((t) => t.id !== item.id);
  list.push({
    ...item,
    deletedAt: nowIso,
    updatedAt: nowIso,
    isDirty: true
  });
  state.tombstones[kind] = list;
}

function getDirtyCount() {
  ensureTombstoneBuckets();
  let count = 0;
  count += state.expenses.filter((e) => e.isDirty).length;
  count += state.categories.filter((c) => c.isDirty).length;
  count += state.bookmarks.filter((b) => b.isDirty).length;
  count += state.tombstones.expenses.filter((t) => t.isDirty).length;
  count += state.tombstones.categories.filter((t) => t.isDirty).length;
  count += state.tombstones.bookmarks.filter((t) => t.isDirty).length;
  if (state.budgetsDirty) count += 1;
  return count;
}

function scheduleDeltaSync(delayMs = 500) {
  if (syncDebounceTimer) clearTimeout(syncDebounceTimer);
  syncDebounceTimer = setTimeout(() => {
    syncWithSupabase({ force: true });
  }, delayMs);
}

function updateSyncIndicator(status) {
  const dirtyCount = getDirtyCount();
  state.pendingSyncCount = dirtyCount;
  const effective = status || (navigator.onLine ? (dirtyCount > 0 ? 'pending' : 'synced') : 'offline');
  state.syncStatus = effective;

  const headerDot = document.getElementById('header-sync-dot');
  if (headerDot) {
    headerDot.classList.remove('synced', 'pending', 'offline', 'syncing');
    headerDot.classList.add(effective === 'syncing' ? 'pending' : effective);
  }

  const badge = document.getElementById('storage-status-badge');
  if (badge) {
    if (effective === 'offline') {
      const pendingSuffix = dirtyCount > 0 ? ` (${dirtyCount} menunggu)` : '';
      badge.innerHTML = `<span class="accent-dot" style="background:#D97706;"></span> Mode offline${pendingSuffix}`;
    } else if (effective === 'syncing') {
      badge.innerHTML = `<span class="accent-dot" style="background:#D97706;"></span> Menyinkronkan...`;
    } else if (dirtyCount > 0 || effective === 'pending') {
      badge.innerHTML = `<span class="accent-dot" style="background:#D97706;"></span> ${dirtyCount} perubahan menunggu sinkronisasi`;
    } else {
      const modeTag = window.AlmiCloud && window.AlmiCloud.getMode() === 'mock' ? ' (Lokal)' : '';
      badge.innerHTML = `<span class="accent-dot" style="background:#059669;"></span> Cloud tersinkron${modeTag}`;
    }
  }
}

function toRemoteExpense(exp, uid) {
  return {
    id: exp.id,
    user_id: uid,
    amount: Number(exp.amount) || 0,
    note: exp.note || '',
    timestamp: exp.timestamp || new Date().toISOString(),
    category_id: exp.categoryId || (exp.type === 'income' ? 'inc_other' : 'cat_other'),
    category_name: exp.categoryName || 'Lainnya',
    category_icon: exp.categoryIcon || 'sparkles',
    type: exp.type === 'income' ? 'income' : 'expense',
    updated_at: exp.updatedAt || new Date().toISOString(),
    deleted_at: exp.deletedAt || null
  };
}

function fromRemoteExpense(r) {
  return {
    id: r.id,
    amount: Number(r.amount) || 0,
    note: r.note || '',
    timestamp: r.timestamp,
    categoryId: r.category_id,
    categoryName: r.category_name,
    categoryIcon: r.category_icon || 'sparkles',
    type: r.type === 'income' ? 'income' : 'expense',
    updatedAt: r.updated_at || r.timestamp,
    deletedAt: r.deleted_at || null,
    isDirty: false
  };
}

function toRemoteCategory(cat, uid) {
  return {
    id: cat.id,
    user_id: uid,
    name: cat.name || 'Kategori',
    icon: cat.icon || 'sparkles',
    is_default: Boolean(cat.isDefault),
    type: cat.type === 'income' ? 'income' : 'expense',
    updated_at: cat.updatedAt || new Date().toISOString(),
    deleted_at: cat.deletedAt || null
  };
}

function fromRemoteCategory(r) {
  return {
    id: r.id,
    name: r.name,
    icon: r.icon || 'sparkles',
    isDefault: Boolean(r.is_default),
    type: r.type === 'income' ? 'income' : 'expense',
    updatedAt: r.updated_at || new Date().toISOString(),
    deletedAt: r.deleted_at || null,
    isDirty: false
  };
}

function toRemoteBookmark(bm, uid) {
  return {
    id: bm.id,
    user_id: uid,
    title: bm.title || 'Favorit',
    amount: Number(bm.amount) || 0,
    category_id: bm.categoryId || 'cat_other',
    category_name: bm.categoryName || 'Lainnya',
    category_icon: bm.categoryIcon || 'sparkles',
    note: bm.note || '',
    type: bm.type === 'income' ? 'income' : 'expense',
    updated_at: bm.updatedAt || new Date().toISOString(),
    deleted_at: bm.deletedAt || null
  };
}

function fromRemoteBookmark(r) {
  return {
    id: r.id,
    title: r.title,
    amount: Number(r.amount) || 0,
    categoryId: r.category_id,
    categoryName: r.category_name,
    categoryIcon: r.category_icon || 'sparkles',
    note: r.note || '',
    type: r.type === 'income' ? 'income' : 'expense',
    updatedAt: r.updated_at || new Date().toISOString(),
    deletedAt: r.deleted_at || null,
    isDirty: false
  };
}

function mergeDeltaList(localActive, localTombstones, remoteRows, fromRemoteFn) {
  const activeMap = new Map(localActive.map((item) => [item.id, item]));
  const tombMap = new Map(localTombstones.map((item) => [item.id, item]));
  let changed = false;

  (remoteRows || []).forEach((raw) => {
    const item = fromRemoteFn(raw);
    const remoteTs = new Date(item.updatedAt || 0).getTime();
    const existingActive = activeMap.get(item.id);
    const existingTomb = tombMap.get(item.id);
    const localTs = Math.max(
      existingActive ? new Date(existingActive.updatedAt || existingActive.timestamp || 0).getTime() : 0,
      existingTomb ? new Date(existingTomb.updatedAt || existingTomb.deletedAt || 0).getTime() : 0
    );

    if (remoteTs < localTs && ((existingActive && existingActive.isDirty) || (existingTomb && existingTomb.isDirty))) {
      return;
    }

    if (item.deletedAt) {
      if (existingActive) {
        activeMap.delete(item.id);
        changed = true;
      }
      tombMap.set(item.id, { ...item, isDirty: false });
    } else {
      tombMap.delete(item.id);
      const prevStr = existingActive ? JSON.stringify({ ...existingActive, isDirty: false }) : '';
      const nextStr = JSON.stringify({ ...item, isDirty: false });
      if (prevStr !== nextStr) {
        activeMap.set(item.id, { ...item, isDirty: false });
        changed = true;
      }
    }
  });

  // Prune synced tombstones older than 30 days
  const cutoff = Date.now() - 30 * 24 * 60 * 60 * 1000;
  const prunedTombs = Array.from(tombMap.values()).filter((t) => {
    if (t.isDirty) return true;
    return new Date(t.deletedAt || t.updatedAt || 0).getTime() >= cutoff;
  });

  return {
    active: Array.from(activeMap.values()),
    tombstones: prunedTombs,
    changed
  };
}

async function syncWithSupabase({ force = false, showFeedback = false } = {}) {
  if (!window.AlmiCloud || !window.AlmiCloud.isReady()) return;
  const session = window.AlmiCloud.getSession();
  if (!session?.user?.id) return;
  if (isSyncing) return;

  if (!navigator.onLine && window.AlmiCloud.getMode() === 'live') {
    updateSyncIndicator('offline');
    if (showFeedback) {
      showToast({ type: 'info', title: 'Mode Offline', message: 'Perubahan tersimpan aman di perangkat dan akan tersinkron saat online.' });
    }
    return;
  }

  isSyncing = true;
  updateSyncIndicator('syncing');

  try {
    const uid = session.user.id;
    ensureTombstoneBuckets();

    // 1. Check device session revocation & heartbeat
    const hb = await window.AlmiCloud.heartbeatDeviceSession();
    if (hb && hb.revoked) {
      isSyncing = false;
      await handleForcedRemoteLogout();
      return;
    }

    // 2. Push dirty records & tombstones
    const dirtyExpenses = [
      ...state.expenses.filter((e) => e.isDirty),
      ...state.tombstones.expenses.filter((t) => t.isDirty)
    ];
    if (dirtyExpenses.length > 0) {
      await window.AlmiCloud.upsertTable('expenses', dirtyExpenses.map((e) => toRemoteExpense(e, uid)));
      state.expenses.forEach((e) => { if (e.isDirty) e.isDirty = false; });
      state.tombstones.expenses.forEach((t) => { if (t.isDirty) t.isDirty = false; });
    }

    const dirtyCats = [
      ...state.categories.filter((c) => c.isDirty),
      ...state.tombstones.categories.filter((t) => t.isDirty)
    ];
    if (dirtyCats.length > 0) {
      await window.AlmiCloud.upsertTable('categories', dirtyCats.map((c) => toRemoteCategory(c, uid)));
      state.categories.forEach((c) => { if (c.isDirty) c.isDirty = false; });
      state.tombstones.categories.forEach((t) => { if (t.isDirty) t.isDirty = false; });
    }

    const dirtyBookmarks = [
      ...state.bookmarks.filter((b) => b.isDirty),
      ...state.tombstones.bookmarks.filter((t) => t.isDirty)
    ];
    if (dirtyBookmarks.length > 0) {
      await window.AlmiCloud.upsertTable('bookmarks', dirtyBookmarks.map((b) => toRemoteBookmark(b, uid)));
      state.bookmarks.forEach((b) => { if (b.isDirty) b.isDirty = false; });
      state.tombstones.bookmarks.forEach((t) => { if (t.isDirty) t.isDirty = false; });
    }

    if (state.budgetsDirty) {
      const bUpdated = state.budgetsUpdatedAt || new Date().toISOString();
      await window.AlmiCloud.upsertTable('user_budgets', [{
        user_id: uid,
        monthly_total_budget: Number(state.budgets?.monthlyTotalBudget) || 0,
        category_budgets: state.budgets?.categoryBudgets || {},
        updated_at: bUpdated
      }]);
      state.budgetsDirty = false;
      state.budgetsUpdatedAt = bUpdated;
    }

    // 3. Pull delta changes since lastSyncCursor
    let cursor = null;
    try { cursor = localStorage.getItem(SYNC_CURSOR_KEY) || null; } catch (_) {}

    const [remExp, remCat, remBm, remBud] = await Promise.all([
      window.AlmiCloud.pullDelta('expenses', cursor),
      window.AlmiCloud.pullDelta('categories', cursor),
      window.AlmiCloud.pullDelta('bookmarks', cursor),
      window.AlmiCloud.pullDelta('user_budgets', cursor)
    ]);

    let anyChanged = false;

    const expMerged = mergeDeltaList(state.expenses, state.tombstones.expenses, remExp, fromRemoteExpense);
    if (expMerged.changed) {
      state.expenses = expMerged.active.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
      anyChanged = true;
    }
    state.tombstones.expenses = expMerged.tombstones;

    const catMerged = mergeDeltaList(state.categories, state.tombstones.categories, remCat, fromRemoteCategory);
    if (catMerged.changed) {
      state.categories = catMerged.active;
      anyChanged = true;
    }
    state.tombstones.categories = catMerged.tombstones;

    const bmMerged = mergeDeltaList(state.bookmarks, state.tombstones.bookmarks, remBm, fromRemoteBookmark);
    if (bmMerged.changed) {
      state.bookmarks = bmMerged.active;
      anyChanged = true;
    }
    state.tombstones.bookmarks = bmMerged.tombstones;

    if (Array.isArray(remBud) && remBud.length > 0) {
      const rb = remBud[remBud.length - 1];
      const remoteTs = new Date(rb.updated_at || 0).getTime();
      const localTs = new Date(state.budgetsUpdatedAt || 0).getTime();
      if (!state.budgetsDirty && remoteTs >= localTs) {
        state.budgets = {
          monthlyTotalBudget: Number(rb.monthly_total_budget) || 0,
          categoryBudgets: rb.category_budgets && typeof rb.category_budgets === 'object' ? rb.category_budgets : {}
        };
        state.budgetsUpdatedAt = rb.updated_at;
        anyChanged = true;
      }
    }

    // Advance sync cursor
    const allUpdated = [
      ...remExp.map((r) => r.updated_at),
      ...remCat.map((r) => r.updated_at),
      ...remBm.map((r) => r.updated_at),
      ...remBud.map((r) => r.updated_at)
    ].filter(Boolean);
    const nextCursor = allUpdated.length > 0
      ? allUpdated.sort()[allUpdated.length - 1]
      : (cursor || new Date().toISOString());
    try { localStorage.setItem(SYNC_CURSOR_KEY, nextCursor); } catch (_) {}
    state.lastSyncAt = new Date().toISOString();

    // Refresh profile & active devices count
    const [prof, devSessions] = await Promise.all([
      window.AlmiCloud.getProfile().catch(() => null),
      window.AlmiCloud.listDeviceSessions().catch(() => [])
    ]);
    if (prof) state.profile = prof;
    if (Array.isArray(devSessions) && devSessions.length > 0) {
      state.deviceSessionsCount = devSessions.length;
    }

    sanitizeData();
    persistLocalStateOnly();
    renderAccountIdentity();
    if (anyChanged || force) renderAll();
    updateSyncIndicator('synced');

    if (showFeedback) {
      showToast({ type: 'success', title: 'Sinkronisasi Selesai', message: 'Seluruh catatanmu sudah paling baru.' });
    }
  } catch (err) {
    console.warn('Supabase delta sync note:', err?.message || err);
    updateSyncIndicator(navigator.onLine ? 'pending' : 'offline');
    if (showFeedback) {
      showToast({ type: 'error', title: 'Sinkronisasi Tertunda', message: err?.message || 'Periksa koneksi internetmu.' });
    }
  } finally {
    isSyncing = false;
  }
}

// MARK: - Data Sanitization & Self-Healing
function sanitizeData() {
  ensureTombstoneBuckets();
  const nowIso = new Date().toISOString();

  if (!Array.isArray(state.categories) || state.categories.length === 0) {
    state.categories = [...DEFAULT_CATEGORIES, ...DEFAULT_INCOME_CATEGORIES].map((c) => ({ ...c, updatedAt: nowIso }));
  } else {
    state.categories.forEach((cat) => {
      if (!cat.type) cat.type = 'expense';
      if (!cat.icon || !SVG_ICONS[cat.icon]) {
        const def = [...DEFAULT_CATEGORIES, ...DEFAULT_INCOME_CATEGORIES].find((dc) => dc.id === cat.id);
        if (def && def.icon) {
          cat.icon = def.icon;
        } else if (cat.emoji && EMOJI_TO_ICON_MAP[cat.emoji]) {
          cat.icon = EMOJI_TO_ICON_MAP[cat.emoji];
        } else {
          cat.icon = 'sparkles';
        }
      }
      if (!cat.updatedAt) cat.updatedAt = nowIso;
      delete cat.emoji;
    });

    const hasExpenseCats = state.categories.some((c) => c.type !== 'income');
    if (!hasExpenseCats) {
      state.categories.unshift(...DEFAULT_CATEGORIES.map((c) => ({ ...c, updatedAt: nowIso })));
    }
    const hasIncomeCats = state.categories.some((c) => c.type === 'income');
    if (!hasIncomeCats) {
      state.categories.push(...DEFAULT_INCOME_CATEGORIES.map((c) => ({ ...c, updatedAt: nowIso })));
    }
  }

  if (!Array.isArray(state.expenses)) {
    state.expenses = [];
  } else {
    state.expenses = state.expenses
      .filter((exp) => exp && !exp.deletedAt)
      .map((exp) => {
        if (!exp.type) exp.type = 'expense';
        exp.categoryIcon = resolveCategoryIconName(exp);
        if (!exp.updatedAt) exp.updatedAt = exp.timestamp || nowIso;
        delete exp.categoryEmoji;
        delete exp.emoji;
        return exp;
      })
      .sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
  }

  if (!Array.isArray(state.bookmarks)) {
    state.bookmarks = DEFAULT_BOOKMARKS.map((b) => ({ ...b, updatedAt: nowIso }));
  } else {
    state.bookmarks = state.bookmarks.filter((b) => b && !b.deletedAt);
    state.bookmarks.forEach((bm) => {
      if (!bm.type) bm.type = 'expense';
      if (typeof bm.note !== 'string') bm.note = '';
      if (!bm.updatedAt) bm.updatedAt = nowIso;
    });
  }

  if (!state.budgets || typeof state.budgets !== 'object') {
    state.budgets = { monthlyTotalBudget: 0, categoryBudgets: {} };
  } else {
    state.budgets.monthlyTotalBudget = Number(state.budgets.monthlyTotalBudget) || 0;
    if (!state.budgets.categoryBudgets || typeof state.budgets.categoryBudgets !== 'object') {
      state.budgets.categoryBudgets = {};
    }
  }
}

function persistLocalStateOnly() {
  ensureTombstoneBuckets();
  idbSaveAll('categories', state.categories);
  idbSaveAll('expenses', state.expenses);
  idbSaveAll('bookmarks', state.bookmarks);
  try {
    localStorage.setItem('simplenote_categories', JSON.stringify(state.categories));
    localStorage.setItem('simplenote_expenses', JSON.stringify(state.expenses));
    localStorage.setItem('simplenote_bookmarks', JSON.stringify(state.bookmarks));
    localStorage.setItem('simplenote_budgets', JSON.stringify(state.budgets));
    localStorage.setItem(TOMBSTONES_KEY, JSON.stringify(state.tombstones));
    localStorage.setItem(BUDGET_META_KEY, JSON.stringify({
      dirty: Boolean(state.budgetsDirty),
      updatedAt: state.budgetsUpdatedAt
    }));
  } catch (e) {
    console.error('LocalStorage write error:', e);
  }
}

async function wipeAllLocalFinancialData({ clearAppLock = true } = {}) {
  await idbClearAllStores();
  const keysToRemove = [
    'simplenote_categories',
    'simplenote_expenses',
    'simplenote_bookmarks',
    'simplenote_budgets',
    OWNER_USER_KEY,
    SYNC_CURSOR_KEY,
    TOMBSTONES_KEY,
    BUDGET_META_KEY,
    'sn_delete_password_hash'
  ];
  if (clearAppLock) {
    keysToRemove.push(APPLOCK_PIN_KEY, APPLOCK_BIO_KEY);
  }
  keysToRemove.forEach((k) => {
    try { localStorage.removeItem(k); } catch (_) {}
  });

  state.expenses = [];
  state.categories = [...DEFAULT_CATEGORIES, ...DEFAULT_INCOME_CATEGORIES];
  state.bookmarks = [...DEFAULT_BOOKMARKS];
  state.budgets = { monthlyTotalBudget: 0, categoryBudgets: {} };
  state.tombstones = { expenses: [], categories: [], bookmarks: [] };
  state.budgetsDirty = false;
  state.budgetsUpdatedAt = null;
  state.lastSyncAt = null;
  state.pendingSyncCount = 0;
  state.isAppLocked = false;
  syncNativePrivacyShield();
}

// MARK: - Persistence & Multi-User Local Bootstrap
async function detectUnclaimedLegacyRecords() {
  let owner = null;
  try { owner = localStorage.getItem(OWNER_USER_KEY); } catch (_) {}
  if (owner) return null;

  const dbExpenses = (await idbGetAll('expenses')) || [];
  let lsExpenses = [];
  try { lsExpenses = JSON.parse(localStorage.getItem('simplenote_expenses') || '[]'); } catch (_) {}
  const mergedExp = dbExpenses.length > 0 ? dbExpenses : lsExpenses;

  const dbCats = (await idbGetAll('categories')) || [];
  let lsCats = [];
  try { lsCats = JSON.parse(localStorage.getItem('simplenote_categories') || '[]'); } catch (_) {}
  const cats = dbCats.length > 0 ? dbCats : lsCats;
  const customCats = (cats || []).filter((c) => c && !c.isDefault);

  if ((mergedExp && mergedExp.length > 0) || customCats.length > 0) {
    return {
      expenses: mergedExp || [],
      categories: cats || [],
      customCatCount: customCats.length
    };
  }
  return null;
}

function promptLegacyMigrationModal(legacyInfo, uid) {
  return new Promise((resolve) => {
    const modal = document.getElementById('modal-legacy-migration');
    const msgEl = document.getElementById('legacy-migration-message');
    const btnMigrate = document.getElementById('btn-legacy-migrate');
    const btnDiscard = document.getElementById('btn-legacy-discard');
    if (!modal || !btnMigrate || !btnDiscard) {
      resolve('migrate');
      return;
    }

    const expCount = legacyInfo.expenses.length;
    const catNote = legacyInfo.customCatCount > 0 ? ` dan ${legacyInfo.customCatCount} kategori khusus` : '';
    if (msgEl) {
      msgEl.textContent = `Ditemukan ${expCount} transaksi lama${catNote} di perangkat ini sebelum pembaruan Almi 2.0. Pindahkan ke akun barumu atau pilih Abaikan untuk menghapus catatan lama ini.`;
    }

    const cleanup = (choice) => {
      modal.classList.remove('open');
      btnMigrate.removeEventListener('click', onMigrate);
      btnDiscard.removeEventListener('click', onDiscard);
      resolve(choice);
    };
    const onMigrate = () => { triggerHaptic(); cleanup('migrate'); };
    const onDiscard = () => { triggerHaptic(); cleanup('discard'); };

    btnMigrate.addEventListener('click', onMigrate);
    btnDiscard.addEventListener('click', onDiscard);
    modal.classList.add('open');
  });
}

async function loadDataForUser(uid) {
  if (navigator.storage && navigator.storage.persist) {
    navigator.storage.persist().catch(() => {});
  }

  let currentOwner = null;
  try { currentOwner = localStorage.getItem(OWNER_USER_KEY); } catch (_) {}

  // Cross-user isolation guard: wipe any leftover data from a different user
  if (currentOwner && currentOwner !== uid) {
    await wipeAllLocalFinancialData({ clearAppLock: true });
    currentOwner = null;
  }

  // One-time pre-v2.0 Legacy Migration prompt
  if (!currentOwner) {
    const legacy = await detectUnclaimedLegacyRecords();
    if (legacy) {
      // Load defaults in background while prompting user
      const choice = await promptLegacyMigrationModal(legacy, uid);
      if (choice === 'discard') {
        await wipeAllLocalFinancialData({ clearAppLock: false });
      } else {
        const nowIso = new Date().toISOString();
        state.expenses = (legacy.expenses || []).map((e) => ({ ...e, updatedAt: e.updatedAt || nowIso, isDirty: true }));
        state.categories = (legacy.categories && legacy.categories.length > 0 ? legacy.categories : [...DEFAULT_CATEGORIES, ...DEFAULT_INCOME_CATEGORIES])
          .map((c) => ({ ...c, updatedAt: c.updatedAt || nowIso, isDirty: true }));
        try {
          const rawBm = localStorage.getItem('simplenote_bookmarks');
          state.bookmarks = (rawBm ? JSON.parse(rawBm) : [...DEFAULT_BOOKMARKS]).map((b) => ({ ...b, updatedAt: b.updatedAt || nowIso, isDirty: true }));
          const rawBud = localStorage.getItem('simplenote_budgets');
          if (rawBud) {
            state.budgets = JSON.parse(rawBud);
            state.budgetsDirty = true;
            state.budgetsUpdatedAt = nowIso;
          }
        } catch (_) {}
        sanitizeData();
        persistLocalStateOnly();
        showToast({ type: 'success', title: 'Catatan Lama Dipindahkan', message: `${state.expenses.length} transaksi siap disinkronkan ke akunmu.` });
      }
    }
    try { localStorage.setItem(OWNER_USER_KEY, uid); } catch (_) {}
  }

  // 1. Load from IndexedDB / localStorage
  const dbExpenses = await idbGetAll('expenses');
  const dbCategories = await idbGetAll('categories');
  const dbBookmarks = await idbGetAll('bookmarks');

  if (dbCategories && dbCategories.length > 0) {
    state.categories = dbCategories;
  } else {
    const storedCats = localStorage.getItem('simplenote_categories');
    state.categories = storedCats ? JSON.parse(storedCats) : [...DEFAULT_CATEGORIES, ...DEFAULT_INCOME_CATEGORIES];
  }

  if (dbExpenses && dbExpenses.length > 0) {
    state.expenses = dbExpenses;
  } else {
    const storedExpenses = localStorage.getItem('simplenote_expenses');
    state.expenses = storedExpenses ? JSON.parse(storedExpenses) : [];
  }

  if (dbBookmarks && dbBookmarks.length > 0) {
    state.bookmarks = dbBookmarks;
  } else {
    try {
      const rawBm = localStorage.getItem('simplenote_bookmarks');
      state.bookmarks = rawBm !== null ? JSON.parse(rawBm) : [...DEFAULT_BOOKMARKS];
    } catch (_) {
      state.bookmarks = [...DEFAULT_BOOKMARKS];
    }
  }

  try {
    const rawBudgets = localStorage.getItem('simplenote_budgets');
    state.budgets = rawBudgets ? JSON.parse(rawBudgets) : { monthlyTotalBudget: 0, categoryBudgets: {} };
    const rawTombs = localStorage.getItem(TOMBSTONES_KEY);
    state.tombstones = rawTombs ? JSON.parse(rawTombs) : { expenses: [], categories: [], bookmarks: [] };
    const rawBMeta = localStorage.getItem(BUDGET_META_KEY);
    if (rawBMeta) {
      const parsedMeta = JSON.parse(rawBMeta);
      state.budgetsDirty = Boolean(parsedMeta.dirty);
      state.budgetsUpdatedAt = parsedMeta.updatedAt || null;
    }
  } catch (_) {
    state.budgets = { monthlyTotalBudget: 0, categoryBudgets: {} };
    state.tombstones = { expenses: [], categories: [], bookmarks: [] };
  }

  sanitizeData();
  persistLocalStateOnly();
  renderAll();
  updateSyncIndicator();

  await syncWithSupabase({ force: true });
}

function saveData() {
  persistLocalStateOnly();
  updateSyncIndicator(navigator.onLine ? 'pending' : 'offline');
  scheduleDeltaSync(400);
}

// MARK: - Backup Export & Import (Safety Net)
function exportBackupJSON() {
  const backupPayload = {
    app: 'Almi',
    version: '2.0.0',
    exportDate: new Date().toISOString(),
    totalExpenses: state.expenses.length,
    categories: state.categories,
    expenses: state.expenses,
    bookmarks: state.bookmarks,
    budgets: state.budgets
  };

  const jsonStr = JSON.stringify(backupPayload, null, 2);
  const blob = new Blob([jsonStr], { type: 'application/json' });
  const filename = `almi_backup_${new Date().toISOString().slice(0, 10)}.json`;

  if (navigator.canShare && navigator.canShare({ files: [new File([blob], filename, { type: 'application/json' })] })) {
    const file = new File([blob], filename, { type: 'application/json' });
    navigator.share({
      title: 'Cadangan Almi',
      text: 'File cadangan pengeluaran Almi',
      files: [file]
    }).catch(() => {
      downloadBlobFallback(blob, filename);
    });
  } else {
    downloadBlobFallback(blob, filename);
  }

  showToast({
    type: 'success',
    title: 'Cadangan Diekspor',
    message: 'File cadangan JSON berhasil disiapkan'
  });
}

function downloadBlobFallback(blob, filename) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  URL.revokeObjectURL(url);
}

function importBackupJSON(file) {
  const reader = new FileReader();
  reader.onload = (e) => {
    try {
      const parsed = JSON.parse(e.target.result);
      if (Array.isArray(parsed.expenses)) {
        const nowIso = new Date().toISOString();
        state.expenses = parsed.expenses.map((item) => ({ ...item, updatedAt: nowIso, isDirty: true }));
        if (Array.isArray(parsed.categories) && parsed.categories.length > 0) {
          state.categories = parsed.categories.map((c) => ({ ...c, updatedAt: nowIso, isDirty: true }));
        }
        if (Array.isArray(parsed.bookmarks)) {
          state.bookmarks = parsed.bookmarks.map((b) => ({ ...b, updatedAt: nowIso, isDirty: true }));
        }
        if (parsed.budgets && typeof parsed.budgets === 'object') {
          state.budgets = parsed.budgets;
          state.budgetsDirty = true;
          state.budgetsUpdatedAt = nowIso;
        }
        sanitizeData();
        saveData();
        renderAll();
        showToast({
          type: 'success',
          title: 'Cadangan Dipulihkan',
          message: `${state.expenses.length} transaksi berhasil dimuat`
        });
      } else {
        showToast({
          type: 'error',
          title: 'Format Tidak Valid',
          message: 'File bukan cadangan Almi'
        });
      }
    } catch (err) {
      showToast({
        type: 'error',
        title: 'Gagal Membaca File',
        message: err.message
      });
    }
  };
  reader.readAsText(file);
}

// ==========================================================================
// NATURAL GESTURE: SWIPE-DOWN TO DISMISS SHEETS
// ==========================================================================
function attachSheetSwipeToDismiss(modalBackdrop, sheetElement, onDismiss) {
  if (!modalBackdrop || !sheetElement) return;

  let startY = 0;
  let currentY = 0;
  let isDragging = false;
  let startTime = 0;

  const header = sheetElement.querySelector('.sheet-header') || sheetElement;
  const grabber = sheetElement.querySelector('.sheet-grabber') || sheetElement;

  function onTouchStart(e) {
    if (sheetElement.scrollTop > 0) return;
    const touch = e.touches[0];
    startY = touch.clientY;
    currentY = startY;
    startTime = Date.now();
    isDragging = true;
    sheetElement.style.transition = 'none';
  }

  function onTouchMove(e) {
    if (!isDragging) return;
    const touch = e.touches[0];
    currentY = touch.clientY;
    const deltaY = currentY - startY;

    if (deltaY > 0) {
      if (e.cancelable) e.preventDefault();
      sheetElement.style.transform = `translateY(${deltaY}px)`;
      const opacity = Math.max(0.1, 1 - deltaY / 300);
      modalBackdrop.style.backgroundColor = `rgba(0, 0, 0, ${0.4 * opacity})`;
    } else {
      sheetElement.style.transform = 'translateY(0)';
    }
  }

  function onTouchEnd() {
    if (!isDragging) return;
    isDragging = false;
    const deltaY = currentY - startY;
    const elapsed = Date.now() - startTime;
    const velocity = deltaY / Math.max(1, elapsed);

    sheetElement.style.transition = 'transform 0.22s cubic-bezier(0.16, 1, 0.3, 1)';
    modalBackdrop.style.transition = 'background-color 0.22s ease';

    // Drag past 80px or fast downward flick
    if (deltaY > 80 || (deltaY > 30 && velocity > 0.35)) {
      triggerHaptic();
      sheetElement.style.transform = 'translateY(100%)';
      modalBackdrop.style.backgroundColor = 'rgba(0, 0, 0, 0)';
      setTimeout(() => {
        sheetElement.style.transform = '';
        modalBackdrop.style.backgroundColor = '';
        sheetElement.style.transition = '';
        modalBackdrop.style.transition = '';
        onDismiss();
      }, 220);
    } else {
      sheetElement.style.transform = 'translateY(0)';
      modalBackdrop.style.backgroundColor = 'rgba(0, 0, 0, 0.4)';
      setTimeout(() => {
        sheetElement.style.transform = '';
        sheetElement.style.transition = '';
        modalBackdrop.style.backgroundColor = '';
      }, 220);
    }
  }

  // Attach touch listeners to grabber & header
  grabber.addEventListener('touchstart', onTouchStart, { passive: true });
  grabber.addEventListener('touchmove', onTouchMove, { passive: false });
  grabber.addEventListener('touchend', onTouchEnd);

  header.addEventListener('touchstart', onTouchStart, { passive: true });
  header.addEventListener('touchmove', onTouchMove, { passive: false });
  header.addEventListener('touchend', onTouchEnd);
}

// MARK: - DOM Initialization
let appBackgroundedAt = 0;

document.addEventListener('DOMContentLoaded', async () => {
  initThemeManager();
  initNativeCapacitorBridge();

  setupNavigation();
  setupTodayTab();
  setupIncomeTab();
  setupHistoryTab();
  setupStatsTab();
  setupSettingsTab();
  setupAddExpenseModal();
  setupEditExpenseModal();
  setupCategoryManagerModal();
  setupBudgetManagerModal();
  setupConfirmModal();
  setupAuthGate();
  setupAppLock();
  setupAccountModals();
  setupLegalDocModal();

  // Setup natural swipe-down to dismiss on all sheets
  const swipeableModalIds = [
    'modal-add-expense',
    'modal-edit-expense',
    'modal-cat-manager',
    'modal-budget-manager',
    'modal-confirm-dialog',
    'modal-account-danger-confirm',
    'modal-change-password',
    'modal-edit-profile',
    'modal-applock-settings',
    'modal-device-sessions',
    'modal-admin-stats',
    'modal-legal-doc'
  ];
  swipeableModalIds.forEach((id) => {
    const backdrop = document.getElementById(id);
    const sheet = backdrop ? backdrop.querySelector('.modal-sheet') : null;
    if (backdrop && sheet) {
      attachSheetSwipeToDismiss(backdrop, sheet, () => backdrop.classList.remove('open'));
    }
  });

  // Handle deep-link callback from native iOS ASWebAuthenticationSession / Universal Link
  window.addEventListener('almi:deep-link', async (ev) => {
    const url = ev?.detail?.url;
    if (!url || !window.AlmiCloud) return;
    try {
      const cb = await window.AlmiCloud.handleUrlCallback(url);
      if (cb?.handled) {
        if (cb.recovery) {
          showAuthGate('recovery');
        } else if (cb.session) {
          await enterAuthenticatedApp(cb.session);
        }
      }
    } catch (err) {
      showToast({ type: 'error', title: 'Gagal Memproses Tautan', message: err?.message || 'Silakan coba masuk lagi.' });
    }
  });

  // Process web OAuth / password recovery redirect callback if present
  let recoveryRequested = false;
  if (window.AlmiCloud && window.AlmiCloud.isReady()) {
    try {
      const cb = await window.AlmiCloud.handleUrlCallback(window.location.href);
      if (cb?.handled) {
        recoveryRequested = Boolean(cb.recovery);
        try {
          const cleanUrl = window.location.origin + window.location.pathname + (window.location.search.includes('ut_mock=1') ? '?ut_mock=1' : '');
          window.history.replaceState({}, document.title, cleanUrl);
        } catch (_) {}
      }
    } catch (err) {
      showToast({ type: 'error', title: 'Login Tertunda', message: err?.message || 'Tautan autentikasi tidak valid.' });
    }
  }

  const existingSession = window.AlmiCloud ? window.AlmiCloud.getSession() : null;
  if (recoveryRequested && existingSession) {
    showAuthGate('recovery');
  } else if (existingSession?.user?.id) {
    await enterAuthenticatedApp(existingSession, { triggerColdStartLock: true });
  } else {
    showAuthGate('welcome');
  }

  // Re-sync & check App Lock when app returns to foreground
  document.addEventListener('visibilitychange', () => {
    if (document.visibilityState === 'hidden') {
      appBackgroundedAt = Date.now();
    } else if (document.visibilityState === 'visible') {
      if (state.user && hasAppLockEnabled() && appBackgroundedAt > 0 && Date.now() - appBackgroundedAt > 15000) {
        openAppLockOverlay('unlock');
      }
      if (state.user) syncWithSupabase();
    }
  });

  window.addEventListener('online', () => {
    updateSyncIndicator();
    if (state.user) syncWithSupabase({ force: true });
  });

  window.addEventListener('offline', () => {
    updateSyncIndicator('offline');
  });

  // Periodic background sync every 30s when authenticated and online
  setInterval(() => {
    if (state.user && navigator.onLine) {
      syncWithSupabase();
    }
  }, 30000);

  // Register service worker (skip inside Capacitor native wrapper)
  if ('serviceWorker' in navigator && !isNativeCapacitor()) {
    navigator.serviceWorker.register('sw.js?v=21').catch((err) => {
      console.log('SW registration note:', err);
    });
  }
});

function renderAll() {
  renderTodayView();
  renderIncomeView();
  renderHistoryView();
  renderStatsView();
  renderSettingsView();
}

let activeViewUpdater = null;

function navigateToTab(targetTab) {
  state.currentTab = targetTab;
  document.querySelectorAll('.bottom-nav .nav-item').forEach((b) => {
    b.classList.toggle('active', b.getAttribute('data-tab') === targetTab);
  });
  if (typeof activeViewUpdater === 'function') {
    activeViewUpdater();
  }
}

// MARK: - Navigation
function setupNavigation() {
  const navBtns = document.querySelectorAll('.bottom-nav .nav-item');
  const btnSecExpense = document.getElementById('btn-section-expense');
  const btnSecIncome = document.getElementById('btn-section-income');
  const btnHeaderAccount = document.getElementById('btn-header-account');
  const appContainer = document.getElementById('app');

  function updateActiveView() {
    const isIncome = state.appSection === 'income';

    if (btnSecExpense && btnSecIncome) {
      if (isIncome) {
        btnSecIncome.classList.add('active');
        btnSecExpense.classList.remove('active');
      } else {
        btnSecExpense.classList.add('active');
        btnSecIncome.classList.remove('active');
      }
    }

    if (appContainer) {
      if (isIncome) {
        appContainer.classList.add('app-section-income');
        appContainer.classList.remove('app-section-expense');
      } else {
        appContainer.classList.add('app-section-expense');
        appContainer.classList.remove('app-section-income');
      }
    }

    // Hide all panes
    document.querySelectorAll('.tab-pane').forEach((p) => p.classList.remove('active'));

    const tab = state.currentTab || 'tab-today';

    if (tab === 'tab-today' || tab === 'tab-income') {
      state.currentTab = 'tab-today';
      if (isIncome) {
        const incomePane = document.getElementById('tab-income');
        if (incomePane) incomePane.classList.add('active');
        renderIncomeView();
      } else {
        const todayPane = document.getElementById('tab-today');
        if (todayPane) todayPane.classList.add('active');
        renderTodayView();
      }
    } else if (tab === 'tab-history') {
      const histPane = document.getElementById('tab-history');
      if (histPane) histPane.classList.add('active');
      renderHistoryView();
    } else if (tab === 'tab-stats') {
      const statsPane = document.getElementById('tab-stats');
      if (statsPane) statsPane.classList.add('active');
      renderStatsView();
    } else if (tab === 'tab-settings') {
      const settPane = document.getElementById('tab-settings');
      if (settPane) settPane.classList.add('active');
      renderSettingsView();
    }
  }

  activeViewUpdater = updateActiveView;

  function switchSection(section) {
    state.appSection = section; // 'expense' | 'income'
    updateActiveView();
  }

  if (btnSecExpense) {
    btnSecExpense.addEventListener('click', () => {
      triggerHaptic();
      switchSection('expense');
    });
  }

  if (btnSecIncome) {
    btnSecIncome.addEventListener('click', () => {
      triggerHaptic();
      switchSection('income');
    });
  }

  if (btnHeaderAccount) {
    btnHeaderAccount.addEventListener('click', () => {
      triggerHaptic();
      navigateToTab('tab-settings');
    });
  }

  navBtns.forEach((btn) => {
    btn.addEventListener('click', () => {
      triggerHaptic();
      const targetTab = btn.getAttribute('data-tab');
      navigateToTab(targetTab);
    });
  });
}

// ==========================================================================
// TAB 1: TODAY VIEW (Pure Pengeluaran)
// ==========================================================================
function setupTodayTab() {
  const btnOpenAdd = document.getElementById('btn-open-add');
  if (btnOpenAdd) {
    btnOpenAdd.addEventListener('click', () => {
      triggerHaptic();
      openAddModal(null, 'expense');
    });
  }
}

function renderTodayView() {
  const now = new Date();
  const days = ['Minggu', 'Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu'];
  const months = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
  
  const heroDay = document.getElementById('hero-day-name');
  if (heroDay) heroDay.textContent = days[now.getDay()];
  const heroDate = document.getElementById('hero-full-date');
  if (heroDate) heroDate.textContent = `${now.getDate()} ${months[now.getMonth()]} ${now.getFullYear()}`;

  // Filter today's pure expenses
  const todayExpenses = state.expenses.filter((exp) => {
    if (exp.type === 'income') return false;
    const d = new Date(exp.timestamp);
    return d.getFullYear() === now.getFullYear() &&
           d.getMonth() === now.getMonth() &&
           d.getDate() === now.getDate();
  });

  const expenseSum = todayExpenses.reduce((acc, curr) => acc + curr.amount, 0);

  // Display Total Expense
  const totalDisplay = document.getElementById('today-total-display');
  if (totalDisplay) {
    totalDisplay.textContent = formatRupiah(expenseSum);
  }

  // Monthly Budget Status Strip (Editorial Bar, shown when monthlyTotalBudget > 0)
  const budgetStrip = document.getElementById('today-budget-strip');
  if (budgetStrip) {
    const monthlyBudget = Number(state.budgets && state.budgets.monthlyTotalBudget) || 0;
    if (monthlyBudget > 0) {
      const monthSum = state.expenses
        .filter((exp) => {
          if (exp.type === 'income') return false;
          const d = new Date(exp.timestamp);
          return d.getFullYear() === now.getFullYear() && d.getMonth() === now.getMonth();
        })
        .reduce((acc, curr) => acc + curr.amount, 0);
      const ratio = monthSum / monthlyBudget;
      const pctInt = Math.round(ratio * 100);
      const remaining = monthlyBudget - monthSum;
      const level = ratio >= 1 ? 'danger' : (ratio >= 0.8 ? 'warning' : 'safe');
      const valText = remaining >= 0
        ? `Sisa ${formatCompactRupiah(remaining)}`
        : `Over ${formatCompactRupiah(-remaining)}`;

      budgetStrip.style.display = 'block';
      budgetStrip.innerHTML = `
        <div class="budget-strip-row">
          <span class="budget-strip-label">Anggaran Bulan Ini (${pctInt}%)</span>
          <span class="budget-strip-val ${level}">${valText}</span>
        </div>
        <div class="budget-progress-track mini" style="height: 5px;">
          <div class="budget-progress-fill ${level}" style="width: ${Math.min(Math.max(ratio * 100, 0), 100)}%;"></div>
        </div>
      `;
    } else {
      budgetStrip.style.display = 'none';
      budgetStrip.innerHTML = '';
    }
  }

  const listContainer = document.getElementById('today-expenses-list');
  const countBadge = document.getElementById('today-count-badge');
  if (countBadge) countBadge.textContent = `${todayExpenses.length} transaksi`;

  if (!listContainer) return;
  listContainer.innerHTML = '';

  if (todayExpenses.length === 0) {
    listContainer.innerHTML = `
      <div class="empty-state">
        <div class="empty-icon">${renderSvgIcon('coffee', 28)}</div>
        <div class="empty-title">Belum Ada Pengeluaran Hari Ini</div>
        <div class="empty-msg">Setiap pengeluaran kecil itu berharga. Ketuk tombol <strong>Catat</strong> di bawah untuk memulai jurnal belanjamu hari ini.</div>
      </div>
    `;
    return;
  }

  todayExpenses.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
  todayExpenses.forEach((exp) => {
    const row = createExpenseRowElement(exp);
    listContainer.appendChild(row);
  });
}

// ==========================================================================
// SECTION: INCOME VIEW (Mandiri Pemasukan)
// ==========================================================================
function setupIncomeTab() {
  const btnOpenAddIncome = document.getElementById('btn-open-add-income');
  if (btnOpenAddIncome) {
    btnOpenAddIncome.addEventListener('click', () => {
      triggerHaptic();
      openAddModal(null, 'income');
    });
  }
}

function renderIncomeView() {
  const now = new Date();
  const months = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];

  const incomeFullDate = document.getElementById('income-full-date');
  if (incomeFullDate) {
    incomeFullDate.textContent = `${now.getDate()} ${months[now.getMonth()]} ${now.getFullYear()}`;
  }

  const allIncomes = state.expenses.filter((x) => x.type === 'income');

  const todayIncomes = allIncomes.filter((x) => {
    const d = new Date(x.timestamp);
    return d.getFullYear() === now.getFullYear() &&
           d.getMonth() === now.getMonth() &&
           d.getDate() === now.getDate();
  });

  const monthIncomes = allIncomes.filter((x) => {
    const d = new Date(x.timestamp);
    return d.getFullYear() === now.getFullYear() &&
           d.getMonth() === now.getMonth();
  });

  const todaySum = todayIncomes.reduce((acc, curr) => acc + curr.amount, 0);
  const monthSum = monthIncomes.reduce((acc, curr) => acc + curr.amount, 0);

  const monthTotalDisplay = document.getElementById('income-month-total-display');
  if (monthTotalDisplay) {
    monthTotalDisplay.textContent = `+ ${formatRupiah(monthSum)}`;
  }

  const todaySubtotal = document.getElementById('income-today-subtotal');
  if (todaySubtotal) {
    todaySubtotal.textContent = `+ ${formatRupiah(todaySum)}`;
  }

  const countSubtotal = document.getElementById('income-count-subtotal');
  if (countSubtotal) {
    countSubtotal.textContent = `${monthIncomes.length} Transaksi Bulan Ini`;
  }

  const listContainer = document.getElementById('income-expenses-list');
  const countBadge = document.getElementById('income-count-badge');
  if (countBadge) countBadge.textContent = `${allIncomes.length} catatan`;

  if (!listContainer) return;
  listContainer.innerHTML = '';

  if (allIncomes.length === 0) {
    listContainer.innerHTML = `
      <div class="empty-state">
        <div class="empty-icon" style="color: var(--emerald-primary, #059669);">${renderSvgIcon('briefcase', 28)}</div>
        <div class="empty-title">Belum Ada Catatan Pemasukan</div>
        <div class="empty-msg">Gaji, freelance, atau bonus yang masuk? Ketuk tombol <strong>Catat Masuk</strong> di bawah untuk menambah pemasukan baru.</div>
      </div>
    `;
    return;
  }

  allIncomes.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
  allIncomes.forEach((exp) => {
    const row = createExpenseRowElement(exp);
    listContainer.appendChild(row);
  });
}

function createExpenseRowElement(exp) {
  const isIncome = exp.type === 'income';
  const row = document.createElement('div');
  row.className = isIncome ? 'expense-row income-row' : 'expense-row';
  const editedHtml = exp.editedAt ? `<div class="expense-edited">Diedit: ${formatEditedTime(exp.editedAt)}</div>` : '';
  const amountPrefix = isIncome ? '+ ' : '';
  row.innerHTML = `
    <span class="expense-svg-icon">${getCategoryIcon(exp, 18)}</span>
    <div class="expense-detail">
      <div class="expense-name">${escapeHtml(exp.categoryName || 'Lainnya')}</div>
      ${exp.note ? `<div class="expense-note">${escapeHtml(exp.note)}</div>` : ''}
    </div>
    <div class="expense-right">
      <div class="expense-amount">${amountPrefix}${formatRupiah(exp.amount)}</div>
      <div class="expense-time">${formatTime(exp.timestamp)}</div>
      ${editedHtml}
    </div>
  `;

  row.addEventListener('click', () => {
    triggerHaptic();
    openEditModal(exp);
  });

  return row;
}

function escapeHtml(str) {
  return String(str).replace(/[&<>"']/g, (m) => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  })[m]);
}

// ==========================================================================
// TAB 2: HISTORY VIEW (Search, Calendar & Chips)
// ==========================================================================
function setupHistoryTab() {
  const searchInput = document.getElementById('history-search-input');
  const clearBtn = document.getElementById('btn-clear-search');

  searchInput.addEventListener('input', (e) => {
    state.historySearchQuery = e.target.value;
    clearBtn.style.display = state.historySearchQuery ? 'block' : 'none';
    renderHistoryView();
  });

  clearBtn.addEventListener('click', () => {
    searchInput.value = '';
    state.historySearchQuery = '';
    clearBtn.style.display = 'none';
    renderHistoryView();
  });

  document.getElementById('btn-prev-month').addEventListener('click', () => {
    triggerHaptic();
    state.historyMonth.setMonth(state.historyMonth.getMonth() - 1);
    state.selectedHistoryDate = null;
    renderHistoryView();
  });

  document.getElementById('btn-next-month').addEventListener('click', () => {
    triggerHaptic();
    state.historyMonth.setMonth(state.historyMonth.getMonth() + 1);
    state.selectedHistoryDate = null;
    renderHistoryView();
  });

  // Quick Add Button in History Tab (respects active section)
  const quickAddBtn = document.getElementById('btn-quick-add-history');
  if (quickAddBtn) {
    quickAddBtn.addEventListener('click', () => {
      triggerHaptic();
      if (state.selectedHistoryDate) {
        openAddModal(state.selectedHistoryDate, state.appSection === 'income' ? 'income' : 'expense');
      }
    });
  }
}

function renderHistoryView() {
  const calWrapper = document.getElementById('calendar-wrapper');
  const searchActive = state.historySearchQuery.trim().length > 0;
  calWrapper.style.display = searchActive ? 'none' : 'block';

  document.getElementById('calendar-month-label').textContent = formatMonthYear(state.historyMonth);

  const isIncome = state.appSection === 'income';
  const typeLabel = isIncome ? 'Pemasukan' : 'Pengeluaran';

  // Render Calendar Grid
  renderCalendarDaysGrid();

  // Render Category Filter Chips
  renderHistoryCategoryChips();

  // Filter Expenses based on active section
  let filtered = state.expenses.filter((exp) => isIncome ? exp.type === 'income' : exp.type !== 'income');

  if (searchActive) {
    const q = state.historySearchQuery.toLowerCase();
    filtered = filtered.filter((exp) => {
      const matchNote = (exp.note || '').toLowerCase().includes(q);
      const matchCat = (exp.categoryName || '').toLowerCase().includes(q);
      const matchAmt = formatRupiah(exp.amount).toLowerCase().includes(q);
      return matchNote || matchCat || matchAmt;
    });
  } else {
    // Filter by active month
    filtered = filtered.filter((exp) => {
      const d = new Date(exp.timestamp);
      return d.getFullYear() === state.historyMonth.getFullYear() &&
             d.getMonth() === state.historyMonth.getMonth();
    });

    // Filter by selected date if any
    if (state.selectedHistoryDate) {
      filtered = filtered.filter((exp) => {
        const d = new Date(exp.timestamp);
        return d.getFullYear() === state.selectedHistoryDate.getFullYear() &&
               d.getMonth() === state.selectedHistoryDate.getMonth() &&
               d.getDate() === state.selectedHistoryDate.getDate();
      });
    }
  }

  // Filter by category chip if selected
  if (state.historyCategoryFilter) {
    filtered = filtered.filter((exp) => {
      return exp.categoryId === state.historyCategoryFilter.id ||
             exp.categoryName === state.historyCategoryFilter.name;
    });
  }

  // Calculate Total
  const total = filtered.reduce((acc, curr) => acc + curr.amount, 0);
  const prefix = isIncome ? '+ ' : '';
  document.getElementById('history-filtered-total').textContent = `Total: ${prefix}${formatRupiah(total)}`;

  const statusLabel = document.getElementById('history-filter-status');
  const quickAddBtn = document.getElementById('btn-quick-add-history');

  if (searchActive) {
    statusLabel.textContent = `Pencarian: "${state.historySearchQuery}" (${typeLabel})`;
    if (quickAddBtn) quickAddBtn.style.display = 'none';
  } else if (state.selectedHistoryDate) {
    statusLabel.textContent = `${formatRelativeDate(state.selectedHistoryDate)} (${typeLabel})`;
    if (quickAddBtn) quickAddBtn.style.display = 'inline-flex';
  } else {
    statusLabel.textContent = `Semua ${typeLabel} Bulan Ini`;
    if (quickAddBtn) quickAddBtn.style.display = 'none';
  }

  // Render Grouped List
  const listContainer = document.getElementById('history-grouped-list');
  listContainer.innerHTML = '';

  if (filtered.length === 0) {
    listContainer.innerHTML = `
      <div class="empty-state">
        <div class="empty-icon">${renderSvgIcon('sparkles', 28)}</div>
        <div class="empty-title">Tidak Ada Catatan</div>
        <div class="empty-msg">Tidak ada transaksi ${typeLabel.toLowerCase()} yang cocok dengan kriteria filter saat ini.</div>
      </div>
    `;
    return;
  }

  // Group by day
  const groups = {};
  filtered.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));

  filtered.forEach((exp) => {
    const d = new Date(exp.timestamp);
    const dateKey = `${d.getFullYear()}-${d.getMonth() + 1}-${d.getDate()}`;
    if (!groups[dateKey]) groups[dateKey] = [];
    groups[dateKey].push(exp);
  });

  Object.keys(groups).forEach((dateKey) => {
    const items = groups[dateKey];
    const firstDate = new Date(items[0].timestamp);
    const dayTotal = items.reduce((acc, c) => acc + c.amount, 0);

    const groupEl = document.createElement('div');
    groupEl.className = 'history-group';

    groupEl.innerHTML = `
      <div class="history-group-header">
        <span>${formatRelativeDate(firstDate)}</span>
        <span class="group-day-total">${prefix}${formatRupiah(dayTotal)}</span>
      </div>
      <div class="expense-list"></div>
    `;

    const subList = groupEl.querySelector('.expense-list');
    items.forEach((exp) => {
      subList.appendChild(createExpenseRowElement(exp));
    });

    listContainer.appendChild(groupEl);
  });
}

function renderCalendarDaysGrid() {
  const grid = document.getElementById('calendar-days-grid');
  grid.innerHTML = '';

  const y = state.historyMonth.getFullYear();
  const m = state.historyMonth.getMonth();

  const firstDayIndex = new Date(y, m, 1).getDay();
  const totalDays = new Date(y, m + 1, 0).getDate();

  const isIncome = state.appSection === 'income';

  // Compute daily totals per date for active section
  const dailyTotals = {};
  state.expenses.forEach((exp) => {
    const match = isIncome ? exp.type === 'income' : exp.type !== 'income';
    if (match) {
      const d = new Date(exp.timestamp);
      if (d.getFullYear() === y && d.getMonth() === m) {
        const dayKey = d.getDate();
        dailyTotals[dayKey] = (dailyTotals[dayKey] || 0) + exp.amount;
      }
    }
  });

  const today = new Date();
  const todayEndOfDay = new Date(today.getFullYear(), today.getMonth(), today.getDate(), 23, 59, 59, 999);

  // Blank slots
  for (let i = 0; i < firstDayIndex; i++) {
    const blank = document.createElement('div');
    grid.appendChild(blank);
  }

  for (let day = 1; day <= totalDays; day++) {
    const cell = document.createElement('div');
    cell.className = 'day-cell';

    const numSpan = document.createElement('span');
    numSpan.className = 'day-num';
    numSpan.textContent = day;
    cell.appendChild(numSpan);

    const cellDate = new Date(y, m, day);
    const isFuture = cellDate.getTime() > todayEndOfDay.getTime();

    const isToday = today.getFullYear() === y && today.getMonth() === m && today.getDate() === day;
    if (isToday) cell.classList.add('today');

    if (state.selectedHistoryDate &&
        state.selectedHistoryDate.getFullYear() === y &&
        state.selectedHistoryDate.getMonth() === m &&
        state.selectedHistoryDate.getDate() === day) {
      cell.classList.add('selected');
    }

    const dayTotal = dailyTotals[day] || 0;
    if (dayTotal > 0) {
      const miniAmt = document.createElement('span');
      miniAmt.className = 'day-mini-amount';
      miniAmt.textContent = formatMiniCalendarAmount(dayTotal);
      cell.appendChild(miniAmt);
    }

    if (isFuture) {
      cell.classList.add('future-day');
      cell.title = 'Hari yang belum tiba';
    } else {
      cell.addEventListener('click', () => {
        triggerHaptic();
        if (state.selectedHistoryDate &&
            state.selectedHistoryDate.getDate() === day &&
            state.selectedHistoryDate.getMonth() === m &&
            state.selectedHistoryDate.getFullYear() === y) {
          state.selectedHistoryDate = null; // deselect
        } else {
          state.selectedHistoryDate = new Date(y, m, day);
        }
        renderHistoryView();
      });
    }

    grid.appendChild(cell);
  }
}

function renderHistoryCategoryChips() {
  const container = document.getElementById('history-category-filters');
  container.innerHTML = '';

  const isIncome = state.appSection === 'income';
  const relevantCats = state.categories.filter((c) => isIncome ? c.type === 'income' : c.type !== 'income');
  const activeClass = isIncome ? 'active-income' : 'active';

  // "Semua" Chip
  const allBtn = document.createElement('button');
  allBtn.className = `chip-btn ${state.historyCategoryFilter === null ? activeClass : ''}`;
  allBtn.textContent = 'Semua';
  allBtn.addEventListener('click', () => {
    triggerHaptic();
    state.historyCategoryFilter = null;
    renderHistoryView();
  });
  container.appendChild(allBtn);

  // Category Chips
  relevantCats.forEach((cat) => {
    const chip = document.createElement('button');
    const isSelected = state.historyCategoryFilter && state.historyCategoryFilter.id === cat.id;
    chip.className = `chip-btn ${isSelected ? activeClass : ''}`;
    chip.innerHTML = `<span class="chip-svg-icon">${getCategoryIcon(cat, 15)}</span> <span>${escapeHtml(cat.name)}</span>`;
    chip.addEventListener('click', () => {
      triggerHaptic();
      state.historyCategoryFilter = isSelected ? null : cat;
      renderHistoryView();
    });
    container.appendChild(chip);
  });
}

// ==========================================================================
// TAB 3: STATS VIEW
// ==========================================================================
function setupStatsTab() {
  document.getElementById('btn-stats-prev').addEventListener('click', () => {
    triggerHaptic();
    state.statsMonth.setMonth(state.statsMonth.getMonth() - 1);
    state.statsSelectedWeekId = null;
    state.statsSelectedDay = null;
    state.shouldAutoScrollDaily = true;
    renderStatsView();
  });

  document.getElementById('btn-stats-next').addEventListener('click', () => {
    triggerHaptic();
    state.statsMonth.setMonth(state.statsMonth.getMonth() + 1);
    state.statsSelectedWeekId = null;
    state.statsSelectedDay = null;
    state.shouldAutoScrollDaily = true;
    renderStatsView();
  });

  const btnWeekly = document.getElementById('btn-trend-weekly');
  const btnDaily = document.getElementById('btn-trend-daily');

  if (btnWeekly && btnDaily) {
    btnWeekly.addEventListener('click', () => {
      triggerHaptic();
      state.statsTrendMode = 'weekly';
      btnWeekly.classList.add('active');
      btnDaily.classList.remove('active');
      renderStatsTrendChart();
    });

    btnDaily.addEventListener('click', () => {
      triggerHaptic();
      state.statsTrendMode = 'daily';
      state.shouldAutoScrollDaily = true;
      btnDaily.classList.add('active');
      btnWeekly.classList.remove('active');
      renderStatsTrendChart();
    });
  }

  const btnOpenBudget = document.getElementById('btn-open-budget-manager');
  if (btnOpenBudget) {
    btnOpenBudget.addEventListener('click', () => {
      triggerHaptic();
      openBudgetManager();
    });
  }
}

function renderStatsView() {
  document.getElementById('stats-month-label').textContent = formatMonthYear(state.statsMonth);

  const y = state.statsMonth.getFullYear();
  const m = state.statsMonth.getMonth();

  const isIncome = state.appSection === 'income';

  // Section titles
  const catTitleEl = document.getElementById('stats-cat-section-title');
  if (catTitleEl) catTitleEl.textContent = isIncome ? 'Kategori Pemasukan' : 'Kategori Pengeluaran';

  const trendTitleEl = document.getElementById('stats-trend-section-title');
  if (trendTitleEl) trendTitleEl.textContent = isIncome ? 'Tren Pemasukan' : 'Tren Pengeluaran';

  // Monthly transactions filtered by section
  const monthlyExpenses = state.expenses.filter((exp) => {
    const d = new Date(exp.timestamp);
    const inMonth = d.getFullYear() === y && d.getMonth() === m;
    const matchType = isIncome ? exp.type === 'income' : exp.type !== 'income';
    return inMonth && matchType;
  });

  const totalExpense = monthlyExpenses.reduce((acc, curr) => acc + curr.amount, 0);

  // Target Anggaran Bulanan Card (Expense Space Only)
  const budgetCard = document.getElementById('stats-budget-card');
  const budgetBody = document.getElementById('stats-budget-body');
  if (budgetCard && budgetBody) {
    if (isIncome) {
      budgetCard.style.display = 'none';
    } else {
      budgetCard.style.display = 'block';
      const monthlyBudget = Number(state.budgets && state.budgets.monthlyTotalBudget) || 0;
      if (monthlyBudget > 0) {
        const ratio = totalExpense / monthlyBudget;
        const pctInt = Math.round(ratio * 100);
        const remaining = monthlyBudget - totalExpense;
        const level = ratio >= 1 ? 'danger' : (ratio >= 0.8 ? 'warning' : 'safe');
        const statusText = ratio >= 1 ? 'Overbudget' : (ratio >= 0.8 ? 'Hampir Penuh' : 'Aman');
        const remText = remaining >= 0
          ? `Sisa Anggaran: ${formatRupiah(remaining)}`
          : `Melebihi batas sebesar ${formatRupiah(-remaining)}`;

        budgetBody.innerHTML = `
          <div class="budget-summary-top">
            <span class="budget-summary-nums">${formatCompactRupiah(totalExpense)} / ${formatRupiah(monthlyBudget)}</span>
            <span class="budget-status-badge ${level}">${statusText} (${pctInt}%)</span>
          </div>
          <div class="budget-progress-track">
            <div class="budget-progress-fill ${level}" style="width: ${Math.min(Math.max(ratio * 100, 0), 100)}%;"></div>
          </div>
          <div class="budget-remaining-text ${remaining < 0 ? 'danger' : ''}">${remText}</div>
        `;
      } else {
        budgetBody.innerHTML = `
          <div class="empty-msg" style="font-size: 12px;">Belum ada target anggaran bulanan. Ketuk <strong>Atur Budget</strong> untuk membatasi pengeluaran.</div>
        `;
      }
    }
  }

  const modeLabel = document.getElementById('stats-active-mode-label');
  if (modeLabel) {
    modeLabel.textContent = isIncome ? 'TOTAL PEMASUKAN BULAN INI' : 'TOTAL PENGELUARAN BULAN INI';
  }

  const prefix = isIncome ? '+ ' : '';
  document.getElementById('stats-monthly-total').textContent = `${prefix}${formatRupiah(totalExpense)}`;
  document.getElementById('donut-center-amount').textContent = `${prefix}${formatCompactRupiah(totalExpense)}`;

  const daysInMonth = new Date(y, m + 1, 0).getDate();
  const avg = totalExpense > 0 ? totalExpense / daysInMonth : 0;
  document.getElementById('stats-average-daily').textContent = `Rata-rata: ${formatCompactRupiah(avg)}/hari`;

  // Aggregate Category Breakdown
  const catMap = {};
  monthlyExpenses.forEach((exp) => {
    const name = exp.categoryName || 'Lainnya';
    const icon = exp.categoryIcon || exp.icon || (exp.categoryEmoji ? EMOJI_TO_ICON_MAP[exp.categoryEmoji] : 'sparkles');
    if (!catMap[name]) catMap[name] = { amount: 0, icon, name, categoryId: exp.categoryId };
    catMap[name].amount += exp.amount;
  });

  const catStats = Object.values(catMap).sort((a, b) => b.amount - a.amount);

  // Render SVG Donut Chart
  renderDonutChart(catStats, totalExpense);

  // Render Category Breakdown List (with optional per-category budget bar for expenses)
  const breakdownList = document.getElementById('stats-category-list');
  breakdownList.innerHTML = '';

  if (catStats.length === 0) {
    const emptyNotice = isIncome ? 'Belum ada pemasukan di bulan ini.' : 'Belum ada pengeluaran di bulan ini.';
    breakdownList.innerHTML = `<div class="empty-msg" style="text-align:center; padding: 20px 0;">${emptyNotice}</div>`;
  } else {
    const catBudgets = (state.budgets && state.budgets.categoryBudgets) || {};
    const expCats = state.categories.filter((c) => c.type !== 'income');

    catStats.forEach((cat, idx) => {
      const color = WARM_PALETTE[idx % WARM_PALETTE.length];
      const pct = totalExpense > 0 ? ((cat.amount / totalExpense) * 100).toFixed(1) : '0';

      const wrap = document.createElement('div');
      wrap.className = 'cat-breakdown-wrap';

      let budgetHtml = '';
      if (!isIncome) {
        const matchedCat = expCats.find((c) => c.name === cat.name);
        const catLimit = Number(
          (matchedCat && catBudgets[matchedCat.id]) ||
          (cat.categoryId && catBudgets[cat.categoryId]) ||
          catBudgets[cat.name] ||
          0
        );
        if (catLimit > 0) {
          const catRatio = cat.amount / catLimit;
          const catPct = Math.round(catRatio * 100);
          const catLevel = catRatio >= 1 ? 'danger' : (catRatio >= 0.8 ? 'warning' : 'safe');
          budgetHtml = `
            <div class="cat-budget-bar-wrap">
              <div class="budget-progress-track mini">
                <div class="budget-progress-fill ${catLevel}" style="width: ${Math.min(Math.max(catRatio * 100, 0), 100)}%;"></div>
              </div>
              <span class="cat-budget-meta ${catLevel}">${formatCompactRupiah(cat.amount)}/${formatCompactRupiah(catLimit)} (${catPct}%)</span>
            </div>
          `;
        }
      }

      wrap.innerHTML = `
        <div class="cat-breakdown-row">
          <span class="cat-color-dot" style="background:${color}"></span>
          <span class="chip-svg-icon" style="margin-right:6px; color:${color};">${getCategoryIcon(cat, 16)}</span>
          <span class="cat-label">${escapeHtml(cat.name)}</span>
          <span class="cat-percent">${pct}%</span>
          <span class="cat-sum">${prefix}${formatRupiah(cat.amount)}</span>
        </div>
        ${budgetHtml}
      `;
      breakdownList.appendChild(wrap);
    });
  }

  // Render Interactive Weekly / Daily Bars
  renderStatsTrendChart();
}

function renderDonutChart(catStats, total) {
  const svg = document.getElementById('donut-svg');
  svg.innerHTML = '';

  const cx = 100, cy = 100, r = 70;
  const strokeWidth = 24;
  const circumference = 2 * Math.PI * r;

  // Background ring
  const bgCircle = document.createElementNS('http://www.w3.org/2000/svg', 'circle');
  bgCircle.setAttribute('cx', cx);
  bgCircle.setAttribute('cy', cy);
  bgCircle.setAttribute('r', r);
  bgCircle.setAttribute('fill', 'none');
  bgCircle.setAttribute('stroke', '#E8E0D8');
  bgCircle.setAttribute('stroke-width', strokeWidth);
  bgCircle.setAttribute('opacity', '0.4');
  svg.appendChild(bgCircle);

  if (total <= 0 || catStats.length === 0) return;

  let currentOffset = 0;

  catStats.forEach((cat, idx) => {
    const color = WARM_PALETTE[idx % WARM_PALETTE.length];
    const portion = cat.amount / total;
    const strokeDash = portion * circumference;

    const segment = document.createElementNS('http://www.w3.org/2000/svg', 'circle');
    segment.setAttribute('cx', cx);
    segment.setAttribute('cy', cy);
    segment.setAttribute('r', r);
    segment.setAttribute('fill', 'none');
    segment.setAttribute('stroke', color);
    segment.setAttribute('stroke-width', strokeWidth);
    segment.setAttribute('stroke-dasharray', `${strokeDash} ${circumference - strokeDash}`);
    segment.setAttribute('stroke-dashoffset', -currentOffset);
    segment.setAttribute('transform', `rotate(-90 ${cx} ${cy})`);

    svg.appendChild(segment);
    currentOffset += strokeDash;
  });
}

function renderTrendBreakdown(matchingExpenses, title) {
  const container = document.getElementById('trend-breakdown-container');
  const titleEl = document.getElementById('trend-breakdown-title');
  const badgeEl = document.getElementById('trend-breakdown-badge');
  const listEl = document.getElementById('trend-breakdown-list');

  if (!container || !listEl) return;

  container.style.display = 'block';
  if (titleEl) titleEl.textContent = title;
  if (badgeEl) badgeEl.textContent = `${matchingExpenses.length} Transaksi`;

  listEl.innerHTML = '';
  if (matchingExpenses.length === 0) {
    const isIncome = state.appSection === 'income';
    const emptyNotice = isIncome ? 'Tidak ada catatan pemasukan pada periode ini.' : 'Tidak ada catatan pengeluaran pada periode ini.';
    listEl.innerHTML = `<div class="trend-breakdown-empty">${emptyNotice}</div>`;
    return;
  }

  // Sort by timestamp descending
  const sorted = [...matchingExpenses].sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
  sorted.forEach((exp) => {
    const row = createExpenseRowElement(exp);
    listEl.appendChild(row);
  });
}

function renderStatsTrendChart() {
  const container = document.getElementById('daily-bar-chart');
  const tooltipDate = document.getElementById('trend-tooltip-date');
  const tooltipAmount = document.getElementById('trend-tooltip-amount');
  if (!container) return;

  container.innerHTML = '';
  const isWeekly = state.statsTrendMode === 'weekly';
  container.className = `bars-container ${isWeekly ? 'mode-weekly' : 'mode-daily'}`;

  const y = state.statsMonth.getFullYear();
  const m = state.statsMonth.getMonth();
  const daysInMonth = new Date(y, m + 1, 0).getDate();

  const isIncome = state.appSection === 'income';
  const monthlyExpenses = state.expenses.filter((exp) => {
    const d = new Date(exp.timestamp);
    const inMonth = d.getFullYear() === y && d.getMonth() === m;
    const matchType = isIncome ? exp.type === 'income' : exp.type !== 'income';
    return inMonth && matchType;
  });

  const monthNames = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
  const dayNamesShort = ['Min', 'Sen', 'Sel', 'Rab', 'Kam', 'Jum', 'Sab'];
  const monthName = monthNames[m];

  const today = new Date();
  const isCurrentMonth = today.getFullYear() === y && today.getMonth() === m;
  const currentDay = today.getDate();

  if (isWeekly) {
    // Generate Weeks: W1 (1-7), W2 (8-14), W3 (15-21), W4 (22-28), W5 (29-end if > 28)
    const weeks = [
      { id: 'W1', label: 'W1', start: 1, end: 7, sum: 0, count: 0 },
      { id: 'W2', label: 'W2', start: 8, end: 14, sum: 0, count: 0 },
      { id: 'W3', label: 'W3', start: 15, end: 21, sum: 0, count: 0 },
      { id: 'W4', label: 'W4', start: 22, end: 28, sum: 0, count: 0 }
    ];
    if (daysInMonth > 28) {
      weeks.push({ id: 'W5', label: 'W5', start: 29, end: daysInMonth, sum: 0, count: 0 });
    }

    monthlyExpenses.forEach((exp) => {
      const day = new Date(exp.timestamp).getDate();
      for (const w of weeks) {
        if (day >= w.start && day <= w.end) {
          w.sum += exp.amount;
          w.count += 1;
          break;
        }
      }
    });

    const maxVal = Math.max(...weeks.map((w) => w.sum), 1);

    // Determine active week
    let activeWeek = null;
    if (state.statsSelectedWeekId) {
      activeWeek = weeks.find((w) => w.id === state.statsSelectedWeekId);
    }
    if (!activeWeek) {
      const defaultIndex = isCurrentMonth
        ? weeks.findIndex((w) => currentDay >= w.start && currentDay <= w.end)
        : (weeks.findIndex((w) => w.sum > 0) !== -1 ? weeks.findIndex((w) => w.sum > 0) : 0);
      activeWeek = weeks[defaultIndex !== -1 ? defaultIndex : 0] || weeks[0];
      state.statsSelectedWeekId = activeWeek.id;
    }

    weeks.forEach((w) => {
      const isSelected = w.id === state.statsSelectedWeekId;
      const pct = w.sum > 0 ? Math.max((w.sum / maxVal) * 100, 6) : 3;
      const col = document.createElement('div');
      col.className = `bar-col ${isSelected ? 'selected' : ''}`;

      const microAmount = w.sum > 0 ? formatCompactRupiah(w.sum) : 'Rp 0';

      col.innerHTML = `
        <span class="bar-val-micro">${microAmount}</span>
        <div class="bar-track">
          <div class="bar-fill" style="height:${pct}%; ${w.sum > 0 ? '' : 'background:#E8E0D8; opacity:0.35;'}"></div>
        </div>
        <span class="bar-label">${w.label}</span>
        <span class="bar-sublabel">${w.start}-${w.end}</span>
      `;

      col.addEventListener('click', () => {
        triggerHaptic();
        state.statsSelectedWeekId = w.id;
        container.querySelectorAll('.bar-col').forEach((c) => c.classList.remove('selected'));
        col.classList.add('selected');
        const titleStr = `Minggu ${w.label} (${w.start} - ${w.end} ${monthName})`;
        if (tooltipDate) {
          tooltipDate.textContent = titleStr;
        }
        if (tooltipAmount) {
          tooltipAmount.textContent = `${formatRupiah(w.sum)} (${w.count} transaksi)`;
        }

        const matching = monthlyExpenses.filter((exp) => {
          const day = new Date(exp.timestamp).getDate();
          return day >= w.start && day <= w.end;
        });
        renderTrendBreakdown(matching, titleStr);
      });

      container.appendChild(col);
    });

    // Populate tooltip and breakdown for currently selected week
    if (activeWeek) {
      const titleStr = `Minggu ${activeWeek.label} (${activeWeek.start} - ${activeWeek.end} ${monthName})`;
      if (tooltipDate) tooltipDate.textContent = titleStr;
      if (tooltipAmount) tooltipAmount.textContent = `${formatRupiah(activeWeek.sum)} (${activeWeek.count} transaksi)`;
      const matching = monthlyExpenses.filter((exp) => {
        const day = new Date(exp.timestamp).getDate();
        return day >= activeWeek.start && day <= activeWeek.end;
      });
      renderTrendBreakdown(matching, titleStr);
    }
  } else {
    // Daily Mode: Days 1 to daysInMonth in horizontal scrollable container
    const dailyData = [];
    for (let d = 1; d <= daysInMonth; d++) {
      dailyData.push({ day: d, sum: 0, count: 0 });
    }

    monthlyExpenses.forEach((exp) => {
      const d = new Date(exp.timestamp).getDate();
      if (d >= 1 && d <= daysInMonth) {
        dailyData[d - 1].sum += exp.amount;
        dailyData[d - 1].count += 1;
      }
    });

    const maxVal = Math.max(...dailyData.map((d) => d.sum), 1);
    let todayElement = null;
    let selectedCol = null;

    // Determine active day
    let activeDay = state.statsSelectedDay;
    if (!activeDay || activeDay < 1 || activeDay > daysInMonth) {
      activeDay = isCurrentMonth ? currentDay : (dailyData.find((d) => d.sum > 0)?.day || 1);
      state.statsSelectedDay = activeDay;
    }

    dailyData.forEach((d) => {
      const isToday = isCurrentMonth && d.day === currentDay;
      const isSelected = d.day === activeDay;
      const dateObj = new Date(y, m, d.day);
      const dayName = dayNamesShort[dateObj.getDay()];

      const pct = d.sum > 0 ? Math.max((d.sum / maxVal) * 100, 6) : 3;
      const col = document.createElement('div');
      col.className = `bar-col ${isToday ? 'is-today' : ''} ${isSelected ? 'selected' : ''}`;

      const microAmount = d.sum > 0 ? formatCompactRupiah(d.sum) : '';

      col.innerHTML = `
        <span class="bar-val-micro">${microAmount}</span>
        <div class="bar-track">
          <div class="bar-fill" style="height:${pct}%; ${d.sum > 0 ? '' : 'background:#E8E0D8; opacity:0.35;'}"></div>
        </div>
        <span class="bar-label">${d.day}</span>
        <span class="bar-sublabel">${dayName}</span>
      `;

      if (isToday) todayElement = col;
      if (isSelected) selectedCol = col;

      col.addEventListener('click', () => {
        triggerHaptic();
        state.statsSelectedDay = d.day;
        container.querySelectorAll('.bar-col').forEach((c) => c.classList.remove('selected'));
        col.classList.add('selected');
        const titleStr = `${dayName}, ${d.day} ${monthName} ${y}${isToday ? ' (Hari Ini)' : ''}`;
        if (tooltipDate) {
          tooltipDate.textContent = titleStr;
        }
        if (tooltipAmount) {
          tooltipAmount.textContent = `${formatRupiah(d.sum)}${d.count > 0 ? ` (${d.count} transaksi)` : ' (Nihil)'}`;
        }

        const matching = monthlyExpenses.filter((exp) => {
          return new Date(exp.timestamp).getDate() === d.day;
        });
        renderTrendBreakdown(matching, titleStr);
      });

      container.appendChild(col);
    });

    // Populate tooltip & breakdown for active day immediately
    const dObj = dailyData[activeDay - 1];
    if (dObj) {
      const dateObj = new Date(y, m, dObj.day);
      const dayName = dayNamesShort[dateObj.getDay()];
      const isToday = isCurrentMonth && dObj.day === currentDay;
      const titleStr = `${dayName}, ${dObj.day} ${monthName} ${y}${isToday ? ' (Hari Ini)' : ''}`;
      if (tooltipDate) tooltipDate.textContent = titleStr;
      if (tooltipAmount) tooltipAmount.textContent = `${formatRupiah(dObj.sum)}${dObj.count > 0 ? ` (${dObj.count} transaksi)` : ' (Nihil)'}`;
      const matching = monthlyExpenses.filter((exp) => new Date(exp.timestamp).getDate() === dObj.day);
      renderTrendBreakdown(matching, titleStr);
    }

    // Auto-scroll ONLY when requested (e.g. user switched month, tab, or mode)
    if (state.shouldAutoScrollDaily) {
      state.shouldAutoScrollDaily = false;
      const scrollTarget = selectedCol || todayElement;
      if (scrollTarget) {
        setTimeout(() => {
          scrollTarget.scrollIntoView({ behavior: 'smooth', block: 'nearest', inline: 'center' });
        }, 100);
      }
    }
  }
}

// ==========================================================================
// CRYPTO, AUTH GATE, APP LOCK & ACCOUNT MANAGEMENT (ALMI 2.0)
// ==========================================================================
async function sha256Hex(text) {
  const enc = new TextEncoder().encode(text);
  const buf = await crypto.subtle.digest('SHA-256', enc);
  return Array.from(new Uint8Array(buf))
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('');
}

const DIALOG_SVG_ICONS = {
  warning: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path><line x1="12" y1="9" x2="12" y2="13"></line><line x1="12" y1="17" x2="12.01" y2="17"></line></svg>',
  trash: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"></polyline><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path><line x1="10" y1="11" x2="10" y2="17"></line><line x1="14" y1="11" x2="14" y2="17"></line></svg>',
  edit: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 20h9"></path><path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"></path></svg>',
  check: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path><polyline points="22 4 12 14.01 9 11.01"></polyline></svg>',
  income: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><line x1="12" y1="19" x2="12" y2="5"></line><polyline points="5 12 12 5 19 12"></polyline></svg>',
  logout: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path><polyline points="16 17 21 12 16 7"></polyline><line x1="21" y1="12" x2="9" y2="12"></line></svg>',
  shield: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path></svg>'
};

function resolveDialogIconKey(icon) {
  if (DIALOG_SVG_ICONS[icon]) return icon;
  if (icon === '🗑️') return 'trash';
  if (icon === '✏️') return 'edit';
  if (icon === '💚') return 'income';
  if (icon === '📝') return 'check';
  return 'warning';
}

// ==========================================================================
// REUSABLE CONFIRMATION MODAL (Vector Icons Only)
// ==========================================================================
let activeConfirmCallback = null;

function showConfirmModal({ icon = 'warning', title = 'Konfirmasi', message, confirmText = 'Lanjutkan', isDanger = false, isIncome = false, isNeutral = false, onConfirm }) {
  const modal = document.getElementById('modal-confirm-dialog');
  if (!modal) {
    if (confirm(message)) {
      if (typeof onConfirm === 'function') onConfirm();
    }
    return;
  }
  const iconEl = document.getElementById('confirm-dialog-icon');
  const key = resolveDialogIconKey(icon);
  iconEl.innerHTML = DIALOG_SVG_ICONS[key] || DIALOG_SVG_ICONS.warning;
  iconEl.classList.toggle('danger', Boolean(isDanger));
  iconEl.classList.toggle('income', Boolean(isIncome && !isDanger));
  iconEl.classList.toggle('neutral', Boolean(isNeutral && !isDanger && !isIncome));

  document.getElementById('confirm-dialog-title').textContent = title;
  document.getElementById('confirm-dialog-message').textContent = message;
  const proceedBtn = document.getElementById('btn-confirm-proceed');
  proceedBtn.textContent = confirmText;
  proceedBtn.classList.toggle('danger', Boolean(isDanger));
  proceedBtn.classList.toggle('income', Boolean(isIncome && !isDanger));
  proceedBtn.classList.toggle('neutral', Boolean(isNeutral && !isDanger && !isIncome));
  activeConfirmCallback = onConfirm;
  modal.classList.add('open');
}

function setupConfirmModal() {
  const modal = document.getElementById('modal-confirm-dialog');
  if (!modal) return;
  const cancelBtn = document.getElementById('btn-confirm-cancel');
  const proceedBtn = document.getElementById('btn-confirm-proceed');

  cancelBtn.addEventListener('click', () => {
    modal.classList.remove('open');
    activeConfirmCallback = null;
  });

  proceedBtn.addEventListener('click', () => {
    modal.classList.remove('open');
    if (typeof activeConfirmCallback === 'function') {
      const cb = activeConfirmCallback;
      activeConfirmCallback = null;
      cb();
    }
  });

  modal.addEventListener('click', (e) => {
    if (e.target === modal) {
      modal.classList.remove('open');
      activeConfirmCallback = null;
    }
  });
}

// ==========================================================================
// MANDATORY AUTH GATE (Progressive Disclosure)
// ==========================================================================
let authEmailMode = 'login'; // 'login' | 'register' | 'forgot' | 'verify' | 'recovery'
let pendingVerifyEmail = '';

function showAuthGate(initialStage = 'welcome') {
  state.user = null;
  state.profile = null;
  const appEl = document.getElementById('app');
  const gateEl = document.getElementById('auth-gate-view');
  const lockEl = document.getElementById('app-lock-overlay');
  if (lockEl) lockEl.classList.add('hidden');
  if (appEl) appEl.classList.add('hidden');
  if (gateEl) gateEl.classList.remove('hidden');

  const notice = document.getElementById('auth-config-notice');
  if (notice) {
    notice.style.display = (window.AlmiCloud && !window.AlmiCloud.isReady()) ? 'block' : 'none';
  }

  if (initialStage === 'welcome') {
    setAuthStage('welcome');
  } else {
    setAuthStage('email', initialStage);
  }
}

function setAuthStage(stage, subMode = 'login') {
  const welcomeEl = document.getElementById('auth-stage-welcome');
  const emailEl = document.getElementById('auth-stage-email');
  if (!welcomeEl || !emailEl) return;

  if (stage === 'welcome') {
    welcomeEl.style.display = 'block';
    emailEl.style.display = 'none';
  } else {
    welcomeEl.style.display = 'none';
    emailEl.style.display = 'block';
    setAuthEmailMode(subMode);
  }
}

function setAuthEmailMode(mode) {
  authEmailMode = mode;
  const tabsWrap = document.getElementById('auth-email-mode-tabs');
  const tabLogin = document.getElementById('btn-auth-tab-login');
  const tabReg = document.getElementById('btn-auth-tab-register');
  const heading = document.getElementById('auth-form-heading');
  const sub = document.getElementById('auth-form-sub');
  const form = document.getElementById('auth-email-form');
  const verifyPanel = document.getElementById('auth-verify-panel');
  const nameWrap = document.getElementById('auth-field-name-wrap');
  const emailInput = document.getElementById('auth-input-email');
  const emailGroup = emailInput ? emailInput.closest('.auth-field-group') : null;
  const passWrap = document.getElementById('auth-field-password-wrap');
  const confirmWrap = document.getElementById('auth-field-confirm-wrap');
  const submitBtn = document.getElementById('btn-auth-email-submit');
  const forgotRow = document.getElementById('auth-forgot-row');
  const errEl = document.getElementById('auth-gate-error');
  const infoEl = document.getElementById('auth-gate-info');

  if (errEl) { errEl.style.display = 'none'; errEl.textContent = ''; }
  if (infoEl) { infoEl.style.display = 'none'; infoEl.textContent = ''; }

  const isLoginOrReg = mode === 'login' || mode === 'register';
  if (tabsWrap) tabsWrap.style.display = isLoginOrReg ? 'grid' : 'none';
  if (tabLogin) {
    tabLogin.classList.toggle('active', mode === 'login');
    tabLogin.setAttribute('aria-selected', mode === 'login' ? 'true' : 'false');
  }
  if (tabReg) {
    tabReg.classList.toggle('active', mode === 'register');
    tabReg.setAttribute('aria-selected', mode === 'register' ? 'true' : 'false');
  }

  if (mode === 'verify') {
    if (form) form.style.display = 'none';
    if (verifyPanel) verifyPanel.style.display = 'flex';
    if (heading) heading.textContent = 'Cek kotak masukmu';
    if (sub) sub.textContent = 'Verifikasi email dibutuhkan sebelum masuk.';
    const verifyEmailEl = document.getElementById('auth-verify-email');
    if (verifyEmailEl) verifyEmailEl.textContent = pendingVerifyEmail || emailInput?.value || '';
    return;
  }

  if (form) form.style.display = 'flex';
  if (verifyPanel) verifyPanel.style.display = 'none';

  if (mode === 'login') {
    if (heading) heading.textContent = 'Masuk ke akun Almi';
    if (sub) sub.textContent = 'Gunakan email dan sandi akunmu.';
    if (nameWrap) nameWrap.style.display = 'none';
    if (emailGroup) emailGroup.style.display = 'flex';
    if (passWrap) passWrap.style.display = 'flex';
    const passInp = document.getElementById('auth-input-password');
    if (passInp) passInp.placeholder = 'Masukkan sandi akunmu';
    if (confirmWrap) confirmWrap.style.display = 'none';
    if (forgotRow) forgotRow.style.display = 'flex';
    if (submitBtn) submitBtn.textContent = 'Masuk';
  } else if (mode === 'register') {
    if (heading) heading.textContent = 'Buat akun Almi baru';
    if (sub) sub.textContent = 'Catatan keuanganmu tersimpan privat dan tersinkron otomatis.';
    if (nameWrap) nameWrap.style.display = 'flex';
    if (emailGroup) emailGroup.style.display = 'flex';
    if (passWrap) passWrap.style.display = 'flex';
    const passInp = document.getElementById('auth-input-password');
    if (passInp) passInp.placeholder = 'Minimal 8 karakter';
    if (confirmWrap) confirmWrap.style.display = 'flex';
    if (forgotRow) forgotRow.style.display = 'none';
    if (submitBtn) submitBtn.textContent = 'Daftar Sekarang';
  } else if (mode === 'forgot') {
    if (heading) heading.textContent = 'Atur ulang sandi';
    if (sub) sub.textContent = 'Kami akan mengirim tautan reset sandi ke email akunmu.';
    if (nameWrap) nameWrap.style.display = 'none';
    if (emailGroup) emailGroup.style.display = 'flex';
    if (passWrap) passWrap.style.display = 'none';
    if (confirmWrap) confirmWrap.style.display = 'none';
    if (forgotRow) forgotRow.style.display = 'none';
    if (submitBtn) submitBtn.textContent = 'Kirim Tautan Reset';
  } else if (mode === 'recovery') {
    if (heading) heading.textContent = 'Tentukan sandi baru';
    if (sub) sub.textContent = 'Buat sandi baru minimal 8 karakter untuk akun Almi milikmu.';
    if (nameWrap) nameWrap.style.display = 'none';
    if (emailGroup) emailGroup.style.display = 'none';
    if (passWrap) passWrap.style.display = 'flex';
    const passInp = document.getElementById('auth-input-password');
    if (passInp) passInp.placeholder = 'Minimal 8 karakter';
    if (confirmWrap) confirmWrap.style.display = 'flex';
    if (forgotRow) forgotRow.style.display = 'none';
    if (submitBtn) submitBtn.textContent = 'Simpan Sandi Baru';
  }
}

function showAuthGateMessage(kind, text) {
  const errEl = document.getElementById('auth-gate-error');
  const infoEl = document.getElementById('auth-gate-info');
  if (errEl) errEl.style.display = 'none';
  if (infoEl) infoEl.style.display = 'none';
  const target = kind === 'error' ? errEl : infoEl;
  if (target) {
    target.textContent = text;
    target.style.display = 'block';
  }
}

function setupAuthGate() {
  const btnGoogle = document.getElementById('btn-auth-google');
  const btnOpenEmail = document.getElementById('btn-auth-open-email');
  const btnBack = document.getElementById('btn-auth-back-welcome');
  const btnTabLogin = document.getElementById('btn-auth-tab-login');
  const btnTabReg = document.getElementById('btn-auth-tab-register');
  const btnForgot = document.getElementById('btn-auth-forgot');
  const btnSwitchReg = document.getElementById('btn-auth-switch-register');
  const btnTogglePass = document.getElementById('btn-toggle-auth-pass');
  const form = document.getElementById('auth-email-form');
  const btnResend = document.getElementById('btn-auth-resend-verify');
  const btnGotoLogin = document.getElementById('btn-auth-goto-login');

  if (btnOpenEmail) {
    btnOpenEmail.addEventListener('click', () => {
      triggerHaptic();
      setAuthStage('email', 'login');
    });
  }

  if (btnBack) {
    btnBack.addEventListener('click', () => {
      triggerHaptic();
      if (authEmailMode === 'forgot' || authEmailMode === 'verify') {
        setAuthEmailMode('login');
      } else {
        setAuthStage('welcome');
      }
    });
  }

  if (btnTabLogin) {
    btnTabLogin.addEventListener('click', () => {
      triggerHaptic();
      setAuthEmailMode('login');
    });
  }

  if (btnTabReg) {
    btnTabReg.addEventListener('click', () => {
      triggerHaptic();
      setAuthEmailMode('register');
    });
  }

  if (btnForgot) {
    btnForgot.addEventListener('click', () => {
      triggerHaptic();
      setAuthEmailMode('forgot');
    });
  }

  if (btnSwitchReg) {
    btnSwitchReg.addEventListener('click', () => {
      triggerHaptic();
      setAuthEmailMode('register');
    });
  }

  if (btnTogglePass) {
    btnTogglePass.addEventListener('click', () => {
      const inp = document.getElementById('auth-input-password');
      if (!inp) return;
      inp.type = inp.type === 'password' ? 'text' : 'password';
    });
  }

  if (btnGoogle) {
    btnGoogle.addEventListener('click', async () => {
      triggerHaptic();
      btnGoogle.disabled = true;
      try {
        const res = await window.AlmiCloud.signInWithGoogle();
        if (res?.session) {
          await enterAuthenticatedApp(res.session);
        }
      } catch (err) {
        showToast({ type: 'error', title: 'Login Google Gagal', message: err?.message || 'Silakan coba kembali.' });
      } finally {
        btnGoogle.disabled = false;
      }
    });
  }

  if (btnResend) {
    btnResend.addEventListener('click', async () => {
      triggerHaptic();
      btnResend.disabled = true;
      try {
        await window.AlmiCloud.resendConfirmation(pendingVerifyEmail);
        showToast({ type: 'success', title: 'Email Terkirim', message: 'Cek kotak masuk atau folder spam.' });
      } catch (err) {
        showToast({ type: 'error', title: 'Gagal Mengirim', message: err?.message || 'Coba beberapa saat lagi.' });
      } finally {
        btnResend.disabled = false;
      }
    });
  }

  if (btnGotoLogin) {
    btnGotoLogin.addEventListener('click', () => {
      triggerHaptic();
      setAuthEmailMode('login');
    });
  }

  if (form) {
    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      triggerHaptic();
      const submitBtn = document.getElementById('btn-auth-email-submit');
      const nameVal = (document.getElementById('auth-input-name')?.value || '').trim();
      const emailVal = (document.getElementById('auth-input-email')?.value || '').trim();
      const passVal = document.getElementById('auth-input-password')?.value || '';
      const confirmVal = document.getElementById('auth-input-confirm')?.value || '';

      if (authEmailMode === 'login') {
        if (!emailVal || !emailVal.includes('@')) return showAuthGateMessage('error', 'Masukkan alamat email yang valid.');
        if (!passVal) return showAuthGateMessage('error', 'Masukkan sandi akunmu.');
        submitBtn.disabled = true;
        try {
          const { session } = await window.AlmiCloud.signInWithPassword({ email: emailVal, password: passVal });
          await enterAuthenticatedApp(session);
        } catch (err) {
          const msg = err?.message || 'Gagal masuk.';
          const withHint = msg.includes('tidak cocok') ? `${msg} Pengguna baru? Ketuk "Buat Akun" di atas.` : msg;
          showAuthGateMessage('error', withHint);
        } finally {
          submitBtn.disabled = false;
        }
      } else if (authEmailMode === 'register') {
        if (!emailVal || !emailVal.includes('@')) return showAuthGateMessage('error', 'Masukkan alamat email yang valid.');
        if (passVal.length < 8) return showAuthGateMessage('error', 'Sandi minimal 8 karakter.');
        if (passVal !== confirmVal) return showAuthGateMessage('error', 'Konfirmasi sandi tidak cocok.');
        submitBtn.disabled = true;
        try {
          const res = await window.AlmiCloud.signUp({ email: emailVal, password: passVal, displayName: nameVal });
          if (res.needsEmailVerification) {
            pendingVerifyEmail = emailVal;
            setAuthEmailMode('verify');
          } else if (res.session) {
            await enterAuthenticatedApp(res.session);
          }
        } catch (err) {
          showAuthGateMessage('error', err?.message || 'Gagal mendaftarkan akun.');
        } finally {
          submitBtn.disabled = false;
        }
      } else if (authEmailMode === 'forgot') {
        if (!emailVal || !emailVal.includes('@')) return showAuthGateMessage('error', 'Masukkan alamat email akunmu.');
        submitBtn.disabled = true;
        try {
          await window.AlmiCloud.sendPasswordReset(emailVal);
          showAuthGateMessage('info', 'Tautan atur ulang sandi sudah dikirim ke emailmu.');
        } catch (err) {
          showAuthGateMessage('error', err?.message || 'Gagal mengirim tautan reset.');
        } finally {
          submitBtn.disabled = false;
        }
      } else if (authEmailMode === 'recovery') {
        if (passVal.length < 8) return showAuthGateMessage('error', 'Sandi baru minimal 8 karakter.');
        if (passVal !== confirmVal) return showAuthGateMessage('error', 'Konfirmasi sandi tidak cocok.');
        submitBtn.disabled = true;
        try {
          await window.AlmiCloud.updatePassword(passVal);
          showToast({ type: 'success', title: 'Sandi Diperbarui', message: 'Kamu kini masuk dengan sandi baru.' });
          const sess = window.AlmiCloud.getSession();
          if (sess) await enterAuthenticatedApp(sess);
          else setAuthEmailMode('login');
        } catch (err) {
          showAuthGateMessage('error', err?.message || 'Gagal memperbarui sandi.');
        } finally {
          submitBtn.disabled = false;
        }
      }
    });
  }
}

async function enterAuthenticatedApp(session, { triggerColdStartLock = false } = {}) {
  state.user = session.user;
  state.profile = {
    id: session.user.id,
    email: session.user.email,
    display_name: session.user.display_name || (session.user.email ? session.user.email.split('@')[0] : 'Pengguna'),
    avatar_url: session.user.avatar_url || null,
    auth_provider: session.user.provider || 'email',
    is_admin: false
  };

  const gateEl = document.getElementById('auth-gate-view');
  const appEl = document.getElementById('app');
  if (gateEl) gateEl.classList.add('hidden');
  if (appEl) appEl.classList.remove('hidden');

  renderAccountIdentity();
  navigateToTab(state.currentTab || 'tab-today');

  if (triggerColdStartLock && hasAppLockEnabled()) {
    openAppLockOverlay('unlock');
  }

  await loadDataForUser(session.user.id);
}

async function handleForcedRemoteLogout() {
  if (window.AlmiCloud) window.AlmiCloud.saveSession(null);
  await wipeAllLocalFinancialData({ clearAppLock: true });
  showAuthGate('welcome');
  showToast({
    type: 'error',
    title: 'Sesi Perangkat Dicabut',
    message: 'Akses perangkat ini telah dikeluarkan dari perangkat lain. Silakan masuk kembali.'
  });
}

function getProfileInitials(nameOrEmail) {
  const clean = String(nameOrEmail || 'A').trim();
  return (clean[0] || 'A').toUpperCase();
}

function renderAvatarElement(el, avatarUrl, displayName) {
  if (!el) return;
  if (avatarUrl) {
    el.innerHTML = `<img src="${escapeHtml(avatarUrl)}" alt="${escapeHtml(displayName || 'Profil')}" class="avatar-img">`;
  } else {
    el.textContent = getProfileInitials(displayName);
  }
}

function renderAccountIdentity() {
  const p = state.profile || state.user;
  const name = p?.display_name || (p?.email ? p.email.split('@')[0] : 'Pengguna');
  const email = p?.email || '-';
  const avatarUrl = p?.avatar_url || null;
  const provider = p?.auth_provider || state.user?.provider || 'email';

  renderAvatarElement(document.getElementById('header-avatar-visual'), avatarUrl, name);
  renderAvatarElement(document.getElementById('settings-avatar-visual'), avatarUrl, name);

  const nameEl = document.getElementById('settings-profile-name');
  if (nameEl) nameEl.textContent = name;

  const emailEl = document.getElementById('settings-profile-email');
  if (emailEl) emailEl.textContent = email;

  const badgeEl = document.getElementById('settings-provider-badge');
  if (badgeEl) {
    const provLabel = provider === 'google' ? 'Google' : 'Email';
    const isMock = window.AlmiCloud && window.AlmiCloud.getMode() === 'mock';
    badgeEl.textContent = isMock ? `${provLabel} · Uji Lokal` : provLabel;
  }

  // Hide Change Password for Google-only users
  const pwRow = document.getElementById('row-change-password');
  const pwDiv = document.getElementById('row-change-password-divider');
  const canChangePw = provider !== 'google';
  if (pwRow) pwRow.style.display = canChangePw ? 'flex' : 'none';
  if (pwDiv) pwDiv.style.display = canChangePw ? 'block' : 'none';

  // Admin stats entry — strictly visible only when profile.is_admin === true
  const adminGroup = document.getElementById('settings-group-admin');
  if (adminGroup) {
    adminGroup.style.display = Boolean(state.profile?.is_admin) ? 'block' : 'none';
  }

  // App lock & devices subtitle
  const lockStatusEl = document.getElementById('settings-applock-status');
  if (lockStatusEl) {
    lockStatusEl.textContent = hasAppLockEnabled() ? (isBioLockEnabled() ? 'PIN & Biometrik' : 'PIN Aktif') : 'Nonaktif';
  }
  const devCountEl = document.getElementById('settings-devices-count');
  if (devCountEl) {
    devCountEl.textContent = `${state.deviceSessionsCount || 1} aktif`;
  }
}

// ==========================================================================
// OPTIONAL APP LOCK (4-Digit PIN + Native Biometrics)
// ==========================================================================
let appLockMode = 'unlock';
let appLockBuffer = '';
let appLockTempFirstPin = '';
let appLockOnSuccess = null;
let nativeBioAvailable = false;

function hasAppLockEnabled() {
  try { return Boolean(localStorage.getItem(APPLOCK_PIN_KEY)); } catch (_) { return false; }
}

function isBioLockEnabled() {
  try { return localStorage.getItem(APPLOCK_BIO_KEY) === '1'; } catch (_) { return false; }
}

function syncNativePrivacyShield() {
  try {
    if (isNativeCapacitor() && window.Capacitor?.Plugins?.AppLock?.setPrivacyShield) {
      window.Capacitor.Plugins.AppLock.setPrivacyShield({ enabled: hasAppLockEnabled() }).catch(() => {});
    }
  } catch (_) {}
}

function updateAppLockDots() {
  const dots = document.querySelectorAll('#app-lock-dots .pin-dot');
  dots.forEach((dot, idx) => {
    dot.classList.toggle('filled', idx < appLockBuffer.length);
  });
}

function openAppLockOverlay(mode, onSuccess = null) {
  appLockMode = mode;
  appLockBuffer = '';
  appLockTempFirstPin = '';
  appLockOnSuccess = onSuccess;

  const overlay = document.getElementById('app-lock-overlay');
  const titleEl = document.getElementById('app-lock-title');
  const subEl = document.getElementById('app-lock-subtitle');
  const errEl = document.getElementById('app-lock-error');
  const cancelBtn = document.getElementById('btn-lock-cancel');
  const bioBtn = document.getElementById('btn-pin-biometric');
  if (!overlay) return;

  if (errEl) { errEl.style.display = 'none'; errEl.textContent = ''; }

  if (mode === 'unlock') {
    state.isAppLocked = true;
    titleEl.textContent = 'Buka Kunci Almi';
    subEl.textContent = 'Masukkan PIN 4 digit untuk melanjutkan.';
    if (cancelBtn) cancelBtn.style.display = 'none';
    if (bioBtn) bioBtn.style.visibility = (nativeBioAvailable && isBioLockEnabled()) ? 'visible' : 'hidden';
  } else if (mode === 'setup-first') {
    titleEl.textContent = 'Buat PIN 4 Digit';
    subEl.textContent = 'Pilih 4 angka yang mudah kamu ingat.';
    if (cancelBtn) cancelBtn.style.display = 'inline-block';
    if (bioBtn) bioBtn.style.visibility = 'hidden';
  } else if (mode === 'change-verify') {
    titleEl.textContent = 'Verifikasi PIN Lama';
    subEl.textContent = 'Masukkan PIN saat ini sebelum mengganti.';
    if (cancelBtn) cancelBtn.style.display = 'inline-block';
    if (bioBtn) bioBtn.style.visibility = 'hidden';
  } else if (mode === 'disable-verify') {
    titleEl.textContent = 'Nonaktifkan Kunci PIN';
    subEl.textContent = 'Masukkan PIN saat ini untuk menonaktifkan.';
    if (cancelBtn) cancelBtn.style.display = 'inline-block';
    if (bioBtn) bioBtn.style.visibility = 'hidden';
  }

  updateAppLockDots();
  overlay.classList.remove('hidden');

  if (mode === 'unlock' && nativeBioAvailable && isBioLockEnabled()) {
    setTimeout(() => tryBiometricUnlock(), 250);
  }
}

function closeAppLockOverlay() {
  const overlay = document.getElementById('app-lock-overlay');
  if (overlay) overlay.classList.add('hidden');
  state.isAppLocked = false;
  appLockBuffer = '';
  updateAppLockDots();
}

async function tryBiometricUnlock() {
  if (!isNativeCapacitor() || !window.Capacitor?.Plugins?.Biometrics?.authenticate) return;
  try {
    const res = await window.Capacitor.Plugins.Biometrics.authenticate({ reason: 'Buka kunci jurnal keuangan Almi' });
    if (res?.verified) {
      closeAppLockOverlay();
    }
  } catch (_) {}
}

async function handleAppLockPinComplete(pin) {
  const errEl = document.getElementById('app-lock-error');
  const titleEl = document.getElementById('app-lock-title');
  const subEl = document.getElementById('app-lock-subtitle');
  const hash = await sha256Hex('almi_pin_v2:' + pin);
  const stored = localStorage.getItem(APPLOCK_PIN_KEY);

  if (appLockMode === 'unlock') {
    if (stored && hash === stored) {
      closeAppLockOverlay();
    } else {
      appLockBuffer = '';
      updateAppLockDots();
      if (errEl) { errEl.textContent = 'PIN tidak cocok. Coba lagi.'; errEl.style.display = 'block'; }
    }
    return;
  }

  if (appLockMode === 'setup-first' || appLockMode === 'change-new') {
    appLockTempFirstPin = pin;
    appLockMode = appLockMode === 'setup-first' ? 'setup-confirm' : 'change-confirm';
    appLockBuffer = '';
    updateAppLockDots();
    if (titleEl) titleEl.textContent = 'Konfirmasi PIN';
    if (subEl) subEl.textContent = 'Masukkan ulang 4 digit PIN yang sama.';
    if (errEl) errEl.style.display = 'none';
    return;
  }

  if (appLockMode === 'setup-confirm' || appLockMode === 'change-confirm') {
    if (pin === appLockTempFirstPin) {
      localStorage.setItem(APPLOCK_PIN_KEY, hash);
      syncNativePrivacyShield();
      closeAppLockOverlay();
      renderAccountIdentity();
      refreshAppLockSettingsModal();
      showToast({ type: 'success', title: 'Kunci PIN Tersimpan', message: 'Almi kini dilindungi PIN 4 digit.' });
      if (typeof appLockOnSuccess === 'function') appLockOnSuccess();
    } else {
      appLockBuffer = '';
      updateAppLockDots();
      if (errEl) { errEl.textContent = 'Konfirmasi PIN tidak cocok.'; errEl.style.display = 'block'; }
    }
    return;
  }

  if (appLockMode === 'change-verify') {
    if (stored && hash === stored) {
      appLockMode = 'change-new';
      appLockBuffer = '';
      updateAppLockDots();
      if (titleEl) titleEl.textContent = 'PIN Baru';
      if (subEl) subEl.textContent = 'Masukkan 4 digit PIN baru.';
      if (errEl) errEl.style.display = 'none';
    } else {
      appLockBuffer = '';
      updateAppLockDots();
      if (errEl) { errEl.textContent = 'PIN lama tidak sesuai.'; errEl.style.display = 'block'; }
    }
    return;
  }

  if (appLockMode === 'disable-verify') {
    if (stored && hash === stored) {
      localStorage.removeItem(APPLOCK_PIN_KEY);
      localStorage.removeItem(APPLOCK_BIO_KEY);
      syncNativePrivacyShield();
      closeAppLockOverlay();
      renderAccountIdentity();
      refreshAppLockSettingsModal();
      showToast({ type: 'info', title: 'Kunci Aplikasi Nonaktif', message: 'Almi tidak lagi meminta PIN saat dibuka.' });
    } else {
      appLockBuffer = '';
      updateAppLockDots();
      if (errEl) { errEl.textContent = 'PIN tidak cocok.'; errEl.style.display = 'block'; }
    }
  }
}

function handleAppLockDigit(key) {
  const errEl = document.getElementById('app-lock-error');
  if (errEl) errEl.style.display = 'none';
  if (key === 'back') {
    appLockBuffer = appLockBuffer.slice(0, -1);
    updateAppLockDots();
    return;
  }
  if (/^\d$/.test(key) && appLockBuffer.length < 4) {
    appLockBuffer += key;
    updateAppLockDots();
    if (appLockBuffer.length === 4) {
      const completed = appLockBuffer;
      setTimeout(() => handleAppLockPinComplete(completed), 110);
    }
  }
}

function refreshAppLockSettingsModal() {
  const enabled = hasAppLockEnabled();
  const togglePin = document.getElementById('toggle-applock-enabled');
  const toggleBio = document.getElementById('toggle-applock-bio');
  const bioRow = document.getElementById('applock-bio-row');
  const bioDiv = document.getElementById('applock-bio-divider');
  const btnChangePin = document.getElementById('btn-change-pin-code');

  if (togglePin) {
    togglePin.setAttribute('aria-checked', enabled ? 'true' : 'false');
    togglePin.classList.toggle('is-on', enabled);
  }
  const bioOn = enabled && isBioLockEnabled();
  if (toggleBio) {
    toggleBio.setAttribute('aria-checked', bioOn ? 'true' : 'false');
    toggleBio.classList.toggle('is-on', bioOn);
  }
  const showBio = enabled && nativeBioAvailable;
  if (bioRow) bioRow.style.display = showBio ? 'flex' : 'none';
  if (bioDiv) bioDiv.style.display = showBio ? 'block' : 'none';
  if (btnChangePin) btnChangePin.style.display = enabled ? 'block' : 'none';
}

function setupAppLock() {
  const keypad = document.getElementById('app-lock-keypad');
  if (keypad) {
    keypad.querySelectorAll('[data-pin]').forEach((btn) => {
      btn.addEventListener('click', () => {
        triggerHaptic();
        handleAppLockDigit(btn.getAttribute('data-pin'));
      });
    });
  }

  const bioBtn = document.getElementById('btn-pin-biometric');
  if (bioBtn) {
    bioBtn.addEventListener('click', () => {
      triggerHaptic();
      tryBiometricUnlock();
    });
  }

  const cancelBtn = document.getElementById('btn-lock-cancel');
  if (cancelBtn) {
    cancelBtn.addEventListener('click', () => {
      closeAppLockOverlay();
      refreshAppLockSettingsModal();
    });
  }

  // Keyboard support for PIN overlay
  document.addEventListener('keydown', (e) => {
    const overlay = document.getElementById('app-lock-overlay');
    if (!overlay || overlay.classList.contains('hidden')) return;
    if (/^\d$/.test(e.key)) handleAppLockDigit(e.key);
    else if (e.key === 'Backspace') handleAppLockDigit('back');
  });

  // Check native biometrics capability
  if (isNativeCapacitor() && window.Capacitor?.Plugins?.Biometrics?.isAvailable) {
    window.Capacitor.Plugins.Biometrics.isAvailable()
      .then((res) => {
        nativeBioAvailable = Boolean(res?.available);
        refreshAppLockSettingsModal();
      })
      .catch(() => { nativeBioAvailable = false; });
  }
}

// ==========================================================================
// ACCOUNT MODALS (Danger Verify, Change PW, Edit Profile, Devices, Admin)
// ==========================================================================
let dangerVerifyCallback = null;

function openAccountDangerConfirm({ title, description, confirmLabel = 'Lanjutkan', onVerified }) {
  const modal = document.getElementById('modal-account-danger-confirm');
  if (!modal) return;
  const provider = state.profile?.auth_provider || state.user?.provider || 'email';
  const isGoogle = provider === 'google';

  document.getElementById('danger-confirm-title').textContent = title;
  document.getElementById('danger-confirm-desc').textContent = description;
  const labelEl = document.getElementById('danger-confirm-label');
  const inputEl = document.getElementById('input-danger-verify');
  const errEl = document.getElementById('danger-confirm-error');
  const submitBtn = document.getElementById('btn-danger-confirm-submit');

  if (isGoogle) {
    labelEl.textContent = 'Ketik HAPUS untuk konfirmasi';
    inputEl.type = 'text';
    inputEl.placeholder = 'HAPUS';
    inputEl.autocomplete = 'off';
  } else {
    labelEl.textContent = 'Sandi akun Almi';
    inputEl.type = 'password';
    inputEl.placeholder = 'Masukkan sandi akun...';
    inputEl.autocomplete = 'current-password';
  }
  inputEl.value = '';
  errEl.style.display = 'none';
  errEl.textContent = '';
  submitBtn.textContent = confirmLabel;
  dangerVerifyCallback = onVerified;

  modal.classList.add('open');
  setTimeout(() => inputEl.focus(), 100);
}

async function openDeviceSessionsModal() {
  const modal = document.getElementById('modal-device-sessions');
  const listEl = document.getElementById('device-sessions-list');
  if (!modal || !listEl) return;

  listEl.innerHTML = '<div class="device-empty-note">Memuat daftar perangkat...</div>';
  modal.classList.add('open');

  try {
    const sessions = await window.AlmiCloud.listDeviceSessions();
    const myDev = window.AlmiCloud.getDeviceInfo();
    state.deviceSessionsCount = Math.max(1, sessions.length);
    renderAccountIdentity();

    if (!sessions || sessions.length === 0) {
      listEl.innerHTML = '<div class="device-empty-note">Hanya perangkat ini yang aktif.</div>';
      return;
    }

    listEl.innerHTML = '';
    sessions.forEach((s) => {
      const isCurrent = s.device_id === myDev.device_id;
      const row = document.createElement('div');
      row.className = 'device-session-row';
      const lastSeen = s.last_active_at ? formatEditedTime(s.last_active_at) : 'Baru saja';
      row.innerHTML = `
        <div class="device-session-info">
          <div class="device-session-name">${escapeHtml(s.device_name || 'Perangkat')}</div>
          <div class="device-session-meta">Aktif ${escapeHtml(lastSeen)}</div>
        </div>
        ${isCurrent ? '<span class="device-current-pill">Perangkat ini</span>' : '<button type="button" class="device-revoke-btn">Cabut</button>'}
      `;
      if (!isCurrent) {
        row.querySelector('.device-revoke-btn').addEventListener('click', async () => {
          triggerHaptic();
          try {
            await window.AlmiCloud.revokeDeviceSession(s.id || s.device_id);
            showToast({ type: 'info', title: 'Perangkat Dicabut', message: `${s.device_name || 'Perangkat'} akan otomatis keluar.` });
            openDeviceSessionsModal();
          } catch (err) {
            showToast({ type: 'error', title: 'Gagal Mencabut', message: err?.message || 'Coba lagi.' });
          }
        });
      }
      listEl.appendChild(row);
    });
  } catch (err) {
    listEl.innerHTML = `<div class="device-empty-note">${escapeHtml(err?.message || 'Gagal memuat perangkat.')}</div>`;
  }
}

async function openAdminStatsModal() {
  const modal = document.getElementById('modal-admin-stats');
  if (!modal) return;
  modal.classList.add('open');
  await refreshAdminStatsView();
}

async function refreshAdminStatsView() {
  const totalEl = document.getElementById('admin-stat-total');
  const verifiedEl = document.getElementById('admin-stat-verified');
  const activeEl = document.getElementById('admin-stat-active');
  const chartEl = document.getElementById('admin-daily-chart');
  const platEl = document.getElementById('admin-platform-list');
  if (!chartEl || !platEl) return;

  chartEl.innerHTML = '<div class="device-empty-note">Memuat statistik agregat...</div>';
  try {
    const stats = await window.AlmiCloud.getAdminStats();
    if (totalEl) totalEl.textContent = String(stats.total_users ?? 0);
    if (verifiedEl) verifiedEl.textContent = String(stats.verified_users ?? 0);
    if (activeEl) activeEl.textContent = String(stats.active_7d ?? 0);

    const days = Array.isArray(stats.daily_signups) ? stats.daily_signups : [];
    const maxVal = Math.max(1, ...days.map((d) => Number(d.count) || 0));
    chartEl.innerHTML = '';
    days.forEach((d) => {
      const cnt = Number(d.count) || 0;
      const pct = Math.max(4, Math.round((cnt / maxVal) * 84));
      const label = String(d.date || '').slice(8, 10);
      const col = document.createElement('div');
      col.className = 'admin-bar-col';
      col.innerHTML = `
        <span class="admin-bar-lbl num">${cnt > 0 ? cnt : ''}</span>
        <div class="admin-bar-fill" style="height:${pct}%"></div>
        <span class="admin-bar-lbl num">${escapeHtml(label)}</span>
      `;
      chartEl.appendChild(col);
    });

    const pb = stats.platform_breakdown || {};
    const platforms = [
      { key: 'ios', label: 'iOS (.ipa)' },
      { key: 'android', label: 'Android' },
      { key: 'web', label: 'Web PWA' }
    ];
    platEl.innerHTML = '';
    platforms.forEach((p) => {
      const val = Number(pb[p.key]) || 0;
      const row = document.createElement('div');
      row.className = 'admin-platform-row';
      row.innerHTML = `
        <span>${p.label}</span>
        <strong class="num">${val} perangkat</strong>
      `;
      platEl.appendChild(row);
    });
  } catch (err) {
    chartEl.innerHTML = `<div class="device-empty-note">${escapeHtml(err?.message || 'Gagal memuat statistik.')}</div>`;
  }
}

function setupAccountModals() {
  // 1. Account Danger Confirm Modal
  const dangerModal = document.getElementById('modal-account-danger-confirm');
  if (dangerModal) {
    document.getElementById('btn-close-danger-confirm')?.addEventListener('click', () => {
      dangerModal.classList.remove('open');
      dangerVerifyCallback = null;
    });
    dangerModal.addEventListener('click', (e) => {
      if (e.target === dangerModal) {
        dangerModal.classList.remove('open');
        dangerVerifyCallback = null;
      }
    });
    document.getElementById('btn-danger-confirm-submit')?.addEventListener('click', async () => {
      const btn = document.getElementById('btn-danger-confirm-submit');
      const inputEl = document.getElementById('input-danger-verify');
      const errEl = document.getElementById('danger-confirm-error');
      const provider = state.profile?.auth_provider || state.user?.provider || 'email';
      const val = inputEl.value;
      errEl.style.display = 'none';

      if (provider === 'google') {
        if (val.trim().toUpperCase() !== 'HAPUS') {
          errEl.textContent = 'Ketik tepat kata HAPUS untuk melanjutkan.';
          errEl.style.display = 'block';
          return;
        }
      } else {
        if (!val) {
          errEl.textContent = 'Masukkan sandi akunmu terlebih dahulu.';
          errEl.style.display = 'block';
          return;
        }
        btn.disabled = true;
        try {
          const ok = await window.AlmiCloud.verifyPassword(val);
          if (!ok) {
            errEl.textContent = 'Sandi akun tidak cocok.';
            errEl.style.display = 'block';
            btn.disabled = false;
            return;
          }
        } catch (err) {
          errEl.textContent = err?.message || 'Gagal memverifikasi sandi.';
          errEl.style.display = 'block';
          btn.disabled = false;
          return;
        }
        btn.disabled = false;
      }

      dangerModal.classList.remove('open');
      if (typeof dangerVerifyCallback === 'function') {
        const cb = dangerVerifyCallback;
        dangerVerifyCallback = null;
        await cb();
      }
    });
  }

  // 2. Change Account Password Modal
  const pwModal = document.getElementById('modal-change-password');
  if (pwModal) {
    document.getElementById('btn-close-change-pw')?.addEventListener('click', () => pwModal.classList.remove('open'));
    pwModal.addEventListener('click', (e) => { if (e.target === pwModal) pwModal.classList.remove('open'); });
    document.getElementById('btn-submit-change-pw')?.addEventListener('click', async () => {
      const curr = document.getElementById('input-pw-current').value;
      const next = document.getElementById('input-pw-new').value;
      const conf = document.getElementById('input-pw-confirm').value;
      const errEl = document.getElementById('change-pw-error');
      const btn = document.getElementById('btn-submit-change-pw');
      errEl.style.display = 'none';

      if (!curr) { errEl.textContent = 'Masukkan sandi saat ini.'; errEl.style.display = 'block'; return; }
      if (next.length < 8) { errEl.textContent = 'Sandi baru minimal 8 karakter.'; errEl.style.display = 'block'; return; }
      if (next !== conf) { errEl.textContent = 'Konfirmasi sandi baru tidak cocok.'; errEl.style.display = 'block'; return; }

      btn.disabled = true;
      try {
        const ok = await window.AlmiCloud.verifyPassword(curr);
        if (!ok) {
          errEl.textContent = 'Sandi saat ini tidak sesuai.';
          errEl.style.display = 'block';
          return;
        }
        await window.AlmiCloud.updatePassword(next);
        pwModal.classList.remove('open');
        showToast({ type: 'success', title: 'Sandi Diperbarui', message: 'Sandi akun Almi berhasil diganti.' });
      } catch (err) {
        errEl.textContent = err?.message || 'Gagal memperbarui sandi.';
        errEl.style.display = 'block';
      } finally {
        btn.disabled = false;
      }
    });
  }

  // 3. Edit Display Name Modal
  const editProfModal = document.getElementById('modal-edit-profile');
  if (editProfModal) {
    document.getElementById('btn-close-edit-profile')?.addEventListener('click', () => editProfModal.classList.remove('open'));
    editProfModal.addEventListener('click', (e) => { if (e.target === editProfModal) editProfModal.classList.remove('open'); });
    document.getElementById('btn-save-profile-name')?.addEventListener('click', async () => {
      const inp = document.getElementById('input-edit-display-name');
      const val = (inp?.value || '').trim();
      if (!val) return;
      const btn = document.getElementById('btn-save-profile-name');
      btn.disabled = true;
      try {
        const updated = await window.AlmiCloud.updateProfile({ displayName: val });
        state.profile = { ...(state.profile || {}), ...updated, display_name: val };
        if (state.user) state.user.display_name = val;
        renderAccountIdentity();
        editProfModal.classList.remove('open');
        showToast({ type: 'success', title: 'Profil Diperbarui', message: `Nama tampilan diubah menjadi ${val}` });
      } catch (err) {
        showToast({ type: 'error', title: 'Gagal Menyimpan', message: err?.message || 'Coba lagi.' });
      } finally {
        btn.disabled = false;
      }
    });
  }

  // 4. App Lock Settings Modal
  const lockModal = document.getElementById('modal-applock-settings');
  if (lockModal) {
    document.getElementById('btn-close-applock-settings')?.addEventListener('click', () => lockModal.classList.remove('open'));
    lockModal.addEventListener('click', (e) => { if (e.target === lockModal) lockModal.classList.remove('open'); });

    document.getElementById('toggle-applock-enabled')?.addEventListener('click', () => {
      triggerHaptic();
      if (hasAppLockEnabled()) {
        openAppLockOverlay('disable-verify');
      } else {
        openAppLockOverlay('setup-first');
      }
    });

    document.getElementById('toggle-applock-bio')?.addEventListener('click', () => {
      triggerHaptic();
      const nextBio = !isBioLockEnabled();
      localStorage.setItem(APPLOCK_BIO_KEY, nextBio ? '1' : '0');
      refreshAppLockSettingsModal();
      renderAccountIdentity();
    });

    document.getElementById('btn-change-pin-code')?.addEventListener('click', () => {
      triggerHaptic();
      openAppLockOverlay('change-verify');
    });
  }

  // 5. Active Device Sessions Modal
  const devModal = document.getElementById('modal-device-sessions');
  if (devModal) {
    document.getElementById('btn-close-devices')?.addEventListener('click', () => devModal.classList.remove('open'));
    devModal.addEventListener('click', (e) => { if (e.target === devModal) devModal.classList.remove('open'); });
    document.getElementById('btn-revoke-other-devices')?.addEventListener('click', () => {
      triggerHaptic();
      showConfirmModal({
        icon: 'shield',
        title: 'Keluar dari Perangkat Lain?',
        message: 'Semua sesi Almi di perangkat lain akan dicabut dan diminta masuk kembali.',
        confirmText: 'Cabut Semua',
        isDanger: true,
        onConfirm: async () => {
          try {
            await window.AlmiCloud.revokeAllOtherDevices();
            showToast({ type: 'success', title: 'Perangkat Lain Dicabut', message: 'Hanya perangkat ini yang tetap masuk.' });
            openDeviceSessionsModal();
          } catch (err) {
            showToast({ type: 'error', title: 'Gagal', message: err?.message || 'Coba lagi.' });
          }
        }
      });
    });
  }

  // 6. Admin Stats Modal
  const adminModal = document.getElementById('modal-admin-stats');
  if (adminModal) {
    document.getElementById('btn-close-admin-stats')?.addEventListener('click', () => adminModal.classList.remove('open'));
    adminModal.addEventListener('click', (e) => { if (e.target === adminModal) adminModal.classList.remove('open'); });
    document.getElementById('btn-refresh-admin-stats')?.addEventListener('click', () => {
      triggerHaptic();
      refreshAdminStatsView();
    });
  }
}

const LEGAL_FALLBACK_SUMMARIES = {
  privacy: `<h1>Kebijakan Privasi Almi</h1><p class="updated">Diperbarui: 12 Desember 2026</p><p>Almi menyimpan catatan keuanganmu secara terisolasi di Supabase dengan perlindungan Row Level Security (RLS) sehingga hanya akun milikmu yang dapat mengakses datamu.</p><ul><li>Tidak ada iklan, pelacak pihak ketiga, ataupun layar admin yang membaca isi catatan keuangan pengguna.</li><li>Data lokal perangkat dibersihkan otomatis saat kamu keluar dari akun.</li><li>Kamu dapat mengekspor JSON atau menghapus akun permanen kapan saja lewat Pengaturan.</li></ul>`,
  terms: `<h1>Syarat Layanan Almi</h1><p class="updated">Diperbarui: 12 Desember 2026</p><p>Almi adalah jurnal pencatatan pemasukan, pengeluaran, dan anggaran pribadi secara mandiri (bukan layanan perbankan atau penasihat pajak/investasi).</p><ul><li>Jaga kerahasiaan sandi akun serta kode PIN 4 digit di perangkatmu.</li><li>Bila perangkat tertinggal dalam keadaan masuk, cabut sesinya lewat Pengaturan &rarr; Perangkat yang Sedang Login.</li><li>Kamu bebas menghapus akun dan seluruh data kapan saja.</li></ul>`
};

async function openLegalDocModal(docType) {
  const modal = document.getElementById('modal-legal-doc');
  const titleEl = document.getElementById('legal-doc-title');
  const bodyEl = document.getElementById('legal-doc-body');
  const extEl = document.getElementById('legal-doc-ext-link');
  if (!modal || !bodyEl) return;

  const isPrivacy = docType === 'privacy';
  const fileHref = isPrivacy ? './privacy.html' : './terms.html';
  if (titleEl) titleEl.textContent = isPrivacy ? 'Kebijakan Privasi' : 'Syarat Layanan';
  if (extEl) extEl.setAttribute('href', fileHref);
  bodyEl.innerHTML = '<div class="device-empty-note">Memuat dokumen...</div>';
  modal.classList.add('open');

  try {
    const resp = await fetch(fileHref, { cache: 'no-cache' });
    if (resp.ok) {
      const html = await resp.text();
      const parsed = new DOMParser().parseFromString(html, 'text/html');
      const card = parsed.querySelector('article.card');
      if (card) {
        bodyEl.innerHTML = card.innerHTML;
        return;
      }
    }
  } catch (_) {}
  bodyEl.innerHTML = LEGAL_FALLBACK_SUMMARIES[isPrivacy ? 'privacy' : 'terms'];
}

function setupLegalDocModal() {
  const modal = document.getElementById('modal-legal-doc');
  if (modal) {
    document.getElementById('btn-close-legal-doc')?.addEventListener('click', () => modal.classList.remove('open'));
    modal.addEventListener('click', (e) => { if (e.target === modal) modal.classList.remove('open'); });
  }
  document.addEventListener('click', (e) => {
    const link = e.target.closest('a.legal-doc-trigger');
    if (!link) return;
    if (e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) return;
    e.preventDefault();
    triggerHaptic();
    openLegalDocModal(link.getAttribute('data-legal-doc') === 'privacy' ? 'privacy' : 'terms');
  });
}

// ==========================================================================
// TAB 4: SETTINGS VIEW (Grouped Inset List)
// ==========================================================================
function setupSettingsTab() {
  // Avatar Upload
  const avatarInput = document.getElementById('avatar-file-input');
  document.getElementById('btn-upload-avatar')?.addEventListener('click', () => {
    triggerHaptic();
    if (avatarInput) avatarInput.click();
  });
  if (avatarInput) {
    avatarInput.addEventListener('change', async (e) => {
      const file = e.target.files?.[0];
      if (!file) return;
      e.target.value = '';
      try {
        showToast({ type: 'info', title: 'Mengunggah Foto', message: 'Memproses foto profil...' });
        const updated = await window.AlmiCloud.uploadAvatar(file);
        state.profile = { ...(state.profile || {}), ...updated };
        if (state.user && updated?.avatar_url) state.user.avatar_url = updated.avatar_url;
        renderAccountIdentity();
        showToast({ type: 'success', title: 'Foto Profil Diperbarui', message: 'Foto profil baru sudah aktif.' });
      } catch (err) {
        showToast({ type: 'error', title: 'Gagal Mengunggah', message: err?.message || 'Pilih gambar JPG/PNG lain.' });
      }
    });
  }

  // Edit Display Name
  document.getElementById('btn-edit-profile-name')?.addEventListener('click', () => {
    triggerHaptic();
    const inp = document.getElementById('input-edit-display-name');
    if (inp) inp.value = state.profile?.display_name || state.user?.display_name || '';
    document.getElementById('modal-edit-profile')?.classList.add('open');
  });

  // Manual Sync Now
  document.getElementById('btn-sync-now')?.addEventListener('click', () => {
    triggerHaptic();
    syncWithSupabase({ force: true, showFeedback: true });
  });

  // Category Manager & Budget Manager
  document.getElementById('btn-open-cat-manager')?.addEventListener('click', () => {
    triggerHaptic();
    openCategoryManager();
  });

  document.getElementById('btn-settings-open-budget')?.addEventListener('click', () => {
    triggerHaptic();
    openBudgetManager();
  });

  // Theme Selector
  document.getElementById('select-theme-mode')?.addEventListener('change', (e) => {
    triggerHaptic();
    applyThemeMode(e.target.value, true);
  });

  // App Lock Settings
  document.getElementById('btn-open-applock-settings')?.addEventListener('click', () => {
    triggerHaptic();
    refreshAppLockSettingsModal();
    document.getElementById('modal-applock-settings')?.classList.add('open');
  });

  // Active Device Sessions
  document.getElementById('btn-open-devices')?.addEventListener('click', () => {
    triggerHaptic();
    openDeviceSessionsModal();
  });

  // Change Account Password
  document.getElementById('row-change-password')?.addEventListener('click', () => {
    triggerHaptic();
    ['input-pw-current', 'input-pw-new', 'input-pw-confirm'].forEach((id) => {
      const el = document.getElementById(id);
      if (el) el.value = '';
    });
    const errEl = document.getElementById('change-pw-error');
    if (errEl) errEl.style.display = 'none';
    document.getElementById('modal-change-password')?.classList.add('open');
  });

  // Admin Stats (if is_admin === true)
  document.getElementById('btn-open-admin-stats')?.addEventListener('click', () => {
    triggerHaptic();
    openAdminStatsModal();
  });

  // Export & Import JSON Backup
  document.getElementById('btn-export-backup')?.addEventListener('click', () => {
    triggerHaptic();
    exportBackupJSON();
  });

  const importInput = document.getElementById('import-json-input');
  document.getElementById('btn-import-backup')?.addEventListener('click', () => {
    triggerHaptic();
    if (importInput) importInput.click();
  });
  if (importInput) {
    importInput.addEventListener('change', (e) => {
      if (e.target.files && e.target.files[0]) {
        importBackupJSON(e.target.files[0]);
        e.target.value = '';
      }
    });
  }

  // Logout (Wipes Local Data + Offline Dirty Guard)
  document.getElementById('btn-logout-account')?.addEventListener('click', () => {
    triggerHaptic();
    const dirtyCount = getDirtyCount();
    const hasUnsynced = dirtyCount > 0;
    showConfirmModal({
      icon: 'logout',
      title: hasUnsynced ? 'Ada Catatan Belum Tersinkron' : 'Keluar dari Akun?',
      message: hasUnsynced
        ? `Masih ada ${dirtyCount} perubahan offline yang belum tersinkron ke cloud. Jika keluar sekarang, data lokal di perangkat ini akan dibersihkan dan perubahan yang belum tersinkron bisa hilang.`
        : 'Seluruh salinan data lokal di perangkat ini akan dibersihkan demi privasi. Data di akun cloud tetap aman saat kamu masuk lagi.',
      confirmText: hasUnsynced ? 'Tetap Keluar' : 'Keluar',
      isDanger: hasUnsynced,
      isNeutral: !hasUnsynced,
      onConfirm: async () => {
        try {
          await window.AlmiCloud.signOut('local');
        } catch (_) {}
        await wipeAllLocalFinancialData({ clearAppLock: true });
        showAuthGate('welcome');
        showToast({ type: 'info', title: 'Berhasil Keluar', message: 'Data lokal di perangkat telah dibersihkan.' });
      }
    });
  });

  // Bersihkan Semua Transaksi (Verified via Account Password / Type HAPUS)
  document.getElementById('btn-reset-data')?.addEventListener('click', () => {
    triggerHaptic();
    openAccountDangerConfirm({
      title: 'Bersihkan Semua Transaksi',
      description: 'Seluruh catatan pengeluaran dan pemasukan di akunmu akan dihapus permanen dari perangkat dan cloud. Akun dan kategori tetap tersimpan.',
      confirmLabel: 'Hapus Semua Transaksi',
      onVerified: async () => {
        const snapshot = [...state.expenses];
        snapshot.forEach((exp) => recordTombstone('expenses', exp));
        state.expenses = [];
        persistLocalStateOnly();
        renderAll();
        try {
          await window.AlmiCloud.softDeleteAllExpenses();
          state.tombstones.expenses = [];
          persistLocalStateOnly();
        } catch (_) {
          scheduleDeltaSync(300);
        }
        updateSyncIndicator();
        showToast({ type: 'danger', title: 'Transaksi Dibersihkan', message: 'Seluruh riwayat transaksi telah dihapus.' });
      }
    });
  });

  // Hapus Akun Permanen (Verified via Account Password / Type HAPUS)
  document.getElementById('btn-delete-account')?.addEventListener('click', () => {
    triggerHaptic();
    openAccountDangerConfirm({
      title: 'Hapus Akun Permanen',
      description: 'Tindakan ini tidak dapat dibatalkan. Akun Almi, foto profil, kategori, anggaran, dan seluruh catatan transaksimu akan dihapus permanen.',
      confirmLabel: 'Hapus Akun Selamanya',
      onVerified: async () => {
        try {
          await window.AlmiCloud.deleteMyAccount();
          await wipeAllLocalFinancialData({ clearAppLock: true });
          showAuthGate('welcome');
          showToast({ type: 'danger', title: 'Akun Dihapus Permanen', message: 'Seluruh data akunmu telah dihapus.' });
        } catch (err) {
          showToast({ type: 'error', title: 'Gagal Menghapus Akun', message: err?.message || 'Periksa koneksi internet dan coba lagi.' });
        }
      }
    });
  });
}

function renderSettingsView() {
  const countEl = document.getElementById('settings-total-records');
  if (countEl) countEl.textContent = `${state.expenses.length} transaksi`;
  renderAccountIdentity();
  updateSyncIndicator();
}

// ==========================================================================
// ADD EXPENSE MODAL (< 5s fast flow)
// ==========================================================================
function setupAddExpenseModal() {
  const modal = document.getElementById('modal-add-expense');
  const cancelBtn = document.getElementById('btn-cancel-add');
  const saveBtn = document.getElementById('btn-save-expense');
  const dateInput = document.getElementById('add-date-input');
  const toggleDateBtn = document.getElementById('btn-toggle-date');

  cancelBtn.addEventListener('click', () => {
    modal.classList.remove('open');
  });

  toggleDateBtn.addEventListener('click', () => {
    dateInput.max = getLocalDatetimeString(new Date());
    dateInput.showPicker ? dateInput.showPicker() : dateInput.focus();
  });

  dateInput.addEventListener('change', (e) => {
    if (e.target.value) {
      const picked = new Date(e.target.value);
      const now = new Date();
      if (picked.getTime() > now.getTime()) {
        triggerHaptic();
        showToast({
          type: 'danger',
          title: 'Tanggal Tidak Valid',
          message: 'Tidak dapat mencatat transaksi di tanggal masa depan'
        });
        state.addDate = new Date();
        dateInput.value = getLocalDatetimeString(state.addDate);
        document.getElementById('add-date-label').textContent = 'Hari ini';
      } else {
        state.addDate = picked;
        document.getElementById('add-date-label').textContent = formatRelativeDate(state.addDate);
      }
    }
  });

  // Numeric & Calculator Keypad
  modal.querySelectorAll('.keypad-grid .key-btn').forEach((btn) => {
    btn.addEventListener('click', () => {
      triggerHaptic();
      const key = btn.getAttribute('data-key');
      handleKeypadInput('add', key);
    });
  });

  saveBtn.addEventListener('click', () => {
    saveNewExpense();
  });
}

function openAddModal(targetDate = null, mode = 'expense') {
  state.addMode = mode || 'expense';
  state.addAmountString = '0';
  const now = new Date();

  if (targetDate) {
    const d = new Date(targetDate);
    d.setHours(now.getHours(), now.getMinutes(), now.getSeconds(), now.getMilliseconds());
    state.addDate = d;
  } else {
    state.addDate = now;
  }

  const dateInput = document.getElementById('add-date-input');
  if (dateInput) {
    dateInput.max = getLocalDatetimeString(now);
    dateInput.value = getLocalDatetimeString(state.addDate);
  }

  const isIncome = state.addMode === 'income';
  const matchingCats = state.categories.filter((c) => (isIncome ? c.type === 'income' : c.type !== 'income'));
  state.addCategory = matchingCats[0] || (isIncome ? DEFAULT_INCOME_CATEGORIES[0] : DEFAULT_CATEGORIES[0]);

  document.getElementById('add-note-input').value = '';
  document.getElementById('add-date-label').textContent = formatRelativeDate(state.addDate);

  const modalSheet = document.querySelector('#modal-add-expense .modal-sheet');
  const modalTitle = document.querySelector('#modal-add-expense .sheet-title');
  const saveBtnSpan = document.querySelector('#btn-save-expense span');

  if (isIncome) {
    if (modalSheet) modalSheet.classList.add('income-mode');
    if (modalTitle) modalTitle.textContent = 'Tambah Pemasukan';
    if (saveBtnSpan) saveBtnSpan.textContent = 'Simpan Pemasukan';
  } else {
    if (modalSheet) modalSheet.classList.remove('income-mode');
    if (modalTitle) modalTitle.textContent = 'Catat Pengeluaran';
    if (saveBtnSpan) saveBtnSpan.textContent = 'Simpan Pengeluaran';
  }

  updateAddAmountDisplay();
  renderAddBookmarkChips();
  renderAddCategoryChips();

  document.getElementById('modal-add-expense').classList.add('open');
}

function getCurrentOperandSegment(expr) {
  let lastOpIdx = -1;
  for (let i = expr.length - 1; i >= 0; i--) {
    if (MATH_OPERATORS.has(expr[i])) {
      lastOpIdx = i;
      break;
    }
  }
  return lastOpIdx === -1 ? expr : expr.slice(lastOpIdx + 1);
}

function handleKeypadInput(mode, key) {
  let str = String(mode === 'add' ? state.addAmountString : state.editAmountString || '0');
  const lastChar = str.length > 0 ? str[str.length - 1] : '';
  const endsWithOp = MATH_OPERATORS.has(lastChar);

  if (key === 'backspace') {
    if (str.length > 1) {
      str = str.slice(0, -1);
    } else {
      str = '0';
    }
  } else if (key === '=') {
    if (hasMathOperator(str)) {
      str = String(evaluateMathExpression(str));
    }
  } else if (MATH_OPERATORS.has(key)) {
    if (str !== '0') {
      if (endsWithOp) {
        str = str.slice(0, -1) + key;
      } else if (str.length < 40) {
        str += key;
      }
    }
  } else if (key === '000') {
    const seg = getCurrentOperandSegment(str);
    if (seg.length > 0 && seg !== '0' && seg.length <= 9 && str.length < 40) {
      str += '000';
    }
  } else {
    // Digits 0-9
    const seg = getCurrentOperandSegment(str);
    if (seg === '0') {
      const prefix = str.length > 1 ? str.slice(0, -1) : '';
      str = prefix + key;
    } else if (seg.length < 11 && str.length < 42) {
      str += key;
    }
  }

  if (mode === 'add') {
    state.addAmountString = str;
    updateAddAmountDisplay();
  } else {
    state.editAmountString = str;
    updateEditAmountDisplay();
  }
}

function updateCalcPreviewEl(exprElId, exprString, evaluatedAmt, onApply) {
  const exprEl = document.getElementById(exprElId);
  if (!exprEl) return;
  if (hasMathOperator(exprString)) {
    exprEl.style.display = 'inline-flex';
    exprEl.innerHTML = `
      <span>${escapeHtml(formatMathExpression(exprString))}</span>
      <button type="button" class="calc-eval-btn">= Terapkan</button>
    `;
    const btn = exprEl.querySelector('.calc-eval-btn');
    if (btn) {
      btn.addEventListener('click', () => {
        triggerHaptic();
        onApply(String(evaluatedAmt));
      });
    }
  } else {
    exprEl.style.display = 'none';
    exprEl.innerHTML = '';
  }
}

function updateAddAmountDisplay() {
  const amt = evaluateMathExpression(state.addAmountString);
  const isIncome = state.addMode === 'income';
  const prefix = isIncome && amt > 0 ? '+ ' : '';
  document.getElementById('add-amount-display').textContent = `${prefix}${formatRupiah(amt)}`;
  document.getElementById('btn-save-expense').disabled = amt <= 0;

  updateCalcPreviewEl('add-calc-expr', state.addAmountString, amt, (collapsed) => {
    state.addAmountString = collapsed;
    updateAddAmountDisplay();
  });

  renderAddBookmarkChips();
}

function renderAddBookmarkChips() {
  const section = document.getElementById('add-bookmarks-section');
  const container = document.getElementById('add-bookmark-chips');
  if (!container) return;

  const isIncome = state.addMode === 'income';
  const modeBookmarks = (state.bookmarks || []).filter((bm) => isIncome ? bm.type === 'income' : bm.type !== 'income');
  const amt = evaluateMathExpression(state.addAmountString);

  if (section) {
    section.style.display = (modeBookmarks.length > 0 || amt > 0) ? 'block' : 'none';
  }

  container.innerHTML = '';

  modeBookmarks.forEach((bm) => {
    const chip = document.createElement('div');
    chip.className = 'bookmark-chip';
    chip.innerHTML = `
      <button type="button" class="bookmark-use-btn">
        <span class="bookmark-star" aria-hidden="true">★</span>
        <span>${escapeHtml(bm.title)} • ${formatCompactRupiah(bm.amount)}</span>
      </button>
      <button type="button" class="bookmark-del-x" aria-label="Hapus Favorit ${escapeHtml(bm.title)}" title="Hapus Favorit">✕</button>
    `;

    const useBtn = chip.querySelector('.bookmark-use-btn');
    if (useBtn) {
      useBtn.addEventListener('click', () => {
        triggerHaptic();
        state.addAmountString = String(Math.round(bm.amount));
        const matchedCat = state.categories.find((c) => c.id === bm.categoryId || c.name === bm.categoryName);
        if (matchedCat) state.addCategory = matchedCat;
        const noteInput = document.getElementById('add-note-input');
        if (noteInput) noteInput.value = bm.note || '';
        updateAddAmountDisplay();
        renderAddCategoryChips();
      });
    }

    const delBtn = chip.querySelector('.bookmark-del-x');
    if (delBtn) {
      delBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        triggerHaptic();
        recordTombstone('bookmarks', bm);
        state.bookmarks = state.bookmarks.filter((b) => b.id !== bm.id);
        saveData();
        renderAddBookmarkChips();
        showToast({ type: 'info', title: 'Favorit Dihapus', message: `"${bm.title}" dihapus dari preset` });
      });
    }

    container.appendChild(chip);
  });

  if (amt > 0) {
    const saveChip = document.createElement('button');
    saveChip.type = 'button';
    saveChip.className = 'bookmark-save-chip';
    saveChip.innerHTML = `<span>+ Simpan Favorit</span>`;
    saveChip.addEventListener('click', () => {
      triggerHaptic();
      const noteVal = (document.getElementById('add-note-input')?.value || '').trim();
      const cat = state.addCategory || state.categories[0];
      const title = noteVal || (cat ? cat.name : 'Favorit');
      const newBm = {
        id: 'bm_' + Date.now() + '_' + Math.random().toString(36).substr(2, 4),
        title: title,
        amount: amt,
        categoryId: cat ? cat.id : (isIncome ? 'inc_other' : 'cat_other'),
        categoryName: cat ? cat.name : 'Lainnya',
        categoryIcon: cat ? (cat.icon || 'sparkles') : 'sparkles',
        note: noteVal,
        type: state.addMode || 'expense',
        updatedAt: new Date().toISOString(),
        isDirty: true
      };
      state.bookmarks.unshift(newBm);
      saveData();
      renderAddBookmarkChips();
      showToast({ type: 'success', title: 'Favorit Disimpan', message: `"${title}" siap dipakai 1 ketukan` });
    });
    container.appendChild(saveChip);
  }
}

function renderAddCategoryChips() {
  const container = document.getElementById('add-category-chips');
  container.innerHTML = '';

  const isIncome = state.addMode === 'income';
  const relevantCats = state.categories.filter((c) => (isIncome ? c.type === 'income' : c.type !== 'income'));

  relevantCats.forEach((cat) => {
    const chip = document.createElement('button');
    const isSelected = state.addCategory && state.addCategory.id === cat.id;
    chip.className = `chip-btn ${isSelected ? 'active' : ''}`;
    chip.innerHTML = `<span class="chip-svg-icon">${getCategoryIcon(cat, 15)}</span> <span>${escapeHtml(cat.name)}</span>`;
    chip.addEventListener('click', () => {
      triggerHaptic();
      state.addCategory = cat;
      renderAddCategoryChips();
    });
    container.appendChild(chip);
  });
}

function saveNewExpense() {
  const amt = evaluateMathExpression(state.addAmountString);
  if (amt <= 0) return;

  const isIncome = state.addMode === 'income';
  const typeTitle = isIncome ? 'Pemasukan' : 'Pengeluaran';

  const note = document.getElementById('add-note-input').value.trim();
  const cat = state.addCategory || state.categories[0];
  const icon = cat ? (cat.icon || resolveCategoryIconName(cat)) : 'sparkles';

  const prefix = isIncome ? 'inc_' : 'exp_';
  const nowIso = new Date().toISOString();
  const newExpense = {
    id: prefix + Date.now() + '_' + Math.random().toString(36).substr(2, 4),
    amount: amt,
    note: note,
    timestamp: state.addDate.toISOString(),
    categoryId: cat ? cat.id : (isIncome ? 'inc_other' : 'cat_other'),
    categoryName: cat ? cat.name : 'Lainnya',
    categoryIcon: icon,
    type: state.addMode || 'expense',
    updatedAt: nowIso,
    isDirty: true
  };

  state.expenses.unshift(newExpense);
  saveData();

  document.getElementById('modal-add-expense').classList.remove('open');
  triggerHaptic();
  renderAll();

  showToast({
    type: 'success',
    title: `${typeTitle} Dicatat`,
    message: `${newExpense.note || newExpense.categoryName} • ${formatRupiah(newExpense.amount)}`
  });
}

// ==========================================================================
// EDIT EXPENSE MODAL
// ==========================================================================
function setupEditExpenseModal() {
  const modal = document.getElementById('modal-edit-expense');
  const cancelBtn = document.getElementById('btn-cancel-edit');
  const updateBtn = document.getElementById('btn-update-expense');
  const deleteBtn = document.getElementById('btn-delete-expense');
  const dateInput = document.getElementById('edit-date-input');
  const toggleDateBtn = document.getElementById('btn-edit-toggle-date');
  const selectIconBtn = document.getElementById('btn-edit-select-icon');
  const iconPickerGrid = document.getElementById('edit-icon-picker-grid');

  cancelBtn.addEventListener('click', () => {
    modal.classList.remove('open');
    if (iconPickerGrid) iconPickerGrid.style.display = 'none';
  });

  toggleDateBtn.addEventListener('click', () => {
    dateInput.max = getLocalDatetimeString(new Date());
    dateInput.showPicker ? dateInput.showPicker() : dateInput.focus();
  });

  dateInput.addEventListener('change', (e) => {
    if (e.target.value) {
      const picked = new Date(e.target.value);
      const now = new Date();
      if (picked.getTime() > now.getTime()) {
        triggerHaptic();
        showToast({
          type: 'danger',
          title: 'Tanggal Tidak Valid',
          message: 'Tidak dapat mengubah transaksi ke tanggal masa depan'
        });
        dateInput.value = getLocalDatetimeString(state.editDate);
      } else {
        state.editDate = picked;
        document.getElementById('edit-date-label').textContent = formatRelativeDate(state.editDate);
      }
    }
  });

  // Populate Edit Icon Picker Grid with all 45 icons
  if (iconPickerGrid) {
    iconPickerGrid.innerHTML = '';
    const availableIcons = Object.keys(SVG_ICONS);
    availableIcons.forEach((iconName) => {
      const item = document.createElement('button');
      item.type = 'button';
      item.className = 'icon-picker-item';
      item.dataset.icon = iconName;
      item.innerHTML = renderSvgIcon(iconName, 20);
      item.addEventListener('click', () => {
        triggerHaptic();
        state.editCustomIcon = iconName;
        updateEditIconDisplay(true);
        iconPickerGrid.style.display = 'none';
      });
      iconPickerGrid.appendChild(item);
    });

    if (selectIconBtn) {
      selectIconBtn.addEventListener('click', () => {
        triggerHaptic();
        const isOpen = iconPickerGrid.style.display !== 'none';
        iconPickerGrid.style.display = isOpen ? 'none' : 'grid';
        if (!isOpen) {
          iconPickerGrid.querySelectorAll('.icon-picker-item').forEach((btn) => {
            btn.classList.toggle('selected', btn.dataset.icon === state.editCustomIcon);
          });
        }
      });
    }
  }

  modal.querySelectorAll('#edit-keypad .key-btn').forEach((btn) => {
    btn.addEventListener('click', () => {
      triggerHaptic();
      const key = btn.getAttribute('data-key');
      handleKeypadInput('edit', key);
    });
  });

  updateBtn.addEventListener('click', () => {
    saveEditedExpense();
  });

  deleteBtn.addEventListener('click', () => {
    triggerHaptic();
    showConfirmModal({
      icon: 'trash',
      title: 'Hapus Catatan?',
      message: 'Apakah kamu yakin ingin menghapus catatan transaksi ini secara permanen?',
      confirmText: 'Hapus',
      isDanger: true,
      onConfirm: () => {
        const target = state.expenses.find((e) => e.id === state.editingExpenseId);
        if (target) recordTombstone('expenses', target);
        state.expenses = state.expenses.filter((e) => e.id !== state.editingExpenseId);
        saveData();
        modal.classList.remove('open');
        renderAll();
        showToast({
          type: 'danger',
          title: 'Catatan Dihapus',
          message: 'Transaksi berhasil dihapus dari jurnal'
        });
      }
    });
  });
}

function updateEditIconDisplay(isCustom = false) {
  const preview = document.getElementById('edit-icon-preview');
  const status = document.getElementById('edit-icon-status');
  if (preview) {
    preview.innerHTML = renderSvgIcon(state.editCustomIcon || 'sparkles', 20);
  }
  if (status) {
    if (isCustom) {
      status.textContent = 'Icon Kustom';
      status.style.color = 'var(--sn-accent)';
    } else {
      status.textContent = state.editCategory ? `Kategori: ${state.editCategory.name}` : 'Sesuai Kategori';
      status.style.color = 'var(--sn-ink-sec)';
    }
  }
}

function openEditModal(exp) {
  state.editingExpenseId = exp.id;
  state.editAmountString = String(Math.round(exp.amount));
  state.editDate = new Date(exp.timestamp);
  
  // Find matching category
  state.editCategory = state.categories.find((c) => c.id === exp.categoryId) ||
                       state.categories.find((c) => c.name === exp.categoryName) ||
                       state.categories[0];

  // Resolve current icon from expense
  state.editCustomIcon = resolveCategoryIconName(exp);

  document.getElementById('edit-note-input').value = exp.note || '';
  document.getElementById('edit-date-label').textContent = formatRelativeDate(state.editDate);

  const editDateInput = document.getElementById('edit-date-input');
  if (editDateInput) {
    editDateInput.max = getLocalDatetimeString(new Date());
    editDateInput.value = getLocalDatetimeString(state.editDate);
  }

  const infoEl = document.getElementById('edit-timestamp-info');
  if (infoEl) {
    if (exp.updatedAt) {
      infoEl.textContent = `Terakhir diedit: ${formatEditedTime(exp.updatedAt)}`;
      infoEl.style.display = 'block';
    } else {
      infoEl.style.display = 'none';
    }
  }

  const isIncome = exp.type === 'income';
  const modalSheet = document.querySelector('#modal-edit-expense .modal-sheet');
  const modalTitle = document.querySelector('#modal-edit-expense .sheet-title');
  if (isIncome) {
    if (modalSheet) modalSheet.classList.add('income-mode');
    if (modalTitle) modalTitle.textContent = 'Ubah Pemasukan';
  } else {
    if (modalSheet) modalSheet.classList.remove('income-mode');
    if (modalTitle) modalTitle.textContent = 'Ubah Pengeluaran';
  }

  const iconPickerGrid = document.getElementById('edit-icon-picker-grid');
  if (iconPickerGrid) iconPickerGrid.style.display = 'none';

  updateEditAmountDisplay();
  const catDefaultIcon = state.editCategory ? resolveCategoryIconName(state.editCategory) : '';
  const isCustom = Boolean(state.editCustomIcon && catDefaultIcon && state.editCustomIcon !== catDefaultIcon);
  updateEditIconDisplay(isCustom);
  renderEditCategoryChips();

  document.getElementById('modal-edit-expense').classList.add('open');
}

function updateEditAmountDisplay() {
  const amt = evaluateMathExpression(state.editAmountString);
  const exp = state.expenses.find((e) => e.id === state.editingExpenseId);
  const isIncome = exp && exp.type === 'income';
  const prefix = isIncome && amt > 0 ? '+ ' : '';
  document.getElementById('edit-amount-display').textContent = `${prefix}${formatRupiah(amt)}`;
  document.getElementById('btn-update-expense').disabled = amt <= 0;

  updateCalcPreviewEl('edit-calc-expr', state.editAmountString, amt, (collapsed) => {
    state.editAmountString = collapsed;
    updateEditAmountDisplay();
  });
}

function renderEditCategoryChips() {
  const container = document.getElementById('edit-category-chips');
  container.innerHTML = '';

  const exp = state.expenses.find((e) => e.id === state.editingExpenseId);
  const isIncome = exp && exp.type === 'income';
  const relevantCats = state.categories.filter((c) => (isIncome ? c.type === 'income' : c.type !== 'income'));

  relevantCats.forEach((cat) => {
    const chip = document.createElement('button');
    const isSelected = state.editCategory && state.editCategory.id === cat.id;
    chip.className = `chip-btn ${isSelected ? (isIncome ? 'active-income' : 'active') : ''}`;
    chip.innerHTML = `<span class="chip-svg-icon">${getCategoryIcon(cat, 15)}</span> <span>${escapeHtml(cat.name)}</span>`;
    chip.addEventListener('click', () => {
      triggerHaptic();
      state.editCategory = cat;
      state.editCustomIcon = cat.icon || resolveCategoryIconName(cat);
      updateEditIconDisplay(false);
      renderEditCategoryChips();
      const grid = document.getElementById('edit-icon-picker-grid');
      if (grid) grid.style.display = 'none';
    });
    container.appendChild(chip);
  });
}

function saveEditedExpense() {
  const amt = evaluateMathExpression(state.editAmountString);
  if (amt <= 0) return;

  const note = document.getElementById('edit-note-input').value.trim();
  const cat = state.editCategory || state.categories[0];
  const finalIcon = state.editCustomIcon || (cat ? (cat.icon || resolveCategoryIconName(cat)) : 'sparkles');

  const editingExp = state.expenses.find((e) => e.id === state.editingExpenseId);
  showConfirmModal({
    icon: 'edit',
    title: 'Simpan Perubahan?',
    message: 'Apakah kamu yakin ingin menyimpan perubahan pada transaksi ini?',
    confirmText: 'Simpan',
    isDanger: false,
    isIncome: Boolean(editingExp && editingExp.type === 'income'),
    onConfirm: () => {
      const idx = state.expenses.findIndex((e) => e.id === state.editingExpenseId);
      if (idx !== -1) {
        const existing = state.expenses[idx];
        state.expenses[idx] = {
          ...existing,
          amount: amt,
          note: note,
          timestamp: state.editDate.toISOString(),
          categoryId: cat ? cat.id : 'cat_other',
          categoryName: cat ? cat.name : 'Lainnya',
          categoryIcon: finalIcon,
          editedAt: new Date().toISOString(),
          updatedAt: new Date().toISOString(),
          isDirty: true
        };
        delete state.expenses[idx].categoryEmoji;
        delete state.expenses[idx].emoji;

        saveData();
      }

      document.getElementById('modal-edit-expense').classList.remove('open');
      const grid = document.getElementById('edit-icon-picker-grid');
      if (grid) grid.style.display = 'none';

      triggerHaptic();
      renderAll();

      showToast({
        type: 'info',
        title: 'Perubahan Disimpan',
        message: `${cat.name}${note ? ' • ' + note : ''} • ${formatRupiah(amt)}`
      });
    }
  });
}

// ==========================================================================
// CATEGORY MANAGER MODAL (With SVG Icon Picker)
// ==========================================================================
let selectedNewCatIcon = 'sparkles';
let catManagerActiveTab = 'expense';

function setupCategoryManagerModal() {
  const modal = document.getElementById('modal-cat-manager');
  const preview = document.getElementById('selected-cat-icon-preview');
  const pickerGrid = document.getElementById('icon-picker-grid');
  const selectBtn = document.getElementById('btn-select-cat-icon');

  const tabExpense = document.getElementById('cat-manager-tab-expense');
  const tabIncome = document.getElementById('cat-manager-tab-income');

  if (tabExpense && tabIncome) {
    tabExpense.addEventListener('click', () => {
      triggerHaptic();
      catManagerActiveTab = 'expense';
      tabExpense.classList.add('active');
      tabIncome.classList.remove('active');
      const input = document.getElementById('new-cat-name');
      if (input) input.placeholder = 'Nama Kategori Pengeluaran...';
      renderCategoryManagerList();
    });

    tabIncome.addEventListener('click', () => {
      triggerHaptic();
      catManagerActiveTab = 'income';
      tabIncome.classList.add('active');
      tabExpense.classList.remove('active');
      const input = document.getElementById('new-cat-name');
      if (input) input.placeholder = 'Nama Kategori Pemasukan...';
      renderCategoryManagerList();
    });
  }

  if (preview) preview.innerHTML = renderSvgIcon(selectedNewCatIcon, 20);

  // Populate icon picker grid with all 45 icons
  if (pickerGrid) {
    pickerGrid.innerHTML = '';
    const availableIcons = Object.keys(SVG_ICONS);
    availableIcons.forEach((iconName) => {
      const item = document.createElement('button');
      item.type = 'button';
      item.className = `icon-picker-item ${iconName === selectedNewCatIcon ? 'selected' : ''}`;
      item.dataset.icon = iconName;
      item.innerHTML = renderSvgIcon(iconName, 20);
      item.addEventListener('click', () => {
        triggerHaptic();
        selectedNewCatIcon = iconName;
        preview.innerHTML = renderSvgIcon(selectedNewCatIcon, 20);
        pickerGrid.style.display = 'none';
        pickerGrid.querySelectorAll('.icon-picker-item').forEach((b) => b.classList.remove('selected'));
        item.classList.add('selected');
      });
      pickerGrid.appendChild(item);
    });

    if (selectBtn) {
      selectBtn.addEventListener('click', () => {
        triggerHaptic();
        const isOpen = pickerGrid.style.display !== 'none';
        pickerGrid.style.display = isOpen ? 'none' : 'grid';
        if (!isOpen) {
          pickerGrid.querySelectorAll('.icon-picker-item').forEach((b) => {
            b.classList.toggle('selected', b.dataset.icon === selectedNewCatIcon);
          });
        }
      });
    }
  }

  document.getElementById('btn-close-cat-manager').addEventListener('click', () => {
    modal.classList.remove('open');
    if (pickerGrid) pickerGrid.style.display = 'none';
  });

  document.getElementById('btn-add-category').addEventListener('click', () => {
    triggerHaptic();
    const name = document.getElementById('new-cat-name').value.trim();
    if (!name) return;

    const prefix = catManagerActiveTab === 'income' ? 'inc_custom_' : 'cat_custom_';
    const newCat = {
      id: prefix + Date.now(),
      name: name,
      icon: selectedNewCatIcon,
      isDefault: false,
      type: catManagerActiveTab,
      updatedAt: new Date().toISOString(),
      isDirty: true
    };

    state.categories.push(newCat);
    saveData();

    document.getElementById('new-cat-name').value = '';
    if (pickerGrid) pickerGrid.style.display = 'none';
    renderCategoryManagerList();
    renderAll();

    showToast({
      type: 'success',
      title: 'Kategori Ditambahkan',
      message: `Kategori "${name}" (${catManagerActiveTab === 'income' ? 'Pemasukan' : 'Pengeluaran'}) siap digunakan`
    });
  });
}

function openCategoryManager() {
  renderCategoryManagerList();
  document.getElementById('modal-cat-manager').classList.add('open');
}

function renderCategoryManagerList() {
  const list = document.getElementById('categories-manager-list');
  list.innerHTML = '';

  const isIncome = catManagerActiveTab === 'income';
  const displayedCategories = state.categories.filter((cat) => {
    return isIncome ? cat.type === 'income' : cat.type !== 'income';
  });

  if (displayedCategories.length === 0) {
    const emptyRow = document.createElement('div');
    emptyRow.style.padding = '16px';
    emptyRow.style.textAlign = 'center';
    emptyRow.style.color = '#78716C';
    emptyRow.style.fontSize = '13px';
    emptyRow.textContent = isIncome
      ? 'Belum ada kategori pemasukan. Tambahkan kategori baru di atas.'
      : 'Belum ada kategori pengeluaran. Tambahkan kategori baru di atas.';
    list.appendChild(emptyRow);
    return;
  }

  displayedCategories.forEach((cat) => {
    const row = document.createElement('div');
    row.className = 'manager-cat-row';
    const accentColor = isIncome ? 'var(--emerald-primary, #059669)' : 'var(--terracotta-primary, #C85A32)';
    row.innerHTML = `
      <span class="chip-svg-icon" style="width:24px; height:24px; margin-right:10px; color:${accentColor};">${getCategoryIcon(cat, 20)}</span>
      <span style="flex:1; font-weight:500;">${escapeHtml(cat.name)}</span>
      ${cat.isDefault ? `<span style="font-size:11px; color:#78716C;">Bawaan</span>` : `<button class="del-cat-btn">Hapus</button>`}
    `;

    if (!cat.isDefault) {
      row.querySelector('.del-cat-btn').addEventListener('click', () => {
        triggerHaptic();
        showConfirmModal({
          icon: 'trash',
          title: 'Hapus Kategori?',
          message: `Hapus kategori "${cat.name}"? Transaksi yang sudah tercatat tetap aman.`,
          confirmText: 'Hapus',
          isDanger: true,
          onConfirm: () => {
            recordTombstone('categories', cat);
            state.categories = state.categories.filter((c) => c.id !== cat.id);
            saveData();
            renderCategoryManagerList();
            renderAll();

            showToast({
              type: 'danger',
              title: 'Kategori Dihapus',
              message: `Kategori "${cat.name}" telah dihapus`
            });
          }
        });
      });
    }

    list.appendChild(row);
  });
}

// ==========================================
// 11. BUDGET MANAGER (EXPENSE SPACE ONLY)
// ==========================================
function updateMonthlyBudgetPreview() {
  const input = document.getElementById('input-monthly-budget');
  const preview = document.getElementById('monthly-budget-preview');
  if (!input || !preview) return;
  const val = Math.max(0, Math.round(Number(input.value) || 0));
  preview.textContent = val > 0
    ? `Target bulanan: ${formatRupiah(val)}`
    : 'Kosongkan atau isi 0 untuk menonaktifkan target bulanan';
}

function setupBudgetManagerModal() {
  const modal = document.getElementById('modal-budget-manager');
  if (!modal) return;

  const btnClose = document.getElementById('btn-close-budget-manager');
  if (btnClose) {
    btnClose.addEventListener('click', () => {
      triggerHaptic();
      modal.classList.remove('open');
    });
  }

  const monthlyInput = document.getElementById('input-monthly-budget');
  if (monthlyInput) {
    monthlyInput.addEventListener('input', updateMonthlyBudgetPreview);
  }

  const btnReset = document.getElementById('btn-reset-budget-inputs');
  if (btnReset) {
    btnReset.addEventListener('click', () => {
      triggerHaptic();
      if (monthlyInput) monthlyInput.value = '';
      updateMonthlyBudgetPreview();
      modal.querySelectorAll('.budget-cat-input').forEach((inp) => {
        inp.value = '';
      });
    });
  }

  const btnSave = document.getElementById('btn-save-budget');
  if (btnSave) {
    btnSave.addEventListener('click', () => {
      triggerHaptic();
      saveBudgetManager();
    });
  }

  const todayStrip = document.getElementById('today-budget-strip');
  if (todayStrip) {
    todayStrip.addEventListener('click', () => {
      if (state.appSection !== 'income') {
        triggerHaptic();
        openBudgetManager();
      }
    });
  }
}

function openBudgetManager() {
  const modal = document.getElementById('modal-budget-manager');
  const monthlyInput = document.getElementById('input-monthly-budget');
  const list = document.getElementById('budget-categories-list');
  if (!modal || !monthlyInput || !list) return;

  const budgets = (state.budgets && typeof state.budgets === 'object')
    ? state.budgets
    : { monthlyTotalBudget: 0, categoryBudgets: {} };
  const monthlyVal = Number(budgets.monthlyTotalBudget) || 0;
  const catBudgets = (budgets.categoryBudgets && typeof budgets.categoryBudgets === 'object')
    ? budgets.categoryBudgets
    : {};

  monthlyInput.value = monthlyVal > 0 ? String(monthlyVal) : '';
  updateMonthlyBudgetPreview();

  list.innerHTML = '';
  const expenseCategories = state.categories.filter((c) => c.type !== 'income');

  expenseCategories.forEach((cat) => {
    const existingLimit = Number(catBudgets[cat.id]) || 0;
    const row = document.createElement('div');
    row.className = 'budget-cat-row';
    row.innerHTML = `
      <span class="chip-svg-icon" style="width:22px; height:22px; color:var(--sn-accent, #C1440E);">${getCategoryIcon(cat, 18)}</span>
      <span class="budget-cat-name">${escapeHtml(cat.name)}</span>
      <input
        type="number"
        class="budget-cat-input"
        data-cat-id="${escapeHtml(cat.id)}"
        inputmode="numeric"
        min="0"
        placeholder="0"
        value="${existingLimit > 0 ? existingLimit : ''}"
      >
    `;
    list.appendChild(row);
  });

  modal.classList.add('open');
}

function saveBudgetManager() {
  const modal = document.getElementById('modal-budget-manager');
  const monthlyInput = document.getElementById('input-monthly-budget');
  if (!modal || !monthlyInput) return;

  const monthlyTotalBudget = Math.max(0, Math.round(Number(monthlyInput.value) || 0));
  const categoryBudgets = {};

  modal.querySelectorAll('.budget-cat-input').forEach((inp) => {
    const catId = inp.dataset.catId;
    const val = Math.max(0, Math.round(Number(inp.value) || 0));
    if (catId && val > 0) {
      categoryBudgets[catId] = val;
    }
  });

  state.budgets = {
    monthlyTotalBudget,
    categoryBudgets
  };
  state.budgetsDirty = true;
  state.budgetsUpdatedAt = new Date().toISOString();

  saveData();
  modal.classList.remove('open');
  renderAll();

  showToast({
    type: 'success',
    title: 'Target Anggaran Disimpan',
    message: monthlyTotalBudget > 0
      ? `Batas bulanan: ${formatRupiah(monthlyTotalBudget)}`
      : 'Pengaturan anggaran per kategori diperbarui'
  });
}
