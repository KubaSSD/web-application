import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';

@Component({
  selector: 'app-rate-flat',
  standalone: true,
  imports: [CommonModule, MatDialogModule, FormsModule, FontAwesomeModule],
  templateUrl: './rate-flat.html',
  styleUrl: './rate-flat.css'
})
export class RateFlat {

  readonly dialogRef = inject(MatDialogRef<RateFlat>);

  selectedRating: number = 0;
  comment: string = '';
  ratingOptions = [1, 2, 3, 4, 5];

  setRating(score: number) {
    this.selectedRating = score;
  }

  close() {
    this.dialogRef.close();
  }

  submit() {
    this.dialogRef.close({
      rating: this.selectedRating,
      comment: this.comment
    });
  }
}