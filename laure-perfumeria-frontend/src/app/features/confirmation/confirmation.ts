import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { DatePipe } from '@angular/common';
import { isPlatformBrowser } from '@angular/common';
import { Component, OnInit, PLATFORM_ID, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CartItem, CartService } from '../../core/services/cart.service';
import { AuthService, ClientProfile } from '../../core/services/auth.service';
import { Footer } from '../../shared/components/footer/footer';
import { Header } from '../../shared/components/header/header';

@Component({
  selector: 'app-confirmation',
  standalone: true,
  imports: [Header, Footer, RouterLink, DatePipe, FormsModule],
  templateUrl: './confirmation.html',
  styleUrl: './confirmation.css',
})
export class Confirmation implements OnInit {
  readonly cart = inject(CartService);
  private readonly auth = inject(AuthService);
  private readonly platformId = inject(PLATFORM_ID);
  readonly profile = signal<ClientProfile | null>(null);
  readonly purchasedItems = signal<CartItem[]>([]);
  readonly displayCount = computed(() => this.purchasedItems().reduce((total, item) => total + item.quantity, 0));
  readonly displayTotal = computed(() => this.purchasedItems().reduce((total, item) => total + (item.product.precioVenta || 0) * item.quantity, 0));
  readonly orderNumber = signal('LP-2026-000000');
  readonly today = new Date();
  readonly invoiceError = signal('');
  readonly lookupBusy = signal(false);
  readonly downloadBusy = signal(false);
  readonly taxpayer = signal<{ruc: string; razonSocial: string; direccion: string; estado: string; condicion: string} | null>(null);
  ruc = '';
  documentType: 'RUC' | 'DNI' = 'RUC';
  readonly person = signal<{dni: string; nombreCompleto: string} | null>(null);
  changeType(): void { this.ruc = ''; this.changeRuc(); }
  documentReady(): boolean { return !this.ruc || (this.documentType === 'RUC' ? this.taxpayer()?.ruc === this.ruc : this.person()?.dni === this.ruc); }

  changeRuc(): void { this.taxpayer.set(null); this.person.set(null); this.invoiceError.set(''); }

  lookupRuc(): void {
    if (this.lookupBusy()) return;
    this.taxpayer.set(null);
    this.person.set(null);
    this.invoiceError.set('');
    const length = this.documentType === 'RUC' ? 11 : 8;
    if (!new RegExp('^[0-9]{' + length + '}$').test(this.ruc)) {
      this.invoiceError.set(`Ingresa un ${this.documentType} de ${length} dígitos.`); return;
    }
    const requested = this.ruc;
    const requestedType = this.documentType;
    this.lookupBusy.set(true);
    if (requestedType === 'DNI') {
      this.auth.getAuthenticated<{dni: string; nombreCompleto: string}>('/api/reniec/dni/' + requested)
        .pipe(finalize(() => this.lookupBusy.set(false))).subscribe({
          next: data => { if (requested === this.ruc && requestedType === this.documentType) this.person.set(data); },
          error: err => this.invoiceError.set(err.error?.mensaje || 'No se pudo consultar el DNI. Intenta nuevamente.'),
        });
    } else {
      this.auth.getAuthenticated<{ruc: string; razonSocial: string; direccion: string; estado: string; condicion: string}>('/api/sunat/ruc/' + requested)
        .pipe(finalize(() => this.lookupBusy.set(false))).subscribe({
          next: data => { if (requested === this.ruc && requestedType === this.documentType) this.taxpayer.set(data); },
          error: err => this.invoiceError.set(err.error?.mensaje || 'No se pudo consultar el RUC. Intenta nuevamente.'),
        });
    }
  }

  ngOnInit(): void {
    this.auth.loadSession();
    if (isPlatformBrowser(this.platformId)) {
      const rawItems = localStorage.getItem('laure_last_purchase_items');
      if (rawItems) {
        try { this.purchasedItems.set(JSON.parse(rawItems) as CartItem[]); } catch { this.purchasedItems.set([]); }
      }
      const idPedido = Number(localStorage.getItem('laure_id_pedido'));
      if (idPedido) {
        this.orderNumber.set(`LP-${new Date().getFullYear()}-${String(idPedido).padStart(6, '0')}`);
        // La confirmación es el último respaldo: la compra ya registrada no debe conservar productos en la bolsa.
        this.cart.clear();
      }
    }
    const user = this.auth.currentUser();
    if (isPlatformBrowser(this.platformId) && user?.rol?.toUpperCase() === 'CLIENTE') {
      this.auth.getClientProfile(user.idUsuario).subscribe({ next: (profile) => this.profile.set(profile), error: () => undefined });
    }
  }

  image(imageUrl: string | null, images?: string[]): string {
    return images?.[0] || imageUrl || '/assets/images/Imagen1.png';
  }

  price(value: number): string {
    return new Intl.NumberFormat('es-PE', { style: 'currency', currency: 'PEN', maximumFractionDigits: 2 }).format(value || 0);
  }

  downloadInvoice(): void {
    if (typeof window === 'undefined' || this.downloadBusy()) return;
    this.invoiceError.set('');
    if (!this.documentReady()) {
      this.invoiceError.set('Consulta el documento antes de descargar la boleta.'); return;
    }
    const idVenta = Number(localStorage.getItem('laure_id_venta'));
    if (!idVenta) {
      this.invoiceError.set('No se encontró el identificador de la venta.');
      return;
    }
    this.downloadBusy.set(true);
    this.auth.downloadInvoice(idVenta, this.documentType === 'RUC' ? this.ruc : '', this.documentType === 'DNI' ? this.ruc : '').pipe(finalize(() => this.downloadBusy.set(false))).subscribe({
      next: (pdf) => {
        const url = URL.createObjectURL(pdf);
        const link = document.createElement('a');
        link.href = url;
        link.download = `boleta-venta-${idVenta}.pdf`;
        link.click();
        URL.revokeObjectURL(url);
      },
      error: async (err) => {
        let message = 'No se pudo generar la boleta. Intenta nuevamente.';
        try { const body = err.error instanceof Blob ? JSON.parse(await err.error.text()) : err.error; message = body?.mensaje || message; } catch {}
        this.invoiceError.set(message);
      },
    });
  }
}
