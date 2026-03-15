import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import {
  faCheckCircle,
  faMoneyBillWave,
  faExclamationCircle,
} from '@fortawesome/free-solid-svg-icons';
import { catchError } from 'rxjs';
import { PaymentService } from '../../../shared/services/payment';
import { PaymentWithId } from '../../../shared/models/payment.model';
import { PaymentApiResponse } from '../../../shared/models/apiResponse.model';

@Component({
  selector: 'app-upcoming-payments-dialog',
  standalone: true,
  imports: [CommonModule, MatDialogModule, FontAwesomeModule],
  templateUrl: './upcomings-payments.html',
  styleUrl: './upcomings-payments.css',
})
export class UpcomingPayments implements OnInit {
  readonly dialogRef = inject(MatDialogRef<UpcomingPayments>);
  private paymentService = inject(PaymentService);
  private data = inject(MAT_DIALOG_DATA);

  faCheck = faCheckCircle;
  faMoney = faMoneyBillWave;
  faAlert = faExclamationCircle;

  payments: PaymentWithId[] = [];
  isLoading = true;

  ngOnInit() {
    if (this.data?.propertyId) {
      this.getPayments(this.data.propertyId);
    } else {
      console.error('Błąd: Nie przekazano ID mieszkania do dialogu!');
      this.isLoading = false;
    }
  }

  getPayments(id: number) {
    this.paymentService
      .getPayments(id)
      .pipe(
        catchError((error) => {
          this.onGetPaymentsError(error);
          return [];
        })
      )
      .subscribe((response: PaymentApiResponse) => this.getPaymentsCallback(response));
  }

  getPaymentsCallback(response?: PaymentApiResponse) {
    if (response?.errorCode === 0) {
      this.payments = response.payments;
    }
  }

  onGetPaymentsError(error?: any) {
    console.error('Błąd pobierania opłat', error);
  }

  makePayment(payment: PaymentWithId) {
    if (!payment.id) {
      console.error('Błąd: Płatność nie ma ID!');
      return;
    }
    console.log('Płacę za rachunek o ID:', payment.id);
    payment.paid = true;
  }

  close() {
    this.dialogRef.close();
  }

  isOverdue(date: Date | string): boolean {
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    return new Date(date) < today;
  }

  isUpcoming(date: Date | string): boolean {
    const paymentDate = new Date(date);
    const today = new Date();
    today.setHours(0, 0, 0, 0);

    const nextWeek = new Date(today);
    nextWeek.setDate(today.getDate() + 7);

    return paymentDate >= today && paymentDate <= nextWeek;
  }
}
