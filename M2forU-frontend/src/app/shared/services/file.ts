import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiResponse, DocumentsApiResponse, PhotosApiResponse } from '../models/apiResponse.model';
import { environment } from '../../../environments/environment';
import { Property } from '../models/property.model';
import PizZip from 'pizzip';
import Docxtemplater from 'docxtemplater';
import { User } from '../models/user.model';

@Injectable({
  providedIn: 'root',
})
export class FileService {
  http = inject(HttpClient);

  getDocuments(id: number): Observable<DocumentsApiResponse> {
    return this.http.get<DocumentsApiResponse>(`${environment.apiUrl}/properties/${id}/dossier`);
  }

  addDocument(id: number, file: File): Observable<ApiResponse> {
    const formData = new FormData();
    formData.append('file', file);

    return this.http.post<ApiResponse>(`${environment.apiUrl}/properties/${id}/dossier`, formData);
  }

  deleteDocument(id: number): Observable<ApiResponse> {
    return this.http.delete<ApiResponse>(`${environment.apiUrl}/properties/dossier/${id}`);
  }

  getPhotos(id: number) {
    return this.http.get<PhotosApiResponse>(`${environment.apiUrl}/properties/${id}/gallery`);
  }

  addPhoto(id: number, file: File): Observable<ApiResponse> {
    const formData = new FormData();
    formData.append('file', file);

    return this.http.post<ApiResponse>(`${environment.apiUrl}/properties/${id}/gallery`, formData);
  }

  deletePhoto(id: number): Observable<ApiResponse> {
    return this.http.delete<ApiResponse>(`${environment.apiUrl}/properties/gallery/${id}`);
  }

  async generateContract(property: Property, owner: User) {
    const res = await fetch('umowa.docx');
    const arrayBuffer = await res.arrayBuffer();
    const zip = new PizZip(arrayBuffer);

    const doc = new Docxtemplater(zip, {
      paragraphLoop: true,
      linebreaks: true,
    });

    const data = {
      name: owner.firstName,
      surname: owner.lastName,
      street: property.address.street,
      number: property.address.houseNumber,
      city: property.address.city,
      zipCode: property.address.zipCode,
      area: property.area,
      price: property.price,
    };

    doc.render(data);

    const newFile = doc.getZip().generate({
      type: 'blob',
      mimeType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    });

    const link = document.createElement('a');
    link.href = URL.createObjectURL(newFile);
    link.download = 'uzupełniona_umowa';
    link.click();
  }
}
