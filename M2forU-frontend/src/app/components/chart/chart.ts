import { CommonModule } from '@angular/common';
import { Component, input, computed } from '@angular/core';
import {
  Chart,
  BarController,
  BarElement,
  CategoryScale,
  LinearScale,
  Tooltip,
  Legend,
  ChartConfiguration,
  ChartOptions
} from 'chart.js';
import { BaseChartDirective } from 'ng2-charts';
import { ChartData } from '../../shared/models/general.model';

Chart.register(
  BarController,
  BarElement,
  CategoryScale,
  LinearScale,
  Tooltip,
  Legend
);

@Component({
  selector: 'app-chart',
  imports: [CommonModule, BaseChartDirective],
  templateUrl: './chart.html',
  styleUrl: './chart.css',
})
export class AppChart {

  chart_labels = input<string[]>();
  chart_data = input<ChartData[]>();

  public barChartData = computed<ChartConfiguration<'bar'>['data']>(() => {
    const labels = this.chart_labels() || [];
    const datasets = this.chart_data() || [];

    return {
      labels: labels,
      datasets: datasets
    };
  });

  public barChartOptions: ChartOptions<'bar'> = {
    responsive: true,
    maintainAspectRatio: false,
    scales: {
      x: {
        stacked: true,
      },
      y: {
        stacked: true,
        beginAtZero: true
      }
    },
    plugins: {
      legend: {
        display: true
      }
    }
  };

  constructor() {
  }
}
