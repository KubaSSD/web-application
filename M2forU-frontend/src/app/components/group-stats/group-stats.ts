import { Component, inject } from '@angular/core';
import { AppChart } from '../chart/chart';
import { ChartData } from '../../shared/models/general.model';
import { HousingService } from '../../shared/services/housing';
import { ErrorService } from '../../shared/services/error';
import { Property } from '../../shared/models/property.model';
import { catchError } from 'rxjs';
import { PaymentApiResponse, PropertiesApiResponse } from '../../shared/models/apiResponse.model';
import { ActivatedRoute } from '@angular/router';
import { PropertyGroupService } from '../../shared/services/property-group';
import { PaymentService } from '../../shared/services/payment';
import { Payment } from '../../shared/models/payment.model';

@Component({
  selector: 'app-group-stats',
  imports: [AppChart],
  templateUrl: './group-stats.html',
  styleUrl: './group-stats.css',
})
export class GroupStats {
  groupService = inject(PropertyGroupService);
  errorService = inject(ErrorService);
  route = inject(ActivatedRoute);
  paymentService = inject(PaymentService);

  datasets: ChartData[] = [];
  properties: Property[] = [];
  allPayments: Payment[] = [];
  groupId: number = 0;

  ngOnInit() {
    this.route.queryParams.subscribe((params) => {
      this.groupId = params['groupId'];
      this.getGroupProperties();
    });
  }

  getGroupProperties() {
    this.groupService
      .getGroupProperties(this.groupId)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd pobierania danych', error);
          return [];
        })
      )
      .subscribe((response: PropertiesApiResponse) => this.getGroupPropertiesCallback(response));
  }

  getGroupPropertiesCallback(response?: PropertiesApiResponse) {
    if (response?.errorCode == 0) {
      this.properties = response?.properties;
      console.log(this.properties);
      this.properties.forEach((prop) => {
        this.getPayments(prop.id);
      });
    }
  }

  getPayments(id: number | undefined) {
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
      this.allPayments.push(...response.payments);
      this.createDataSet();
    }
  }

  createDataSet() {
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

    this.allPayments.forEach((payment) => {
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
}
