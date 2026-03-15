import { Component, inject, OnInit } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService } from '../../shared/services/auth';
import { RegisterData } from '../../shared/models/auth.model';
import { catchError } from 'rxjs';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './register.html',
  styleUrls: ['./register.css']
})
export class Register implements OnInit {

  fb = inject(FormBuilder)
  router = inject(Router)
  authService = inject(AuthService)

  registerForm = this.fb.group({
    firstName: ['', Validators.required],
    lastName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
  });
  errorMessage: string = '';

  get firstName() {
    return this.registerForm.get('firstName');
  }

  get lastName() {
    return this.registerForm.get('lastName');
  }

  get email() {
    return this.registerForm.get('email');
  }

  get password() {
    return this.registerForm.get('password');
  }

  ngOnInit(): void {
  }

  onSubmit(): void {
    this.errorMessage = '';

    if (this.registerForm.valid) {
      const registrationData: RegisterData= {
        email: this.email?.value || null,
        password: this.password?.value || null,
        firstName: this.firstName?.value || null,
        lastName: this.lastName?.value || null,
      };

      this.authService.register(registrationData)
        .pipe(catchError(error => {
          this.onRegisterError(error)
          return []
        }))
        .subscribe(response => this.onRegisterCallback(response))
    } else {
      this.errorMessage = 'Uzupełnij poprawnie wszystkie pola.';
      this.registerForm.markAllAsTouched();
    }
  }

  onRegisterCallback(response?: any){
    if(response?.errorCode == 0){

      alert('Rejestracja udana! Możesz się zalogować.');
      this.router.navigate(['/login']);
    }
  }

  onRegisterError(error?: any){
    this.errorMessage = 'Rejestracja nie powiodła się. Sprawdź, czy email nie jest zajęty.';
    console.error("Błąd Rejestracji:", error);
  }
}