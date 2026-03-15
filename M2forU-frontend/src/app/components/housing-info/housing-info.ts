import { AfterViewInit, Component, ElementRef, inject, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { HousingService } from '../../shared/services/housing';
import { catchError } from 'rxjs';
import {
  ApiResponse,
  InvitationsApiResponse,
  PaymentApiResponse,
  PropertyApiResponse,
  UserApiResponse,
} from '../../shared/models/apiResponse.model';
import { Property } from '../../shared/models/property.model';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import {
  faPlus,
  faArrowLeft,
  faCheck,
  faXmark,
  faPenToSquare,
  faTrash,
  faExclamationTriangle,
  faCalendar,
} from '@fortawesome/free-solid-svg-icons';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Payment } from '../../shared/models/payment.model';
import { PaymentService } from '../../shared/services/payment';
import { ErrorService } from '../../shared/services/error';
import { AlertService } from '../../shared/services/alert';
import { Alert } from '../../shared/models/alert.model';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { AlertsList } from './alerts-info/alerts-info';
import { Clipboard } from '@angular/cdk/clipboard';
import { UserService } from '../../shared/services/user';
import { User } from '../../shared/models/user.model';
import { AppChart } from '../chart/chart';
import { ChartData, InvitationData } from '../../shared/models/general.model';
import { id } from 'zod/v4/locales';
import { Calendar } from '../calendar-event/calendar-event';
import { InvitationService } from '../../shared/services/invitation';
import { FileService } from '../../shared/services/file';

declare var bootstrap: any;

@Component({
  selector: 'app-housing-info',
  imports: [FontAwesomeModule, ReactiveFormsModule, CommonModule, MatDialogModule, AppChart],
  templateUrl: './housing-info.html',
  styleUrl: './housing-info.css',
})
export class HousingInfo implements AfterViewInit {
  @ViewChild('paymentModalElement') paymentModalElement!: ElementRef;
  @ViewChild('mailModalElement') mailModalElement!: ElementRef;
  @ViewChild('textToCopy') textAreaRef!: ElementRef<HTMLTextAreaElement>;

  router = inject(Router);
  route = inject(ActivatedRoute);
  housingService = inject(HousingService);
  paymentService = inject(PaymentService);
  errorService = inject(ErrorService);
  alertService = inject(AlertService);
  fb = inject(FormBuilder);
  dialog = inject(MatDialog);
  clipboard = inject(Clipboard);
  userService = inject(UserService);
  invitationService = inject(InvitationService);
  fileService = inject(FileService);

  faPlus = faPlus;
  faArrowLeft = faArrowLeft;
  faCheck = faCheck;
  faReject = faXmark;
  faEdit = faPenToSquare;
  faTrash = faTrash;
  faAlert = faExclamationTriangle;
  faCalendar = faCalendar;

  paymentForm = this.fb.nonNullable.group({
    amount: [undefined as unknown as number, Validators.required],
    date: [new Date(), Validators.required],
    type: ['woda', Validators.required],
  });

  id: number = -1;
  paymentId: number | undefined = 0;
  editModal: boolean = false;
  copied: boolean = false;
  labels: string[] = [];
  invitations: InvitationData[] = [];
  datasets: ChartData[] = [];
  payments: Payment[] = [];
  paymentsText: string = '';

  newAlertsCount: number = 0;

  owner: User = {
    firstName: '',
    lastName: '',
    email: '',
  };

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
    tenantEmail: '',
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
      this.id = params['id'];
      this.getOwnerData();
      this.getPropertyData(this.id);
      this.checkAlertsCount(this.id);
    });
  }

  ngAfterViewInit() {
    if (this.paymentModalElement) {
      this.paymentModalElement.nativeElement.addEventListener('hidden.bs.modal', () => {
        this.paymentForm.reset();
        this.editModal = false;
      });
    }

    if (this.mailModalElement) {
      this.mailModalElement.nativeElement.addEventListener('hidden.bs.modal', () => {
        this.textAreaRef.nativeElement.value = this.paymentsText;
      });
    }
  }

  getOwnerData() {
    this.userService
      .getMyData()
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd pobierania danych użytkownika', error);
          return [];
        })
      )
      .subscribe((response: UserApiResponse) => this.getOwnerDataCallback(response));
  }

  getOwnerDataCallback(response?: UserApiResponse) {
    if (response?.errorCode == 0) {
      this.owner = response.user;
    }
  }

  goBack() {
    this.router.navigate(['/housing'], { queryParams: { view: 'owner' } });
  }

  getPropertyData(id: number) {
    this.housingService
      .getPropertyData(id)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd pobierania danych', error);
          return [];
        })
      )
      .subscribe((response: PropertyApiResponse) => this.getPropertyDataCallback(response));
  }

  getPropertyDataCallback(response?: PropertyApiResponse) {
    if (response?.errorCode == 0) {
      this.property = response?.property;
      console.log('Dane o mieszkaniu: ', this.property);
      this.getPayments(this.id);
      this.getInvitations(this.id);
    }
  }

  addPayment() {
    const propertyData: Payment = {
      amount: Number(this.amount?.value),
      type: this.type!.value,
      date: new Date(this.date!.value),
      paid: false,
    };

    this.paymentService
      .addPayment(this.id, propertyData)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd dodawania płatności', error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.addPaymentCallback(response));
  }

  addPaymentCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      this.getPayments(this.id);
      console.log('Dane dodane poprawnie');
    }
  }

  getPayments(id: number) {
    this.paymentService
      .getPayments(id)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd pobierania opłat', error);
          return [];
        })
      )
      .subscribe((response: PaymentApiResponse) => this.getPaymentsCallback(response));
  }

  getPaymentsCallback(response?: PaymentApiResponse) {
    if (response?.errorCode == 0) {
      this.payments = response.payments;
      this.paymentsText =
        'Dzień dobry,\n\nproszę o jak najszybsze uregulowanie następujących płatności:\n';
      this.payments.forEach((payment) => {
        this.paymentsText += '- ' + payment.type + ': ' + payment.amount + 'zł \n';
      });
      this.paymentsText += '\nPozdrawiam,\n' + this.owner.firstName + ' ' + this.owner.lastName;

      const today = new Date();
      const Months: Record<string, number> = {};
      const data: Record<string, number[]> = {
        czynsz: new Array(12).fill(0),
        woda: new Array(12).fill(0),
        prąd: new Array(12).fill(0),
        gaz: new Array(12).fill(0),
        ogrzewanie: new Array(12).fill(0),
        inne: new Array(12).fill(0),
      };
      const colors: Record<string, string> = {
        czynsz: '#3ca872',
        woda: '#42A5F5',
        prąd: '#f1ee07',
        gaz: '#f89130',
        ogrzewanie: '#c24242',
        inne: '#50357c',
      };

      for (let i = 11; i >= 0; i--) {
        const date = new Date(today.getFullYear(), today.getMonth() - i, 1);
        Months[date.toLocaleDateString('pl-PL')] = 11 - i;
      }

      this.payments.forEach((payment) => {
        if (payment.paid) {
          const payDate = new Date(payment.date);
          payDate.setDate(1);
          data[payment.type][Months[payDate.toLocaleDateString('pl-PL')]] += payment.amount;
        }
      });

      this.datasets = [];
      Object.keys(data).forEach((key) => {
        const type_data: ChartData = {
          data: data[key],
          label: key,
          backgroundColor: colors[key],
          stack: key == 'czynsz' ? 'a' : 'b',
        };
        this.datasets.push(type_data);
      });
    }
  }

  getInvitations(id: number) {
    this.invitationService
      .getInvitations(id)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd pobierania próśb', error);
          return [];
        })
      )
      .subscribe((response: InvitationsApiResponse) => this.getInvitationsCallback(response));
  }

  getInvitationsCallback(response?: InvitationsApiResponse) {
    if (response?.errorCode == 0) {
      this.invitations = response.invitations;
      console.log('Prośby: ', this.invitations);
    }
  }

  activate() {
    this.housingService
      .activate(this.id, !this.property.active)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Nie udało się zmienić statusu mieszkania', error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.activateCallback(response));
  }

  activateCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      this.property.active = !this.property.active;
    }
  }

  accept(id: number) {
    this.invitationService
      .acceptInvitation(id)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Nie udało się zaakceptować zaproszenia', error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.acceptCallback(response));
  }

  acceptCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      this.getInvitations(this.id);
      this.getPropertyData(this.id);
    }
  }

  deleteInvitation(id: number) {
    this.invitationService
      .deleteInvitation(id)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Nie udało się odrzucić zaproszenia', error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.deleteInvitationCallback(response));
  }

  deleteInvitationCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      this.getInvitations(this.id);
    }
  }

  deleteTenant() {
    this.property.tenantEmail = null;
    this.housingService
      .editProperty(this.property.id, this.property)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Nie udało się usunąć lokatora', error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.deleteTenantCallback(response));
  }

  deleteTenantCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      console.log('udało się zwolnić mieszkanie');
    }
  }

  editPayment() {
    const payment: Payment = {
      amount: this.amount!.value,
      date: this.date!.value,
      type: this.type!.value,
      paid: false,
      id: this.paymentId,
    };

    this.paymentService
      .updatePayment(payment)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Nie udało się zmodyfikować zapłaty', error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.editPaymentCallback(response));
  }

  fillData(payment: Payment) {
    this.paymentForm.patchValue({
      amount: payment.amount,
      date: payment.date,
      type: payment.type,
    });
    this.editModal = true;
    this.paymentId = payment.id;
    const modal = new bootstrap.Modal(this.paymentModalElement.nativeElement);
    modal.show();
  }

  deletePayment(id: number | undefined) {
    this.paymentService
      .deletePayment(id)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Nie udało się usunąć zapłaty', error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.deletePaymentCallback(response));
  }

  deletePaymentCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      this.getPayments(this.id);
    }
  }

  editPaymentCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      this.getPayments(this.id);
    }
  }

  checkAlertsCount(id: number) {
    this.alertService.getAlerts(id).subscribe({
      next: (response) => {
        if (response.errorCode === 0) {
          this.newAlertsCount = response.alerts.filter((a) => a.status === 'NEW').length;
        }
      },
      error: (err) => console.error('Błąd pobierania alertów', err),
    });
  }

  openMail() {
    this.copied = false;
    const modal = new bootstrap.Modal(this.mailModalElement.nativeElement);
    modal.show();
  }

  copyContent(text: String) {
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard
        .writeText(text.toString())
        .then(() => {
          this.copied = true;
        })
        .catch((err) => {
          console.error('Błąd kopiowania:', err);
        });
    } else {
      const success = this.clipboard.copy(text.toString());
      if (success) {
        this.copied = true;
      }
    }
  }

  openAlertsDialog() {
    const dialogRef = this.dialog.open(AlertsList, {
      width: '600px',
      autoFocus: false,
      data: { propertyId: this.id },
    });

    dialogRef.afterClosed().subscribe(() => {
      this.checkAlertsCount(this.id);
    });
  }

  getMonths() {
    const labels: string[] = [];
    const today = new Date();

    for (let i = 11; i >= 0; i--) {
      const d = new Date(today.getFullYear(), today.getMonth() - i, 1);
      const label = d.toLocaleString('pl-PL', { month: 'long', year: 'numeric' });
      labels.push(label.charAt(0).toUpperCase() + label.slice(1));
    }

    return labels;
  }

  goTo(address: string) {
    this.router.navigate([`/housing/${address}`], {
      queryParams: {
        id: this.property.id,
      },
    });
  }

  openCalendar() {
    this.dialog.open(Calendar, {
      width: '800px',
      autoFocus: false,
      data: {
        propertyId: this.id,
        isOwner: true,
      },
    });
  }
}
