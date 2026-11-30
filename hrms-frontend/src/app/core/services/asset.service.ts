import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CompanyAsset {
  id: number;
  assetTag: string;
  name: string;
  category: string;
  serialNumber: string;
  assignedToId?: number;
  assignedToName?: string;
  assignedToCode?: string;
  assignedToDept?: string;
  allocatedDate?: string;
  returnDate?: string;
  status: 'AVAILABLE' | 'ALLOCATED' | 'MAINTENANCE' | 'RETIRED';
  conditionState: string;
  specifications?: string;
  notes?: string;
  createdAt: string;
}

export interface CreateAssetRequest {
  assetTag: string;
  name: string;
  category: string;
  serialNumber: string;
  specifications?: string;
  conditionState?: string;
  notes?: string;
}

export interface AllocateAssetRequest {
  assetId: number;
  employeeId: number;
  allocatedDate?: string;
  notes?: string;
}

export interface ReturnAssetRequest {
  assetId: number;
  returnDate?: string;
  conditionState?: string;
  notes?: string;
}

@Injectable({
  providedIn: 'root'
})
export class AssetService {
  private baseUrl = 'http://localhost:8080/api/assets';

  constructor(private http: HttpClient) {}

  getMyAssets(): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/my-assets`);
  }

  getAllAssets(category?: string, status?: string): Observable<any> {
    let params = new HttpParams();
    if (category && category !== 'ALL') params = params.set('category', category);
    if (status && status !== 'ALL') params = params.set('status', status);
    return this.http.get<any>(this.baseUrl, { params });
  }

  createAsset(req: CreateAssetRequest): Observable<any> {
    return this.http.post<any>(this.baseUrl, req);
  }

  allocateAsset(req: AllocateAssetRequest): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/allocate`, req);
  }

  returnAsset(req: ReturnAssetRequest): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/return`, req);
  }

  deleteAsset(id: number): Observable<any> {
    return this.http.delete<any>(`${this.baseUrl}/${id}`);
  }
}
