import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, of, tap } from 'rxjs';

export type RolUsuario = 'ADMIN' | 'ASESOR';

export interface LoginCredentials {
  username: string;
  password: string;
}

export interface UsuarioSesion {
  username: string;
  role: RolUsuario;
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly API_URL = 'http://localhost:8080/auth';

  private readonly usuarioSignal = signal<UsuarioSesion | null>(null);

  readonly usuario = this.usuarioSignal.asReadonly();
  readonly username = computed(() => this.usuarioSignal()?.username ?? null);
  readonly role = computed(() => this.usuarioSignal()?.role ?? null);
  readonly isAuthenticated = computed(() => this.usuarioSignal() !== null);
  readonly isAdmin = computed(() => this.role() === 'ADMIN');
  readonly isAsesor = computed(() => this.role() === 'ASESOR');

  login(credentials: LoginCredentials): Observable<UsuarioSesion> {
    return this.http
      .post<UsuarioSesion>(`${this.API_URL}/login`, credentials)
      .pipe(tap((sesion) => this.usuarioSignal.set(sesion)));
  }

  restaurarSesion(): Observable<UsuarioSesion | null> {
    return this.http.get<UsuarioSesion>(`${this.API_URL}/me`).pipe(
      tap((sesion) => this.usuarioSignal.set(sesion)),
      catchError(() => {
        this.usuarioSignal.set(null);
        return of(null);
      })
    );
  }

  logout(): Observable<void> {
    return this.http
      .post<void>(`${this.API_URL}/logout`, {})
      .pipe(tap(() => this.usuarioSignal.set(null)));
  }
}
