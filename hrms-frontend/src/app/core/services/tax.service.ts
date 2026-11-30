import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface TaxDeclaration {
  id?: number;
  financialYear: string;
  selectedRegime: 'OLD' | 'NEW';
  grossAnnualSalary: number;
  standardDeduction: number;
  section80c: number;
  section80d: number;
  hraAnnualRentPaid: number;
  hraExemptionCalculated: number;
  landlordPan?: string;
  homeLoanInterest24b: number;
  nps80ccd1b: number;
  totalOldRegimeDeductions: number;
  taxableIncomeOldRegime: number;
  taxableIncomeNewRegime: number;
  estimatedTaxOldRegime: number;
  estimatedTaxNewRegime: number;
  taxSavedWithOldRegime: number;
  recommendedRegime: 'OLD' | 'NEW';
  submissionStatus: 'DRAFT' | 'SUBMITTED' | 'VERIFIED';
}

@Injectable({
  providedIn: 'root'
})
export class TaxService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/tax`;

  getDeclaration(financialYear: string = '2026-2027'): Observable<any> {
    return this.http.get(`${this.baseUrl}/declaration?financialYear=${financialYear}`);
  }

  saveDeclaration(declaration: Partial<TaxDeclaration>): Observable<any> {
    return this.http.post(`${this.baseUrl}/declaration`, declaration);
  }
}
