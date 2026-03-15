import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse, AlertsApiResponse } from '../models/apiResponse.model';
import { CreateAlertRequest, AlertStatus } from '../models/alert.model';

@Injectable({
  providedIn: 'root',
})
export class AlertService {

  http = inject(HttpClient);

  createAlert(propertyId: number, alertData: CreateAlertRequest): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${environment.apiUrl}/properties/${propertyId}/alerts`, alertData);
  }

  getAlerts(propertyId: number): Observable<AlertsApiResponse> {
    return this.http.get<AlertsApiResponse>(`${environment.apiUrl}/properties/${propertyId}/alerts`);
  }

  updateStatus(alertId: number, status: AlertStatus): Observable<ApiResponse> {
    return this.http.patch<ApiResponse>(`${environment.apiUrl}/alerts/${alertId}/status`, {}, {
        params: { status: status }
    });
  }
}