import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { TestDrive } from '../models/test-drive.model';
@Injectable({providedIn: 'root'})
export class TestDriveService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/test-drives';
  disponibilidade(carroId: number, data: string) { return this.http.get<string[]>(`${this.base}/disponibilidade`, {params: {carroId, data}}); }
  agendar(carroId: number, dataHora: string) { return this.http.post<TestDrive>(this.base, {carroId, dataHora}); }
  meus() { return this.http.get<TestDrive[]>(`${this.base}/meus`); }
  listar(data: string, carroId: string) {
    let params = new HttpParams();
    if (data) params = params.set('data', data);
    if (carroId) params = params.set('carroId', carroId);
    return this.http.get<TestDrive[]>(this.base, {params});
  }
  cancelar(id: number) { return this.http.patch<TestDrive>(`${this.base}/${id}/cancelar`, {}); }
  realizar(id: number) { return this.http.patch<TestDrive>(`${this.base}/${id}/realizar`, {}); }
}
