import { Component } from '@angular/core';
import { NavbarComponent } from '../../shared/components/navbar/navbar.component';
@Component({
  selector: 'app-retailer-dashboard',
  standalone: true,
  imports: [NavbarComponent],
  template: `<app-navbar></app-navbar><div style="padding:40px;text-align:center"><h2>Retailer Dashboard — Coming in Part 4</h2></div>`
})
export class RetailerDashboardComponent {}