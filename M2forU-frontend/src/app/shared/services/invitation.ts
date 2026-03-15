import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { ApiResponse, InvitationsApiResponse } from '../models/apiResponse.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class InvitationService {
  http = inject(HttpClient);

  sendInvitation(propertyId: Number | undefined) {
    return this.http.post<ApiResponse>(`${environment.apiUrl}/invitations/apply`, {
      propertyId: propertyId,
    });
  }

  getInvitations(id: number) {
    return this.http.get<InvitationsApiResponse>(
      `${environment.apiUrl}/invitations/property/${id}`
    );
  }

  acceptInvitation(id: number) {
    return this.http.patch<ApiResponse>(`${environment.apiUrl}/invitations/${id}/accept`, {});
  }

  rejectInvitation(id: number) {
    return this.http.patch<ApiResponse>(`${environment.apiUrl}/invitations/${id}/reject`, {});
  }

  deleteInvitation(id: number) {
    return this.http.delete<ApiResponse>(`${environment.apiUrl}/invitations/${id}`);
  }
}
