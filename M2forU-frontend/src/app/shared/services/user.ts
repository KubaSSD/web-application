import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { UserApiResponse } from '../models/apiResponse.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class UserService {

  http = inject(HttpClient);

  getMyData(){
    return this.http.get<UserApiResponse>(`${environment.apiUrl}/users/me`);
  }

}
