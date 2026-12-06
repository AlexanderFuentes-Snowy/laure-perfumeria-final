import { Component, ElementRef, ViewChild, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { finalize } from 'rxjs';
type Panel = 'ayuda' | 'envios' | 'reclamo' | 'terminos' | 'privacidad' | 'cookies';
@Component({
  selector: 'app-footer', standalone: true, imports: [FormsModule],
  templateUrl: './footer.html', styleUrl: './footer.css',
})
export class Footer {
  @ViewChild('supportDialog') dialog!: ElementRef<HTMLDialogElement>;
  @ViewChild('supportForm') supportForm?: NgForm;
  private readonly http = inject(HttpClient);
  readonly panel = signal<Panel>('ayuda');
  readonly busy = signal(false);
  readonly error = signal('');
  readonly receipt = signal('');
  private opener: HTMLElement | null = null;
  form = this.emptyForm();
  readonly titles: Record<Panel, string> = { ayuda: 'Centro de ayuda', envios: 'Envíos y cambios', reclamo: 'Libro de reclamaciones', terminos: 'Términos y condiciones', privacidad: 'Política de privacidad', cookies: 'Política de cookies' };
  private emptyForm() { return { correo: '', nombre: '', documento: '', telefono: '', pedido: '', comentario: '', solucionSolicitada: '', gestion: 'ENVIO' }; }
  isForm(): boolean { return ['ayuda', 'envios', 'reclamo'].includes(this.panel()); }
  open(panel: Panel, event: Event): void {
    this.opener = event.currentTarget as HTMLElement;
    this.panel.set(panel); this.form = this.emptyForm(); this.supportForm?.resetForm(this.form); this.error.set(''); this.receipt.set('');
    this.dialog.nativeElement.showModal();
  }
  close(): void {
    if (this.busy()) return;
    this.dialog.nativeElement.close(); this.opener?.focus();
  }
  cancel(event: Event): void { event.preventDefault(); this.close(); }
  backdrop(event: MouseEvent): void { if (event.target === this.dialog.nativeElement) { const r = this.dialog.nativeElement.getBoundingClientRect(); if (event.clientX < r.left || event.clientX > r.right || event.clientY < r.top || event.clientY > r.bottom) this.close(); } }
  whatsapp(): string {
    const message = this.panel() === 'envios' ? 'Hola, quisiera coordinar un envío o un cambio de producto.' : this.panel() === 'reclamo' ? 'Hola, necesito orientación sobre una reclamación.' : 'Hola, necesito ayuda con Laure Perfumería.';
    return 'https://wa.me/51982511116?text=' + encodeURIComponent(message);
  }
  submit(ngForm: NgForm): void {
    if (this.busy() || this.receipt()) return;
    this.error.set('');
    if (ngForm.invalid || this.form.comentario.trim().length < 10 || (this.panel() === 'reclamo' && (!this.form.nombre.trim() || !this.form.documento.trim() || this.form.solucionSolicitada.trim().length < 10))) {
      ngForm.control.markAllAsTouched(); this.error.set(this.panel() === 'reclamo' ? 'Revisa los campos obligatorios. El detalle y la solución solicitada deben tener al menos 10 caracteres.' : 'Revisa el correo y escribe un comentario de al menos 10 caracteres.'); return;
    }
    const tipo = this.panel() === 'ayuda' ? 'AYUDA' : this.panel() === 'reclamo' ? 'RECLAMO' : this.form.gestion;
    const { gestion, ...fields } = this.form;
    const body = { ...fields, correo: fields.correo.trim(), tipo };
    this.busy.set(true);
    this.http.post<{codigo: string}>('/api/atencion/solicitudes', body)
      .pipe(finalize(() => this.busy.set(false))).subscribe({
        next: data => this.receipt.set(data.codigo),
        error: err => this.error.set(err.error?.mensaje || (err.error?.errores ? 'Revisa el correo y los campos del formulario.' : 'No pudimos registrar la solicitud. Tu texto se conserva; inténtalo nuevamente.')),
      });
  }
}

