import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';
import { Beneficio, Transferencia } from '../models/beneficio.model';

@Injectable({
  providedIn: 'root'
})
export class BeneficioService {
  private apiUrl = 'http://localhost:8080/api/v1/beneficios';

  constructor(private http: HttpClient) {
    console.log('BeneficioService inicializado');
  }

  getAll(): Observable<Beneficio[]> {
    console.log('Buscando todos os benefícios');
    return this.http.get<Beneficio[]>(this.apiUrl).pipe(
      tap(beneficios => console.log(`${beneficios.length} benefícios carregados`)),
      catchError(this.handleError)
    );
  }

  getById(id: number): Observable<Beneficio> {
    console.log(`Buscando benefício ID: ${id}`);
    return this.http.get<Beneficio>(`${this.apiUrl}/${id}`).pipe(
      tap(beneficio => console.log(`Benefício carregado: ${beneficio.nome}`)),
      catchError(this.handleError)
    );
  }

  create(beneficio: Beneficio): Observable<Beneficio> {
    console.log('Criando benefício:', beneficio);
    return this.http.post<Beneficio>(this.apiUrl, beneficio).pipe(
      tap(created => console.log(`Benefício criado com ID: ${created.id}`)),
      catchError(this.handleError)
    );
  }

  update(id: number, beneficio: Beneficio): Observable<Beneficio> {
    console.log(`Atualizando benefício ID: ${id}`, beneficio);
    return this.http.put<Beneficio>(`${this.apiUrl}/${id}`, beneficio).pipe(
      tap(() => console.log(`Benefício ${id} atualizado com sucesso`)),
      catchError(this.handleError)
    );
  }

  delete(id: number): Observable<void> {
    console.log(`Removendo benefício ID: ${id}`);
    return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(
      tap(() => console.log(`Benefício ${id} removido com sucesso`)),
      catchError(this.handleError)
    );
  }

  transfer(transferencia: Transferencia): Observable<void> {
    console.log('Realizando transferência:', transferencia);
    return this.http.post<void>(`${this.apiUrl}/transferir`, transferencia).pipe(
      tap(() => console.log('Transferência realizada com sucesso')),
      catchError(this.handleError)
    );
  }

  private handleError(error: HttpErrorResponse) {
    let errorMessage = 'Ocorreu um erro desconhecido';

    if (error.error instanceof ErrorEvent) {
      console.error('Erro do cliente:', error.error.message);
      errorMessage = `Erro: ${error.error.message}`;
    } else {
      console.error(`Erro do servidor: ${error.status}`, error.error);
      if (error.error && error.error.message) {
        errorMessage = error.error.message;
      } else if (typeof error.error === 'string') {
        errorMessage = error.error;
      } else if (error.status === 0) {
        errorMessage = 'Não foi possível conectar ao servidor';
      } else {
        errorMessage = `Erro ${error.status}: ${error.message}`;
      }
    }

    return throwError(() => new Error(errorMessage));
  }
}

