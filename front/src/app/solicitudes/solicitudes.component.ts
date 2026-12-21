import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { SolicitudItem, SolicitudesService } from '../services/solicitudes.service';

@Component({
  selector: 'app-solicitudes',
  standalone: true,
  imports: [ReactiveFormsModule, RouterModule],
  templateUrl: './solicitudes.component.html',
  styleUrl: './solicitudes.component.scss',
})
export class SolicitudesComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly solicitudesService = inject(SolicitudesService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  readonly auth = inject(AuthService);

  readonly solicitudes = signal<SolicitudItem[]>([]);
  readonly resultado = signal<SolicitudItem | null>(null);
  readonly buscado = signal(false);
  readonly error = signal<string | null>(null);

  readonly solicitudForm = this.fb.nonNullable.group({
    numeroDocumentoCliente: ['', Validators.required],
    codigoProducto: ['', Validators.required],
    montoInicial: [0, [Validators.required, Validators.min(0)]],
    moneda: this.fb.nonNullable.control<'COP' | 'USD'>('COP'),
  });

  readonly filtroForm = this.fb.nonNullable.group({
    numeroDocumento: ['', Validators.required],
  });

  ngOnInit(): void {
    const params = this.route.snapshot.queryParamMap;
    const codigo = params.get('codigo');
    const moneda = params.get('moneda');
    const monto = params.get('monto');

    if (codigo) {
      this.solicitudForm.patchValue({
        codigoProducto: codigo,
        moneda: moneda === 'USD' ? 'USD' : 'COP',
        montoInicial: monto ? Number(monto) : 0,
      });
    }
  }

  enviarSolicitud(): void {
    if (this.solicitudForm.invalid) {
      return;
    }
    this.error.set(null);
    this.resultado.set(null);

    this.solicitudesService.crearSolicitud(this.solicitudForm.getRawValue()).subscribe({
      next: (res) => this.resultado.set(res),
      error: (err) =>
        this.error.set(err.error?.error ?? 'Error al registrar la solicitud'),
    });
  }

  buscar(): void {
    if (this.filtroForm.invalid) {
      return;
    }
    const documento = this.filtroForm.getRawValue().numeroDocumento.trim();
    this.error.set(null);

    this.solicitudesService.listarSolicitudesPorCliente(documento).subscribe({
      next: (lista) => {
        this.solicitudes.set(lista);
        this.buscado.set(true);
      },
      error: (err) => {
        this.buscado.set(true);
        this.error.set(err.error?.error ?? 'No se pudieron consultar las solicitudes');
      },
    });
  }

  aprobar(id: number): void {
    this.error.set(null);
    this.solicitudesService.aprobarSolicitud(id).subscribe({
      next: (actualizada) => {
        this.solicitudes.update((lista) =>
          lista.map((item) => (item.id === actualizada.id ? actualizada : item))
        );
      },
      error: (err) =>
        this.error.set(err.error?.error ?? 'No se pudo aprobar la solicitud'),
    });
  }

  cerrarSesion(): void {
    this.auth.logout().subscribe({
      next: () => this.router.navigate(['/login']),
    });
  }
}
