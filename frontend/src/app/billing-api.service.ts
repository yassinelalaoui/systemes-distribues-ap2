import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map } from 'rxjs';

const API = 'http://localhost:8888/api';
export interface Customer { id: number; name: string; email: string; }
export interface Product { id: string; name: string; price: number; quantity: number; }
export interface BillItem { id: number; productId: string; product: Product; quantity: number; unitPrice: number; total: number; }
export interface Bill { id: number; billingDate: string; customerId: number; customer: Customer; productItems: BillItem[]; total: number; }
export interface CreateBillRequest { customerId: number; items: { productId: string; quantity: number }[]; }
interface Page<T> { _embedded?: Record<string, T[]>; content?: T[]; }

function collection<T>(page: Page<T>): T[] {
  if (page.content) return page.content;
  return Object.values(page._embedded ?? {})[0] ?? [];
}

@Injectable({ providedIn: 'root' })
export class BillingApiService {
  private readonly http = inject(HttpClient);
  loadDashboard(): Observable<{ customers: Customer[]; products: Product[]; bills: Bill[] }> {
    return forkJoin({
      customers: this.http.get<Page<Customer>>(`${API}/customers`).pipe(map(collection)),
      products: this.http.get<Page<Product>>(`${API}/products`).pipe(map(collection)),
      bills: this.http.get<Bill[]>(`${API}/bills`)
    });
  }
  createBill(request: CreateBillRequest): Observable<Bill> { return this.http.post<Bill>(`${API}/bills`, request); }
}
