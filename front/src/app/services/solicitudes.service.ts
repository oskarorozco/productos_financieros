import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface CrearSolicitudPayload {
  numeroDocumentoCliente: string;
  codigoProducto: string;
  montoInicial: number;
  moneda: 'COP' | 'USD';
}

export interface SolicitudItem {
  id: number;
  numeroDocumentoCliente: string;
  codigoProducto: string;
  montoInicial: number;
  moneda: 'COP' | 'USD';
  estado: 'PENDIENTE' | 'APROBADA' | 'RECHAZADA';
  motivoRechazo: string | null;
}

@Injectable({ providedIn: 'root' })
export class SolicitudesService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/v1/solicitudes';

  crearSolicitud(payload: CrearSolicitudPayload) {
    return this.http.post<SolicitudItem>(this.baseUrl, payload);
  }

  listarSolicitudesPorCliente(documento: string) {
    return this.http.get<SolicitudItem[]>(`${this.baseUrl}/cliente/${documento}`);
  }

  aprobarSolicitud(id: number) {
    return this.http.patch<SolicitudItem>(`${this.baseUrl}/${id}/aprobar`, {});
  }
}
