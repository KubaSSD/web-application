import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { faExclamationTriangle } from '@fortawesome/free-solid-svg-icons';

@Component({
  selector: 'app-add-alert',
  standalone: true,
  imports: [CommonModule, MatDialogModule, ReactiveFormsModule, FontAwesomeModule],
  templateUrl: './add-alert.html',
  styleUrl: './add-alert.css'
})
export class CreateAlert {

  readonly dialogRef = inject(MatDialogRef<CreateAlert>);
  private fb = inject(FormBuilder);

  faAlert = faExclamationTriangle;

  alertForm = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.minLength(3)]],
    description: ['', [Validators.required]]
  });

  close() {
    this.dialogRef.close();
  }

  submit() {
    if (this.alertForm.valid) {
      this.dialogRef.close(this.alertForm.getRawValue());
    }
  }
}