import { Component, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { faArrowLeft, faFileArrowDown, faTrash } from '@fortawesome/free-solid-svg-icons';
import { PhotoData } from '../../shared/models/general.model';
import { ErrorService } from '../../shared/services/error';
import { FileService } from '../../shared/services/file';
import { catchError, concatMap } from 'rxjs';
import { ApiResponse, PhotosApiResponse } from '../../shared/models/apiResponse.model';

@Component({
  selector: 'app-gallery',
  imports: [FontAwesomeModule],
  templateUrl: './gallery.html',
  styleUrl: './gallery.css',
})
export class Gallery {
  router = inject(Router);
  route = inject(ActivatedRoute);
  fileService = inject(FileService);
  errorService = inject(ErrorService);

  faArrowLeft = faArrowLeft;
  faDownload = faFileArrowDown;
  faTrash = faTrash;

  id: number = 0;
  selectedFile: File | null = null;
  photos: PhotoData[] = [];

  ngOnInit() {
    this.route.queryParams.subscribe((params) => {
      this.id = params['id'];
      this.getPhotos(this.id);
    });
  }

  getPhotos(id: number) {
    this.fileService
      .getPhotos(id)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd pobierania zdjęć', error);
          return [];
        })
      )
      .subscribe((response: PhotosApiResponse) => this.getPhotosCallback(response));
  }

  getPhotosCallback(response?: PhotosApiResponse) {
    if (response?.errorCode == 0) {
      this.photos = response.images;
    }
  }

  addPhoto() {
    if (this.selectedFile) {
      this.fileService
        .addPhoto(this.id, this.selectedFile)
        .pipe(
          catchError((error) => {
            this.errorService.onError('Błąd dodawania zdjęcia', error);
            return [];
          })
        )
        .subscribe((response: ApiResponse) => this.addPhotoCallback(response));
    }
  }

  addPhotoCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      console.log('udało się dodać');

      this.selectedFile = null;
      const input = document.getElementById('fileInput') as HTMLInputElement;
      if (input) input.value = '';

      this.getPhotos(this.id);
    }
  }

  deletePhoto(id: number) {
    this.fileService
      .deletePhoto(id)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd usuwania zdjęcia', error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.deletePhotoCallback(response));
  }

  deletePhotoCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      this.getPhotos(this.id);
    }
  }

  onFileSelected(event: Event) {
    const element = event.target as HTMLInputElement;
    const fileList: FileList | null = element.files;

    if (fileList && fileList.length > 0) {
      this.selectedFile = fileList[0];

      if (!this.selectedFile.type.startsWith('image/')) {
        console.error('Wybrano nieprawidłowy format pliku!!!');

        element.value = '';
        this.selectedFile = null;
        return;
      }
    }
  }

  async downloadPhoto(url: string) {
    const res = await fetch('http://localhost:8080' + url);
    const blob = await res.blob();

    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = url.slice(8);
    link.click();
  }

  goBack() {
    this.router.navigate(['/housing/info'], {
      queryParams: {
        id: this.id,
      },
    });
  }
}
