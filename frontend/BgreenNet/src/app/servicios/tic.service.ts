import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  TicActividad,
  TicCronogramaImportResponse,
  TicCronogramaItem,
  TicResumen,
  TicValidarEntradaRequest,
  TipoCronogramaTic
} from '../models/tic/tic-actividad.model';

@Injectable({
  providedIn: 'root'
})
export class TicService {
  private baseUrl = `${environment.apiUrl}/api/tic`;

  constructor(private http: HttpClient) {}

  getActividades(tipo?: string, estado?: string, busqueda?: string): Observable<TicActividad[]> {
    let params = new HttpParams();
    if (tipo && tipo !== 'TODOS') {
      params = params.set('tipo', tipo);
    }
    if (estado && estado !== 'TODOS') {
      params = params.set('estado', estado);
    }
    if (busqueda && busqueda.trim()) {
      params = params.set('busqueda', busqueda.trim());
    }
    return this.http.get<TicActividad[]>(`${this.baseUrl}/actividades`, { params });
  }

  getActividadPorId(id: number): Observable<TicActividad> {
    return this.http.get<TicActividad>(`${this.baseUrl}/actividades/${id}`);
  }

  crearActividad(actividad: TicActividad): Observable<TicActividad> {
    return this.http.post<TicActividad>(`${this.baseUrl}/actividades`, actividad);
  }

  actualizarActividad(id: number, actividad: TicActividad): Observable<TicActividad> {
    return this.http.put<TicActividad>(`${this.baseUrl}/actividades/${id}`, actividad);
  }

  eliminarActividad(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/actividades/${id}`);
  }

  validarEntrada(entradaId: number, payload: TicValidarEntradaRequest): Observable<TicActividad> {
    return this.http.put<TicActividad>(`${this.baseUrl}/entradas/${entradaId}/validar`, payload);
  }

  getResumen(anio?: number, mes?: number): Observable<TicResumen> {
    let params = new HttpParams();
    if (anio) {
      params = params.set('anio', anio.toString());
    }
    if (mes) {
      params = params.set('mes', mes.toString());
    }
    return this.http.get<TicResumen>(`${this.baseUrl}/resumen`, { params });
  }

  // =========================================================================
  // CRONOGRAMA TIC (TAREAS Y DESARROLLO)
  // =========================================================================

  getCronogramaItems(
    tipo: TipoCronogramaTic,
    estado?: string,
    prioridad?: string,
    busqueda?: string
  ): Observable<TicCronogramaItem[]> {
    let params = new HttpParams().set('tipo', tipo);
    if (estado && estado !== 'TODOS') {
      params = params.set('estado', estado);
    }
    if (prioridad && prioridad !== 'TODOS') {
      params = params.set('prioridad', prioridad);
    }
    if (busqueda && busqueda.trim()) {
      params = params.set('busqueda', busqueda.trim());
    }
    return this.http.get<TicCronogramaItem[]>(`${this.baseUrl}/cronograma`, { params });
  }

  crearCronogramaItem(item: TicCronogramaItem): Observable<TicCronogramaItem> {
    return this.http.post<TicCronogramaItem>(`${this.baseUrl}/cronograma`, item);
  }

  actualizarCronogramaItem(id: number, item: TicCronogramaItem): Observable<TicCronogramaItem> {
    return this.http.put<TicCronogramaItem>(`${this.baseUrl}/cronograma/${id}`, item);
  }

  eliminarCronogramaItem(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/cronograma/${id}`);
  }

  importarCronogramaExcel(
    tipo: TipoCronogramaTic,
    items: TicCronogramaItem[],
    reemplazar: boolean,
    usuario?: string
  ): Observable<TicCronogramaImportResponse> {
    let params = new HttpParams()
      .set('tipo', tipo)
      .set('reemplazar', String(reemplazar));
    if (usuario) {
      params = params.set('usuario', usuario);
    }
    return this.http.post<TicCronogramaImportResponse>(
      `${this.baseUrl}/cronograma/importar`,
      items,
      { params }
    );
  }
}
