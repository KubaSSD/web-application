import { Component, signal } from '@angular/core';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { AuthService } from '../../../shared/services/auth';
import { ChangePasswordRequest } from '../../../shared/models/auth.model';

@Component({
  selector: 'app-change-password',
  standalone: true,
  imports: [
    MatInputModule,
    MatButtonModule,
    MatFormFieldModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatIconModule
  ],
  templateUrl: './change-password.html',
  styleUrls: ['./change-password.css']
})
export class ChangePassword {
  passwordForm: FormGroup;

  hideOld = signal(true);
  hideNew = signal(true);
  errorMessage = signal('');

  constructor(
    private fb: FormBuilder,
    private dialogRef: MatDialogRef<ChangePassword>,
    private authService: AuthService
  ) {
    this.passwordForm = this.fb.group({
      oldPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, Validators.minLength(6)]]
    });
  }

  toggleOld(event: MouseEvent) {
    this.hideOld.set(!this.hideOld());
    event.stopPropagation();
  }

  toggleNew(event: MouseEvent) {
    this.hideNew.set(!this.hideNew());
    event.stopPropagation();
  }

  onSubmit() {
    this.errorMessage.set('');

    if (this.passwordForm.valid) {
      const formValues = this.passwordForm.getRawValue();

      const requestData = {
        currPassword: formValues.oldPassword,
        newPassword: formValues.newPassword
      };

      console.log('Wysyłanie...', requestData);

      this.authService.changePassword(requestData).subscribe({
        next: (response) => {
          console.log('Hasło zmienione!', response);
          this.dialogRef.close(true);
        },
        error: (err) => {
          console.error('Błąd zmiany hasła:', err);
          this.errorMessage.set('Nie udało się zmienić hasła. Sprawdź stare hasło.');
        }
      });
    }
  }

  onCancel() {
    this.dialogRef.close();
  }
}