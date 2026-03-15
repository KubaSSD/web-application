import { HttpErrorResponse } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { ControlEvent } from '@angular/forms';

@Injectable({
  providedIn: 'root',
})
export class ErrorService {

  onError(text: string, error: HttpErrorResponse){
    console.error(text, error);
  }

}
