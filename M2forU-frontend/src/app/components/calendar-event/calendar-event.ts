import { Component, inject, OnInit, ViewEncapsulation, ViewChild, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogModule, MatDialog } from '@angular/material/dialog';
import { MatDatepickerModule, MatCalendar } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatCardModule } from '@angular/material/card';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { faTrash, faPlus, faCalendarAlt } from '@fortawesome/free-solid-svg-icons';
import { catchError } from 'rxjs';
import { EventsService } from '../../shared/services/events';
import { CalendarEvent } from '../../shared/models/calendar-events.model';
import { AddEventToCalendar } from '../calendar-event/add-event/add-event';
import { ErrorService } from '../../shared/services/error';
import { ApiResponse, EventsApiResponse } from '../../shared/models/apiResponse.model';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-calendar-dialog',
  standalone: true,
  imports: [
    CommonModule,
    MatDialogModule,
    MatDatepickerModule,
    MatNativeDateModule,
    MatCardModule,
    FontAwesomeModule,
    MatButtonModule,
    MatIconModule
  ],
  templateUrl: './calendar-event.html',
  styleUrls: ['./calendar-event.css'],
  encapsulation: ViewEncapsulation.None
})
export class Calendar implements OnInit {

  readonly dialogRef = inject(MatDialogRef<Calendar>);
  private calendarService = inject(EventsService);
  private errorService = inject(ErrorService);
  private dialog = inject(MatDialog);
  private cd = inject(ChangeDetectorRef);

  data = inject(MAT_DIALOG_DATA);

  @ViewChild(MatCalendar) calendar!: MatCalendar<Date>;

  events: CalendarEvent[] = [];
  selectedDate: Date | null = new Date();
  selectedDayEvents: CalendarEvent[] = [];

  faTrash = faTrash;
  faPlus = faPlus;
  faCalendar = faCalendarAlt;

  ngOnInit() {
    if (this.data?.propertyId) {
      this.loadEvents();
    }
  }

  loadEvents() {
    this.calendarService.getCalendarEvents(this.data.propertyId)
      .pipe(catchError(error => {
        this.errorService.onError("Błąd pobierania kalendarza", error);
        return [];
      }))
      .subscribe((response: EventsApiResponse) => this.loadEventsCallback(response));
  }

  loadEventsCallback(response?: EventsApiResponse) {
    if (response?.errorCode === 0) {
       this.events = response.events;
       this.updateSelectedDayEvents();

       this.dateClass = (date: Date) => {
         const hasEvent = this.events.some(e => this.isSameDay(new Date(e.eventDate), date));
         return hasEvent ? 'event-date' : '';
       };

       if (this.calendar) {
         this.calendar.updateTodaysDate();
         this.cd.detectChanges();
       }
    }
  }

  dateClass = (date: Date): string => {
    const hasEvent = this.events.some(e => this.isSameDay(new Date(e.eventDate), date));
    return hasEvent ? 'event-date' : '';
  };

  onDateSelected(date: Date | null) {
    this.selectedDate = date;
    this.updateSelectedDayEvents();
  }

  updateSelectedDayEvents() {
    if (!this.selectedDate) return;

    this.selectedDayEvents = this.events.filter(e =>
      this.isSameDay(new Date(e.eventDate), this.selectedDate!)
    );
  }

  isSameDay(d1: Date, d2: Date): boolean {
    return d1.getFullYear() === d2.getFullYear() &&
           d1.getMonth() === d2.getMonth() &&
           d1.getDate() === d2.getDate();
  }

  openAddEventDialog() {
    const dialogRef = this.dialog.open(AddEventToCalendar, {
      width: '400px',
      autoFocus: false,
      data: { date: this.selectedDate }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        const newEvent: CalendarEvent = {
          title: result.title,
          description: result.description,
          eventDate: new Date(result.eventDate),
        };
        this.addEvent(newEvent);
      }
    });
  }

  addEvent(event: CalendarEvent) {
    this.calendarService.addCalendarEvent(this.data.propertyId, event)
      .pipe(catchError(error => {
        this.errorService.onError("Błąd dodawania wydarzenia", error);
        return [];
      }))
      .subscribe((response: ApiResponse) => this.addEventCallback(response));
  }

  addEventCallback(response?: ApiResponse) {
    if (response?.errorCode === 0) {
      this.loadEvents();
    }
  }

  deleteEvent(eventId: number) {
    if(confirm("Czy na pewno usunąć to wydarzenie?")) {
      this.calendarService.deleteCalendarEvent(eventId)
        .pipe(catchError(error => {
          this.errorService.onError("Błąd usuwania wydarzenia", error);
          return [];
        }))
        .subscribe((response: ApiResponse) => this.deleteEventCallback(response));
    }
  }

  deleteEventCallback(response?: ApiResponse) {
    if (response?.errorCode === 0) {
      this.loadEvents();
    }
  }

  close() {
    this.dialogRef.close();
  }
}