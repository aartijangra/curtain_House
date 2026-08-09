import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { Subject, debounceTime, distinctUntilChanged, takeUntil } from 'rxjs';
import { ProductService } from '../product.service';
import { Product } from '../../../core/models/product.model';
import { ProductCardComponent } from '../product-card/product-card.component';

@Component({
  selector: 'app-product-list',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule,
    MatFormFieldModule, MatInputModule, MatSelectModule,
    MatButtonModule, MatIconModule, MatProgressSpinnerModule,
    MatPaginatorModule, ProductCardComponent
  ],
  templateUrl: './product-list.component.html',
  styleUrls: ['./product-list.component.css']
})
export class ProductListComponent implements OnInit, OnDestroy {
  products: Product[] = [];
  isLoading = false;
  totalProducts = 0;
  pageSize = 12;
  currentPage = 0;

  filterForm: FormGroup;
  private destroy$ = new Subject<void>();

  sortOptions = [
    { value: '', label: 'Default' },
    { value: 'price_asc', label: 'Price: Low to High' },
    { value: 'price_desc', label: 'Price: High to Low' },
  ];

  colors = ['White', 'Beige', 'Grey', 'Black', 'Blue', 'Green', 'Red', 'Brown'];
  materials = ['Cotton', 'Polyester', 'Silk', 'Linen', 'Velvet', 'Blackout'];

  constructor(
    private productService: ProductService,
    private fb: FormBuilder
  ) {
    this.filterForm = this.fb.group({
      name: [''],
      color: [''],
      material: [''],
      minPrice: [''],
      maxPrice: [''],
      sort: ['']
    });
  }

  ngOnInit(): void {
    this.loadProducts();

    // Debounced search on name field
    this.filterForm.get('name')!.valueChanges.pipe(
      debounceTime(400),
      distinctUntilChanged(),
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.currentPage = 0;
      this.loadProducts();
    });
  }

  loadProducts(): void {
    this.isLoading = true;
    const filters = this.filterForm.value;

    const hasFilter = filters.name || filters.color || filters.material
                      || filters.minPrice || filters.maxPrice;

    const request$ = hasFilter
      ? this.productService.searchProducts(filters, this.currentPage, this.pageSize)
      : this.productService.getProducts(this.currentPage, this.pageSize);

    request$.subscribe({
      next: (response: any) => {
        // Handle both: plain array OR paginated { content, totalElements }
        if (Array.isArray(response)) {
          this.products = this.sortProducts(response, filters.sort);
          this.totalProducts = response.length;
        } else {
          this.products = this.sortProducts(response.content ?? [], filters.sort);
          this.totalProducts = response.totalElements ?? 0;
        }
        this.isLoading = false;
      },
      error: () => {
        this.products = [];
        this.totalProducts = 0;
        this.isLoading = false;
      }
    });
  }

  applyFilters(): void {
    this.currentPage = 0;
    this.loadProducts();
  }

  clearFilters(): void {
    this.filterForm.reset({
      name: '', color: '', material: '',
      minPrice: '', maxPrice: '', sort: ''
    });
    this.currentPage = 0;
    this.loadProducts();
  }

  onPageChange(event: PageEvent): void {
    this.currentPage = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadProducts();
  }

  private sortProducts(products: Product[], sort: string): Product[] {
    if (sort === 'price_asc') return [...products].sort((a, b) => a.price - b.price);
    if (sort === 'price_desc') return [...products].sort((a, b) => b.price - a.price);
    return products;
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}