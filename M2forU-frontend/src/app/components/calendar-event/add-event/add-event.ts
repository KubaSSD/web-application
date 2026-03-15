import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatDialogRef, MatDialogModule, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { faCalendarPlus } from '@fortawesome/free-solid-svg-icons';

@Component({
  selector: 'app-add-event-dialog',
  standalone: true,
  imports: [CommonModule, MatDialogModule, ReactiveFormsModule, FontAwesomeModule],
  templateUrl: './add-event.html',
  styleUrl: './add-event.css'
})
export class AddEventToCalendar implements OnInit {

  readonly dialogRef = inject(MatDialogRef<AddEventToCalendar>);
  private fb = inject(FormBuilder);

  private data = inject(MAT_DIALOG_DATA);

  faCalendarPlus = faCalendarPlus;

  eventForm = this.fb.nonNullable.group({
    title: ['', Validators.required],
    eventDate: ['', Validators.required],
    description: ['']
  });

  ngOnInit() {
    if (this.data?.date) {
      const dateObj = new Date(this.data.date);
      const dateStr = this.formatDate(dateObj);

      this.eventForm.patchValue({
        eventDate: dateStr
      });

      this.eventForm.controls.eventDate.disable();
    }
  }

  private formatDate(date: Date): string {
    const year = date.getFullYear();
    const month = ('0' + (date.getMonth() + 1)).slice(-2);
    const day = ('0' + date.getDate()).slice(-2);
    return `${year}-${month}-${day}`;
  }

  close() {
    this.dialogRef.close();
  }

  submit() {
    if (this.eventForm.valid || this.eventForm.controls.eventDate.disabled) {
      this.dialogRef.close(this.eventForm.getRawValue());
    }
  }
}