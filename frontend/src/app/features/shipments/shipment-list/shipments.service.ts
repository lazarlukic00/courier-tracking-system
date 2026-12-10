import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ShipmentSummaryResponse } from '../../../core/models/shipment.models';

@Injectable({ providedIn: 'root' })
export class ShipmentService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/shipments';

  getMyShipments(from?: string, to?: string): Observable<ShipmentSummaryResponse[]> {
    let params = new HttpParams();
    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);
    return this.http.get<ShipmentSummaryResponse[]>(this.baseUrl, { params });
  }
}