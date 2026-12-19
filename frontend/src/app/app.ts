import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BillingApiService, Bill, Customer, Product } from './billing-api.service';

interface DraftItem { productId: string; quantity: number; }

@Component({ selector: 'app-root', imports: [FormsModule, DatePipe, DecimalPipe], templateUrl: './app.html', styleUrl: './app.css' })
export class App implements OnInit {
  private readonly api = inject(BillingApiService);
  customers: Customer[] = [];
  products: Product[] = [];
  bills: Bill[] = [];
  customerId: number | null = null;
  draftItems: DraftItem[] = [{ productId: '', quantity: 1 }];
  loading = false;
  saving = false;
  error = '';
  message = '';

  get canSubmit(): boolean {
    return this.customerId !== null && this.draftItems.length > 0 && this.draftItems.every(item => !!item.productId && Number(item.quantity) > 0);
  }

  ngOnInit(): void { this.reload(); }

  reload(): void {
    this.loading = true;
    this.error = '';
    this.api.loadDashboard().subscribe({
      next: data => { this.customers = data.customers; this.products = data.products; this.bills = data.bills; this.loading = false; },
      error: () => { this.error = 'Impossible de joindre la Gateway. Vérifiez que les six services Spring sont démarrés.'; this.loading = false; }
    });
  }

  addItem(): void { this.draftItems = [...this.draftItems, { productId: '', quantity: 1 }]; }
  removeItem(index: number): void { this.draftItems = this.draftItems.filter((_, i) => i !== index); }

  createBill(): void {
    if (!this.canSubmit || this.customerId === null) return;
    this.saving = true; this.error = ''; this.message = '';
    this.api.createBill({ customerId: this.customerId, items: this.draftItems.map(item => ({ productId: item.productId, quantity: Number(item.quantity) })) }).subscribe({
      next: bill => { this.bills = [bill, ...this.bills]; this.draftItems = [{ productId: '', quantity: 1 }]; this.message = `Facture #${bill.id} créée avec succès.`; this.saving = false; },
      error: () => { this.error = 'La facture n’a pas pu être créée. Vérifiez le client, les produits et les services associés.'; this.saving = false; }
    });
  }
}
