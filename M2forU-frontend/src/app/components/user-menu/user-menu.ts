import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService } from '../../shared/services/auth';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { UserData } from '../../shared/models/auth.model';
import { StorageService } from '../../shared/services/storage';

import { MatDividerModule } from '@angular/material/divider';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { ChangePassword } from './change-password/change-password';
import { DeleteAccount } from './delete-account/delete-account';

@Component({
  selector: 'app-user-settings',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatListModule,
    MatDividerModule,
    MatDialogModule
  ],
  templateUrl: './user-menu.html',
  styleUrls: ['./user-menu.css']
})
export class UserMenu implements OnInit {


  user = {
    firstName: '',
    lastName: '',
    avatarUrl: null
  };

  constructor(
    private authService: AuthService,
    private router: Router,
    private storageService: StorageService,
    private dialog: MatDialog
  ) {}

ngOnInit(): void {
    this.authService.getUserData().subscribe({
      next: (response: any) => {
        console.log("Dane użytkownika pobrane:", response);

        if (response.user) {
            this.user.firstName = response.user.firstName;
            this.user.lastName = response.user.lastName;
        } else {
        }
      },
      error: (err) => {
        console.error("Nie udało się pobrać danych użytkownika", err);

      }
    });
  }

  get formattedName(): string {
    if (!this.user.lastName) return this.user.firstName;
    return `${this.user.firstName} ${this.user.lastName.charAt(0)}.`;
  }


  onChangePassword() {
    this.dialog.open(ChangePassword, {
      width: '400px',
      autoFocus: false
    });
  }

  onLogout() {
    this.storageService.logout();
    this.router.navigate(['/login']);
  }

  onDeleteAccount(){
    this.dialog.open(DeleteAccount, {
      width: '400px',
      autoFocus: false
    });
  }
}

