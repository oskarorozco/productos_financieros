import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { ProductoItem, ProductoService } from '../services/producto.service';

@Component({
  selector: 'app-producto',
  standalone: true,
  imports: [ReactiveFormsModule, RouterModule],
  templateUrl: './producto.component.html',
  styleUrl: './producto.component.scss',
})
export class ProductoComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly productoService = inject(ProductoService);
  private readonly router = inject(Router);
  readonly auth = inject(AuthService);

  readonly productos = signal<ProductoItem[]>([]);
  readonly mostrarFormulario = signal(false);
  readonly productoCreado = signal<ProductoItem | null>(null);
  readonly error = signal<string | null>(null);

  readonly productoForm = this.fb.nonNullable.group({
    codigo: ['', Validators.required],
    nombre: ['', Validators.required],
    tipo: ['CDT', Validators.required],
    descripcion: [''],
    tasaInteresAnual: [0, [Validators.required, Validators.min(0), Validators.max(100)]],
    montoMinimoApertura: [0, [Validators.required, Validators.min(0)]],
    moneda: this.fb.nonNullable.control<'COP' | 'USD'>('COP'),
    estado: this.fb.nonNullable.control<'ACTIVO' | 'INACTIVO'>('ACTIVO'),
  });

  ngOnInit(): void {
    this.cargarProductos();
  }

  cargarProductos(): void {
    this.productoService.listarProductosActivos().subscribe({
      next: (res: any) => {
        const lista = Array.isArray(res)
          ? res
          : res?.content ?? res?.items ?? res?.contenido ?? res?.productos ?? res?.data ?? [];
        this.productos.set(lista);
      },
      error: (err) => {
        this.error.set(err.error?.error ?? 'No se pudo cargar el listado de productos');
      },
    });
  }

  alternarFormulario(): void {
    this.error.set(null);
    this.mostrarFormulario.update((abierto) => !abierto);
  }

  crearProducto(): void {
    if (this.productoForm.invalid) {
      return;
    }
    this.error.set(null);
    this.productoCreado.set(null);

    this.productoService.registrarProducto(this.productoForm.getRawValue()).subscribe({
      next: (creado) => {
        this.productoCreado.set(creado);
        this.productoForm.reset({
          codigo: '',
          nombre: '',
          tipo: 'CDT',
          descripcion: '',
          tasaInteresAnual: 0,
          montoMinimoApertura: 0,
          moneda: 'COP',
          estado: 'ACTIVO',
        });
        this.mostrarFormulario.set(false);
        this.cargarProductos();
      },
      error: (err) =>
        this.error.set(err.error?.error ?? 'No se pudo registrar el producto'),
    });
  }

  irASolicitar(producto: ProductoItem): void {
    this.router.navigate(['/solicitudes'], {
      queryParams: {
        codigo: producto.codigo,
        moneda: producto.moneda,
        monto: producto.montoMinimoApertura,
      },
    });
  }

  desactivar(codigo: string): void {
    this.error.set(null);
    this.productoService.desactivarProducto(codigo).subscribe({
      next: () => this.cargarProductos(),
      error: (err) =>
        this.error.set(err.error?.error ?? 'No se pudo desactivar el producto'),
    });
  }

  cerrarSesion(): void {
    this.auth.logout().subscribe({
      next: () => this.router.navigate(['/login']),
    });
  }
}
