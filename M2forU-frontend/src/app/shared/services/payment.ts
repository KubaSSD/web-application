import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiResponse, PaymentApiResponse } from '../models/apiResponse.model';
import { environment } from '../../../environments/environment';
import { Payment } from '../models/payment.model';

@Injectable({
  providedIn: 'root',
})
export class PaymentService {
  http = inject(HttpClient);

  addPayment(propertyId: number, paymentData: Payment): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(
      `${environment.apiUrl}/properties/${propertyId}/payments`,
      paymentData
    );
  }

  getPayments(propertyId: number | undefined): Observable<PaymentApiResponse> {
    return this.http.get<PaymentApiResponse>(
      `${environment.apiUrl}/properties/${propertyId}/payments`
    );
  }

  deletePayment(paymentId: number | undefined) {
    return this.http.delete<ApiResponse>(`${environment.apiUrl}/payments/${paymentId}`);
  }

  updatePayment(payment: Payment) {
    return this.http.put<ApiResponse>(`${environment.apiUrl}/payments/${payment.id}`, payment);
  }
}
