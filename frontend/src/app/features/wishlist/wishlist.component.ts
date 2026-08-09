import { Component } from '@angular/core';
import { NavbarComponent } from '../../shared/components/navbar/navbar.component';
@Component({
  selector: 'app-wishlist',
  standalone: true,
  imports: [NavbarComponent],
  template: `<app-navbar></app-navbar><div style="padding:40px;text-align:center"><h2>Wishlist — Coming in Part 3</h2></div>`
})
export class WishlistComponent {}