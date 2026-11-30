export interface Customer {
  id: string;
  name: string;
  address: string;
  email: string;
  phone: string;
}

export interface Category {
  id: string;
  name: string;
  description: string;
}

export type ProductStatus = 'DISPONIBLE' | 'RUPTURE' | 'PRODUCTION' | 'ABANDON';

export interface Product {
  id: string;
  name: string;
  price: number;
  quantity: number;
  status: ProductStatus;
  category?: Category;
}

export type OrderStatus = 'CREEE' | 'ACTIVEE' | 'ABANDONNEE' | 'EN_PREPARATION' | 'EXPEDIEE' | 'LIVREE';

export interface OrderLine {
  id?: string;
  productId: string;
  quantity: number;
  unitPrice: number;
  discount: number;
}

export interface Order {
  id: string;
  customerId: string;
  orderDate: string;
  deliveryDate: string;
  deliveryAddress: string;
  status: OrderStatus;
  total: number;
  lines: OrderLine[];
}

export interface WindowStats {
  windowStart: number;
  windowEnd: number;
  count: number;
  total: number;
}
