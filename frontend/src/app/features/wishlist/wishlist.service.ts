import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { Product } from '../../core/models/product.model';

@Injectable({ providedIn: 'root' })
export class WishlistService {
  private key = 'ph_wishlist';
  private wishlistSubject = new BehaviorSubject<Product[]>(this.load());
  wishlist$ = this.wishlistSubject.asObservable();

  toggle(product: Product): void {
    const list = this.wishlistSubject.value;
    const idx = list.findIndex(p => p.id === product.id);
    if (idx > -1) {
      list.splice(idx, 1);
    } else {
      list.push(product);
    }
    this.save(list);
  }

  isInWishlist(productId: number): boolean {
    return this.wishlistSubject.value.some(p => p.id === productId);
  }

  private save(list: Product[]): void {
    localStorage.setItem(this.key, JSON.stringify(list));
    this.wishlistSubject.next([...list]);
  }

  private load(): Product[] {
    const data = localStorage.getItem(this.key);
    return data ? JSON.parse(data) : [];
  }
}