import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { FiltrosVeiculo, Veiculo, VeiculoRequest } from '../models/vehicle.model';

@Injectable({ providedIn: 'root' })
export class VeiculoService {
  private readonly http = inject(HttpClient);

  listar(filtros: FiltrosVeiculo = {}): Observable<Veiculo[]> {
    let params = new HttpParams();
    for (const [chave, valor] of Object.entries(filtros)) {
      if (valor !== undefined && valor !== null && `${valor}`.trim() !== '') params = params.set(chave, `${valor}`);
    }
    return this.http.get<Veiculo[]>('/api/carros', { params });
  }
  buscar(id: number): Observable<Veiculo> { return this.http.get<Veiculo>(`/api/carros/${id}`); }
  listarAdmin(): Observable<Veiculo[]> { return this.http.get<Veiculo[]>('/api/adm/carros'); }
  buscarAdmin(id: number): Observable<Veiculo> { return this.http.get<Veiculo>(`/api/adm/carros/${id}`); }
  fotoUrl(id: number): string { return `/api/carros/${id}/foto`; }

  criar(dados: VeiculoRequest, foto: File): Observable<Veiculo> {
    const multipart = new FormData();
    multipart.append('dados', new Blob([JSON.stringify(dados)], { type: 'application/json' }));
    multipart.append('foto', foto, foto.name);
    return this.http.post<Veiculo>('/api/carros', multipart);
  }
  atualizar(id: number, dados: VeiculoRequest): Observable<Veiculo> {
    return this.http.put<Veiculo>(`/api/carros/${id}`, dados);
  }
  trocarFoto(id: number, foto: File): Observable<Veiculo> {
    const multipart = new FormData();
    multipart.append('foto', foto, foto.name);
    return this.http.put<Veiculo>(`/api/carros/${id}/foto`, multipart);
  }
  desativar(id: number): Observable<void> { return this.http.delete<void>(`/api/carros/${id}`); }
}
