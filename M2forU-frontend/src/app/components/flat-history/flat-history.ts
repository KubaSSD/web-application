import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { faHistory, faStar, faClipboardList, faCalendarCheck, faUser } from '@fortawesome/free-solid-svg-icons';
import { EventsService } from '../../shared/services/events';
import { ReviewService } from '../../shared/services/review';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

interface HistoryItem {
  date: Date;
  type: 'EVENT' | 'REVIEW';
  title?: string;
  description: string;
  rating?: number;
}

@Component({
  selector: 'app-flat-history',
  standalone: true,
  imports: [CommonModule, MatDialogModule, FontAwesomeModule],
  templateUrl: './flat-history.html',
  styleUrl: './flat-history.css'
})
export class FlatHistory implements OnInit {

  readonly dialogRef = inject(MatDialogRef<FlatHistory>);
  private eventsService = inject(EventsService);
  private reviewService = inject(ReviewService);
  private data = inject(MAT_DIALOG_DATA);

  historyList: HistoryItem[] = [];
  isLoading = true;

  faHistory = faHistory;
  faStar = faStar;
  faClipboardList = faClipboardList;
  faUser = faUser;

  ngOnInit() {
    if (this.data?.propertyId) {
      this.loadHistory(this.data.propertyId);
    }
  }

  loadHistory(propertyId: number) {
    this.isLoading = true;

    forkJoin({
      events: this.eventsService.getCalendarEvents(propertyId).pipe(
        catchError(err => {
          console.warn('Błąd wydarzeń:', err);
          return of({ errorCode: -1, events: [] } as any);
        })
      ),
      reviews: this.reviewService.getReviews(propertyId).pipe(
        catchError(err => {
          console.warn('Błąd opinii:', err);
          return of({ errorCode: -1, reviews: [] } as any);
        })
      )
    }).subscribe({
      next: (response: any) => {
        const unifiedList: HistoryItem[] = [];
        if (response.events && response.events.errorCode === 0) {
          (response.events.events || []).forEach((event: any) => {
            unifiedList.push({
              date: new Date(event.eventDate),
              type: 'EVENT',
              title: event.title,
              description: event.description || 'Brak opisu',
            });
          });
        }

        if (response.reviews && response.reviews.errorCode === 0) {
          (response.reviews.reviews || []).forEach((review: any) => {
            unifiedList.push({
              date: review.createdAt ? new Date(review.createdAt) : new Date(),
              type: 'REVIEW',
              title: 'Opinia Lokatora',
              description: review.comment,
              rating: review.rating
            });
          });
        }

        this.historyList = unifiedList.sort((a, b) => b.date.getTime() - a.date.getTime());
        this.isLoading = false;
      },
      error: (err) => {
        console.error("Krytyczny błąd pobierania historii", err);
        this.isLoading = false;
      }
    });
  }

  close() {
    this.dialogRef.close();
  }

  getRatingBadgeClass(rating?: number): string {
    if (!rating) return 'bg-secondary';

    if (rating >= 4) {
      return 'bg-green';
    } else if (rating >= 2) {
      return 'bg-yellow-custom';
    } else {
      return 'bg-red';
    }
  }
}