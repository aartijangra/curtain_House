import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { Product } from '../../../core/models/product.model';
import { CartService } from '../../cart/cart.service';
import { WishlistService } from '../../wishlist/wishlist.service';

@Component({
  selector: 'app-product-card',
  standalone: true,
  imports: [
    CommonModule, RouterLink,
    MatCardModule, MatButtonModule,
    MatIconModule, MatChipsModule, MatSnackBarModule
  ],
  templateUrl: './product-card.component.html',
  styleUrls: ['./product-card.component.css']
})
export class ProductCardComponent {
  @Input() product!: Product;

  constructor(
    private cartService: CartService,
    private wishlistService: WishlistService,
    private snackBar: MatSnackBar
  ) {}

  get isWishlisted(): boolean {
    return this.wishlistService.isInWishlist(this.product.id);
  }

  addToCart(): void {
    this.cartService.addToCart(this.product);
    this.snackBar.open('Added to cart!', 'View Cart', { duration: 2000 });
  }

  toggleWishlist(): void {
    this.wishlistService.toggle(this.product);
    const msg = this.isWishlisted ? 'Added to wishlist' : 'Removed from wishlist';
    this.snackBar.open(msg, 'Close', { duration: 1500 });
  }

  // Fallback image if product image fails
  onImageError(event: Event): void {
    (event.target as HTMLImageElement).src = 'assets/curtain-placeholder.jpg';
  }
}