export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  color: string;
  material: string;
  imageUrl: string;
  stock: number;
  retailerName?: string;
}

export interface ProductFilter {
  name?: string;
  color?: string;
  material?: string;
  minPrice?: number;
  maxPrice?: number;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;      // current page
  size: number;
}