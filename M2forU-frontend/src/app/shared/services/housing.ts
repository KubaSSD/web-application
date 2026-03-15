import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Property } from '../models/property.model';
import { Observable } from 'rxjs';
import { ApiResponse, PropertiesApiResponse, PropertyApiResponse } from '../models/apiResponse.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class HousingService {
  http = inject(HttpClient)

  getRentedProperties(): Observable<PropertiesApiResponse> {
    return this.http.get<PropertiesApiResponse>(`${environment.apiUrl}/properties/rented`);
  }

  getOwnedProperties(): Observable<PropertiesApiResponse> {
    return this.http.get<PropertiesApiResponse>(`${environment.apiUrl}/properties/owned`);
  }

  getPropertyData(id: number): Observable<PropertyApiResponse> {
    return this.http.get<PropertyApiResponse>(`${environment.apiUrl}/properties/${id}`);
  }

  editProperty(id: number | undefined, propertyData: Property): Observable<ApiResponse> {
    return this.http.put<ApiResponse>(`${environment.apiUrl}/properties/${id}`, propertyData);
  }

  addProperty(propertyData: Property): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${environment.apiUrl}/properties`, propertyData);
  }

  deleteProperty(id: number){
    return this.http.delete<ApiResponse>(`${environment.apiUrl}/properties/${id}`);
  }

  getAdvertisements(){
    return this.http.get<PropertiesApiResponse>(`${environment.apiUrl}/properties/search`);
  }

  activate(id: number, act: boolean){
    return this.http.patch<ApiResponse>(`${environment.apiUrl}/properties/${id}/active`, {active: act});
  }
  promote(id: number): Observable<ApiResponse>{
    return this.http.patch<ApiResponse>(`${environment.apiUrl}/properties/${id}/promote`, null);
  }
  addToFavorite(id: number | undefined){
    return this.http.post<ApiResponse>(`${environment.apiUrl}/properties/${id}/favorite`, {});
  }

  getFavorites(){
    return this.http.get<PropertiesApiResponse>(`${environment.apiUrl}/properties/favorites`);
  }
}
