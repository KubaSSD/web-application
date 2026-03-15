import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse, EventsApiResponse } from '../models/apiResponse.model';
import { CalendarEvent } from '../models/calendar-events.model';

@Injectable({
  providedIn: 'root',
})
export class EventsService {

  http = inject(HttpClient);

  getCalendarEvents(propertyId: number): Observable<EventsApiResponse> {
    return this.http.get<EventsApiResponse>(`${environment.apiUrl}/properties/${propertyId}/calendar`);
  }

  addCalendarEvent(propertyId: number, eventData: CalendarEvent): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${environment.apiUrl}/properties/${propertyId}/calendar`, eventData);
  }

  deleteCalendarEvent(eventId: number): Observable<ApiResponse> {
    return this.http.delete<ApiResponse>(`${environment.apiUrl}/calendar/${eventId}`);
  }
}