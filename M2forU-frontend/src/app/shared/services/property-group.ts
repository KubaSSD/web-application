import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { GroupData } from '../models/general.model';
import { ApiResponse, GroupsApiResponse, PropertiesApiResponse } from '../models/apiResponse.model';

@Injectable({
  providedIn: 'root',
})
export class PropertyGroupService {
  http = inject(HttpClient);

  addGroup(groupData: GroupData): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${environment.apiUrl}/groups`, groupData);
  }

  getGroups(): Observable<GroupsApiResponse> {
    return this.http.get<GroupsApiResponse>(`${environment.apiUrl}/groups`);
  }

  addToGroup(propertyId: number | undefined, groupId: number | undefined): Observable<ApiResponse> {
    return this.http.put<ApiResponse>(
      `${environment.apiUrl}/groups/properties/${propertyId}/assign/${groupId}`,
      {}
    );
  }

  removeFromGroup(id: number | undefined): Observable<ApiResponse> {
    return this.http.delete<ApiResponse>(`${environment.apiUrl}/groups/properties/${id}/remove`);
  }

  getGroupProperties(groupId: number): Observable<PropertiesApiResponse> {
    return this.http.get<PropertiesApiResponse>(
      `${environment.apiUrl}/groups/${groupId}/properties`
    );
  }

  deleteGroup(id: number | undefined): Observable<ApiResponse> {
    return this.http.delete<ApiResponse>(`${environment.apiUrl}/groups/${id}`);
  }
}
