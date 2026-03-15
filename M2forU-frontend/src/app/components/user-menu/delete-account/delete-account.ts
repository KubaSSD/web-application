import { Component } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { AuthService } from '../../../shared/services/auth';
import { Router } from '@angular/router';
import { StorageService } from '../../../shared/services/storage';


@Component({
  selector: 'app-delete-account',
  standalone: true,
  imports: [
    MatButtonModule,
    MatDialogModule
  ],
  templateUrl: './delete-account.html',
  styleUrls: ['./delete-account.css']
})
export class DeleteAccount {

  constructor(public dialogRef: MatDialogRef<DeleteAccount>,
    private authService: AuthService,
    private router: Router,
    private storageService: StorageService,
  ) {}

  onCancel(): void {
    this.dialogRef.close(false);
  }

  onSubmit() {
      this.authService.deleteAccount().subscribe({
        next: (response) => {
          console.log('Usuwanie powiodło się', response);
          this.dialogRef.close(true);
          this.storageService.logout();
          this.router.navigate(['/login']);
        },
        error: (err) => {
          console.error('Błąd usuwania:', err);
        }
      });
    }
  }