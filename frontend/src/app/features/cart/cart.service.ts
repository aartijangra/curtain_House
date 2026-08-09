import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { Product } from '../../core/models/product.model';

export interface CartItem {
  product: Product;
  quantity: number;
}

@Injectable({ providedIn: 'root' })
export class CartService {
  private cartKey = 'ph_cart';
  private cartSubject = new BehaviorSubject<CartItem[]>(this.loadCart());
  cart$ = this.cartSubject.asObservable();

  // Count of items in cart (for navbar badge)
  get cartCount(): number {
    return this.cartSubject.value.reduce((sum, i) => sum + i.quantity, 0);
  }

  addToCart(product: Product): void {
    const cart = this.cartSubject.value;
    const existing = cart.find(i => i.product.id === product.id);
    if (existing) {
      existing.quantity++;
    } else {
      cart.push({ product, quantity: 1 });
    }
    this.save(cart);
  }

  removeFromCart(productId: number): void {
    const cart = this.cartSubject.value.filter(i => i.product.id !== productId);
    this.save(cart);
  }

  updateQuantity(productId: number, quantity: number): void {
    const cart = this.cartSubject.value;
    const item = cart.find(i => i.product.id === productId);
    if (item) item.quantity = quantity;
    this.save(cart);
  }

  clearCart(): void {
    this.save([]);
  }

  getTotal(): number {
    return this.cartSubject.value.reduce(
      (sum, i) => sum + i.product.price * i.quantity, 0
    );
  }

  private save(cart: CartItem[]): void {
    localStorage.setItem(this.cartKey, JSON.stringify(cart));
    this.cartSubject.next([...cart]);
  }

  private loadCart(): CartItem[] {
    const data = localStorage.getItem(this.cartKey);
    return data ? JSON.parse(data) : [];
  }
}