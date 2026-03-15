import { Component, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { faArrowLeft, faFileArrowDown, faTrash } from '@fortawesome/free-solid-svg-icons';
import { FileService } from '../../shared/services/file';
import { catchError } from 'rxjs';
import { ErrorService } from '../../shared/services/error';
import { ApiResponse, DocumentsApiResponse } from '../../shared/models/apiResponse.model';
import { DocumentData } from '../../shared/models/general.model';
import { DatePipe } from '@angular/common';

@Component({
  selector: 'app-dossier',
  imports: [FontAwesomeModule, DatePipe],
  templateUrl: './dossier.html',
  styleUrl: './dossier.css',
})
export class Dossier {
  route = inject(ActivatedRoute);
  router = inject(Router);
  fileService = inject(FileService);
  errorService = inject(ErrorService);

  faArrowLeft = faArrowLeft;
  faDownload = faFileArrowDown;
  faTrash = faTrash;

  id: number = 0;
  selectedFile: File | null = null;
  documents: DocumentData[] = [];

  ngOnInit() {
    this.route.queryParams.subscribe((params) => {
      this.id = params['id'];
      this.getDocuments(this.id);
    });
  }

  getDocuments(id: number) {
    this.fileService
      .getDocuments(id)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd pobierania dokumentów', error);
          return [];
        })
      )
      .subscribe((response: DocumentsApiResponse) => this.getDocumentsCallback(response));
  }

  getDocumentsCallback(response?: DocumentsApiResponse) {
    if (response?.errorCode == 0) {
      this.documents = response.documents;
      console.log(this.documents);
    }
  }

  onFileSelected(event: Event) {
    const element = event.target as HTMLInputElement;
    const fileList: FileList | null = element.files;

    if (fileList && fileList.length > 0) {
      this.selectedFile = fileList[0];
      console.log('Wybrano:', this.selectedFile.name);
    }
  }

  addDocument() {
    if (this.selectedFile) {
      this.fileService
        .addDocument(this.id, this.selectedFile)
        .pipe(
          catchError((error) => {
            this.errorService.onError('Błąd dodawania dokumentu', error);
            return [];
          })
        )
        .subscribe((response: ApiResponse) => this.addDocumentCallback(response));
    }
  }

  addDocumentCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      console.log('udało się dodać');

      this.selectedFile = null;
      const input = document.getElementById('fileInput') as HTMLInputElement;
      if (input) input.value = '';

      this.getDocuments(this.id);
    }
  }

  deleteDocument(id: number) {
    this.fileService
      .deleteDocument(id)
      .pipe(
        catchError((error) => {
          this.errorService.onError('Błąd usuwania dokumentu', error);
          return [];
        })
      )
      .subscribe((response: ApiResponse) => this.deleteDocumentCallback(response));
  }

  async downloadDocument(url: string, name: string) {
    const res = await fetch('http://localhost:8080' + url);
    const blob = await res.blob();

    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = name;
    link.click();
  }

  deleteDocumentCallback(response?: ApiResponse) {
    if (response?.errorCode == 0) {
      console.log('test');
      this.getDocuments(this.id);
    }
  }

  goBack() {
    this.router.navigate(['/housing/info'], {
      queryParams: {
        id: this.id,
      },
    });
  }
}
