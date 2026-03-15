import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { faCheck, faExclamationTriangle, faSpinner, faEye } from '@fortawesome/free-solid-svg-icons';
import { AlertService } from '../../../shared/services/alert';
import { Alert } from '../../../shared/models/alert.model';

@Component({
  selector: 'app-alerts-info',
  standalone: true,
  imports: [CommonModule, MatDialogModule, FontAwesomeModule],
  templateUrl: './alerts-info.html',
  styleUrl: './alerts-info.css'
})
export class AlertsList implements OnInit {

  readonly dialogRef = inject(MatDialogRef<AlertsList>);
  private alertService = inject(AlertService);
  private data = inject(MAT_DIALOG_DATA);

  alerts: Alert[] = [];
  isLoading = true;

  faCheck = faCheck;
  faAlert = faExclamationTriangle;
  faSpinner = faSpinner;
  faEye = faEye;

  ngOnInit() {
    if (this.data?.propertyId) {
      this.loadAlerts(this.data.propertyId);
    }
  }

  loadAlerts(propertyId: number) {
    this.isLoading = true;
    this.alertService.getAlerts(propertyId).subscribe({
      next: (response) => {
        if (response.errorCode === 0) {
          this.alerts = response.alerts.filter(a =>
            a.status === 'NEW' || a.status === 'IN_PROGRESS'
          );
          this.alerts.sort((a, b) => {
             if (a.status === 'NEW' && b.status !== 'NEW') return -1;
             if (a.status !== 'NEW' && b.status === 'NEW') return 1;
             return 0;
          });
        }
        this.isLoading = false;
      },
      error: (err) => {
        console.error(err);
        this.isLoading = false;
      }
    });
  }

  markAsRead(alert: Alert) {
    this.alertService.updateStatus(alert.id, 'IN_PROGRESS').subscribe({
      next: () => {
        alert.status = 'IN_PROGRESS';
      },
      error: () => window.alert('Błąd połączenia.')
    });
  }

  resolveAlert(alert: Alert) {
    if (confirm('Czy na pewno zakończyć to zgłoszenie? Zniknie ono z listy.')) {
      this.alertService.updateStatus(alert.id, 'RESOLVED').subscribe({
        next: () => {
          this.alerts = this.alerts.filter(a => a.id !== alert.id);
        },
        error: () => window.alert('Błąd połączenia.')
      });
    }
  }

  close() {
    this.dialogRef.close(true);
  }
}