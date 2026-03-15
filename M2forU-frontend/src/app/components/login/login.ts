import { Component, inject } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';

import { Router, RouterLink } from '@angular/router';
import { LoginData } from '../../shared/models/auth.model';
import { AuthService } from '../../shared/services/auth';
import { StorageService } from '../../shared/services/storage';
import { catchError } from 'rxjs';
import { ApiResponse } from '../../shared/models/apiResponse.model';

@Component({
  selector: 'app-login',
  imports: [FormsModule, CommonModule, RouterLink, ReactiveFormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  errorMessage?: string = '';

  authService = inject(AuthService);
  storageService = inject(StorageService)
  router = inject(Router);
  fb = inject(FormBuilder);

  loginForm = this.fb.nonNullable.group({
    email: ['', Validators.required],
    password:['', Validators.required]
  });

  get email() {
    return this.loginForm.get('email');
  }

  get password() {
    return this.loginForm.get('password');
  }

  onLogin(){
    const loginData: LoginData = this.loginForm.getRawValue();

    this.authService.login(loginData)
      .pipe(catchError(error => {
        this.onLoginError(error)
        return [];
      }))
      .subscribe((response: any) => this.loginCallback(response));
  }

  loginCallback(response?: any){
    if(response?.errorCode == 0){
      this.storageService.saveToken(response.token)
      this.router.navigate(['/housing']);
    }
  }

  onLoginError(error?: any) {
    console.error("Błąd logowania", error);
    this.errorMessage = 'Niepoprawna nazwa użytkownika lub hasło.';
  }
}
