import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';

export interface ProductoItem {
  codigo: string;
  nombre: string;
  tipo: string;
  descripcion: string;
  tasaInteresAnual: number;
  montoMinimoApertura: number;
  moneda: 'COP' | 'USD';
  estado: 'ACTIVO' | 'INACTIVO';
}

export interface RegistrarProductoPayload {
  codigo: string;
  nombre: string;
  tipo: string;
  descripcion: string;
  tasaInteresAnual: number;
  montoMinimoApertura: number;
  moneda: 'COP' | 'USD';
  estado: 'ACTIVO' | 'INACTIVO';
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
}

@Injectable({ providedIn: 'root' })
export class ProductoService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/v1/productos';

  listarProductosActivos(page = 0, size = 20) {
    const params = new HttpParams()
      .set('estado', 'ACTIVO')
      .set('page', page)
      .set('size', size);
    return this.http.get<PageResponse<ProductoItem>>(this.baseUrl, { params });
  }

  registrarProducto(payload: RegistrarProductoPayload) {
    return this.http.post<ProductoItem>(this.baseUrl, payload);
  }

  desactivarProducto(codigo: string) {
    return this.http.patch<ProductoItem>(`${this.baseUrl}/${codigo}/desactivar`, {});
  }
}
