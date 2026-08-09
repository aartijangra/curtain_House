import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environment/environment';
import { Product, ProductFilter, PageResponse } from '../../core/models/product.model';

@Injectable({ providedIn: 'root' })
export class ProductService {
  private apiUrl = `${environment.apiUrl}/product-api`;

  constructor(private http: HttpClient) {}

  // ─── GET ALL PRODUCTS (paginated) ─────────────────────────
  getProducts(page = 0, size = 12): Observable<PageResponse<Product>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);
    return this.http.get<PageResponse<Product>>(`${this.apiUrl}/get-allCurtain`, { params });
  }

  // ─── SEARCH / FILTER ──────────────────────────────────────
  searchProducts(filter: ProductFilter, page = 0, size = 12): Observable<PageResponse<Product>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size);

    if (filter.name)      params = params.set('name', filter.name);
    if (filter.color)     params = params.set('color', filter.color);
    if (filter.material)  params = params.set('material', filter.material);
    if (filter.minPrice != null) params = params.set('minPrice', filter.minPrice);
    if (filter.maxPrice != null) params = params.set('maxPrice', filter.maxPrice);

    return this.http.get<PageResponse<Product>>(`${this.apiUrl}/search`, { params });
  }

  // ─── GET SINGLE PRODUCT ───────────────────────────────────
  getProductById(id: number): Observable<Product> {
    return this.http.get<Product>(`${this.apiUrl}/${id}`);
  }

  // ─── RETAILER: ADD PRODUCT ────────────────────────────────
  addProduct(product: FormData): Observable<Product> {
    return this.http.post<Product>(this.apiUrl, product);
  }

  // ─── RETAILER: UPDATE PRODUCT ─────────────────────────────
  updateProduct(id: number, product: FormData): Observable<Product> {
    return this.http.put<Product>(`${this.apiUrl}/${id}`, product);
  }

  // ─── RETAILER: DELETE PRODUCT ─────────────────────────────
  deleteProduct(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // ─── RETAILER: MY PRODUCTS ────────────────────────────────
  getMyProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.apiUrl}/my-products`);
  }
}