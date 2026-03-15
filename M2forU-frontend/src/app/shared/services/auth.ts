
import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { LoginData, RegisterData, UserData, ChangePasswordRequest } from '../models/auth.model';
import { environment } from '../../../environments/environment';
import { ApiResponse, UserApiResponse } from '../models/apiResponse.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  http = inject(HttpClient)

  login(request: LoginData): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${environment.apiUrl}/auth/login`, request);
  }

  register(request: RegisterData): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${environment.apiUrl}/auth/register`, request);
  }

  getUserData(): Observable<UserApiResponse> {
    return this.http.get<UserApiResponse>(`${environment.apiUrl}/users/me`);
  }

  changePassword(request: ChangePasswordRequest): Observable<ApiResponse> {
    return this.http.patch<ApiResponse>(`${environment.apiUrl}/users/change-password`, request);
  }

  deleteAccount(): Observable<ApiResponse>{
    return this.http.delete<ApiResponse>(`${environment.apiUrl}/users/delete-account`);
  }
}