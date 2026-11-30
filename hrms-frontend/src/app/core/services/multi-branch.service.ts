import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CurrencyRateItem {
  id: number;
  currencyCode: string;
  currencyName: string;
  symbol: string;
  exchangeRateToInr: number;
  updatedAt: string;
}

export interface ConvertCurrencyResponse {
  sourceAmount: number;
  fromCurrency: string;
  toCurrency: string;
  convertedAmount: number;
  exchangeRateUsed: number;
}

@Injectable({
  providedIn: 'root'
})
export class MultiBranchService {
  private apiUrl = 'http://localhost:8080/api/branches';

  constructor(private http: HttpClient) {}

  getCurrencies(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/currencies`);
  }

  convert(amount: number, fromCurrency: string, toCurrency: string): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/convert`, { amount, fromCurrency, toCurrency });
  }
}
