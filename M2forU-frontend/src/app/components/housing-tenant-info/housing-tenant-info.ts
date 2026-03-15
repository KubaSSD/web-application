import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { catchError } from 'rxjs';
import {
  faArrowLeft,
  faImages,
  faFolderOpen,
  faMoneyBillWave,
  faStar,
  faExclamationCircle,
  faCalendar,
  faHistory,
} from '@fortawesome/free-solid-svg-icons';
import {
  ApiResponse,
  PaymentApiResponse,
  PropertyApiResponse,
} from '../../shared/models/apiResponse.model';
import { Property } from '../../shared/models/property.model';
import { Payment, PaymentWithId } from '../../shared/models/payment.model';
import { Review } from '../../shared/models/review.model';
import { HousingService } from '../../shared/services/housing';
import { PaymentService } from '../../shared/services/payment';
import { ReviewService } from '../../shared/services/review';
import { RateFlat } from './rate-flat/rate-flat';
import { UpcomingPayments } from './upcomings-payments/upcomings-payments';
import { CreateAlert } from './add-alert/add-alert';
import { AlertService } from '../../shared/services/alert';
import { CreateAlertRequest } from '../../shared/models/alert.model';
import { Calendar } from '../calendar-event/calendar-event';
import { FlatHistory } from '../flat-history/flat-history';

@Component({
  selector: 'app-housing-tenant-info',
  standalone: true,
  imports: [FontAwesomeModule, ReactiveFormsModule, MatDialogModule],
  templateUrl: './housing-tenant-info.html',
  styleUrl: './housing-tenant-info.css',
})
export class HousingTenantInfo implements OnInit {
  router = inject(Router);
  route = inject(ActivatedRoute);
  housingService = inject(HousingService);
  paymentService = inject(PaymentService);
  fb = inject(FormBuilder);
  dialog = inject(MatDialog);
  reviewService = inject(ReviewService);
  alertService = inject(AlertService);

  faArrowLeft = faArrowLeft;
  faImages = faImages;
  faFolderOpen = faFolderOpen;
  faMoneyBillWave = faMoneyBillWave;
  faStar = faStar;
  faAlert = faExclamationCircle;
  faCalendar = faCalendar;
  faHistory = faHistory;

  paymentForm = this.fb.nonNullable.group({
    amount: ['', Validators.required],
    date: ['', Validators.required],
    type: ['', Validators.required],
  });

  id: number = -1;

  payments: PaymentWithId[] = [];

  property: Property = {
    title: '',
    description: '',
    price: 0,
    area: 0,
    roomCount: 0,
    address: {
      city: '',
      street: '',
      zipCode: '',
      houseNumber: '',
    },
    active: false,
    promoted: false,
  };

  get amount() {
    return this.paymentForm.get('amount');
  }
  get date() {
    return this.paymentForm.get('date');
  }
  get type() {
    return this.paymentForm.get('type');
  }

  ngOnInit() {
    this.route.queryParams.subscribe((params) => {
      this.id = Number(params['id']);
      if (this.id) {
        this.getPropertyData(this.id);
        this.getPayments(this.id);
      }
    });
  }

  goBack() {
    this.router.navigate(['/housing'], { queryParams: { view: 'tenant' } });
  }

  getPropertyData(id: number) {
    this.housingService
      .getPropertyData(id)
      .pipe(
        catchError((error) => {
          this.onGetPropertyDataError(error);
          return [];
        })
      )
      .subscribe((response: PropertyApiResponse) => this.getPropertyDataCallback(response));
  }

  getPropertyDataCallback(response?: PropertyApiResponse) {
    if (response?.errorCode === 0) {
      this.property = response.property;
    }
  }

  onGetPropertyDataError(error?: any) {
    console.error('Błąd pobierania danych mieszkania', error);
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

  openRatingModal() {
    const dialogRef = this.dialog.open(RateFlat, {
      width: '500px',
      autoFocus: false,
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (result) {
        const reviewData: Review = {
          rating: Number(result.rating),
          comment: result.comment,
        };
        this.addReviewAction(reviewData);
      }
    });
  }

  addReviewAction(reviewData: Review) {
    this.reviewService
      .addReview(this.id, reviewData)
      .pipe(
        catchError((error) => {
          this.onAddReviewError(error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.addReviewCallback(response));
  }

  addReviewCallback(response?: ApiResponse) {
    if (response?.errorCode === 0) {
      alert('Dziękujemy za opinię!');
    } else {
      console.warn('Nie udało się dodać opinii:', response?.message);
    }
  }

  onAddReviewError(error?: any) {
    console.error('Błąd dodawania opinii', error);
  }

  openPaymentsModal() {
    this.dialog.open(UpcomingPayments, {
      width: '600px',
      autoFocus: false,
      data: {
        propertyId: this.id,
      },
    });
  }

  openAlertDialog() {
    const dialogRef = this.dialog.open(CreateAlert, {
      width: '500px',
      autoFocus: false,
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (result) {
        this.createAlertAction(result);
      }
    });
  }

  createAlertAction(data: CreateAlertRequest) {
    this.alertService
      .createAlert(this.id, data)
      .pipe(
        catchError((error) => {
          console.error('Błąd wysyłania zgłoszenia', error);
          alert('Nie udało się wysłać zgłoszenia.');
          return [];
        })
      )
      .subscribe((response: ApiResponse) => {
        if (response?.errorCode == 0) {
          alert('Zgłoszenie zostało wysłane do właściciela.');
        }
      });
  }

  openCalendar() {
    this.dialog.open(Calendar, {
      width: '800px',
      autoFocus: false,
      data: {
        propertyId: this.id,
        isOwner: false,
      },
    });
  }

  openHistoryDialog() {
    this.dialog.open(FlatHistory, {
      width: '600px',
      autoFocus: false,
      data: { propertyId: this.id },
    });
  }

  goTo(address: string) {
    this.router.navigate([`/housing/${address}`], {
      queryParams: {
        id: this.property.id,
      },
    });
  }
}
