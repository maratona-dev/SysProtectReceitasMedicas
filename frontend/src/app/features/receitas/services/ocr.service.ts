import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { OcrResponse } from '../models/ocr.models';

@Injectable({ providedIn: 'root' })
export class OcrService {
  private readonly endpoint = `${environment.ocrApiUrl}/extract`;

  constructor(private readonly http: HttpClient) {}

  extract(file: File): Observable<OcrResponse> {
    const form = new FormData();
    form.append('file', file, file.name);
    return this.http.post<OcrResponse>(this.endpoint, form);
  }
}
