import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiResponse, ReviewsApiResponse } from '../models/apiResponse.model';
import { environment } from '../../../environments/environment';
import { Review } from '../models/review.model';

@Injectable({
  providedIn: 'root',
})
export class ReviewService {

  http = inject(HttpClient)

  addReview(propertyId: number, reviewData: Review): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${environment.apiUrl}/properties/${propertyId}/reviews`, reviewData);
  }

  getReviews(propertyId: number): Observable<ReviewsApiResponse> {
    return this.http.get<ReviewsApiResponse>(`${environment.apiUrl}/properties/${propertyId}/reviews`);
  }

}
