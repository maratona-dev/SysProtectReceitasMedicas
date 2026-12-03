import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { OcrService } from './ocr.service';
import { environment } from '../../../../environments/environment';

describe('OcrService', () => {
  let service: OcrService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [OcrService],
    });
    service = TestBed.inject(OcrService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('uploads the selected image as multipart form data', () => {
    const file = new File(['image-bytes'], 'recipe.png', { type: 'image/png' });
    service.extract(file).subscribe((response) => {
      expect(response.text).toBe('texto reconhecido');
    });

    const request = httpMock.expectOne(`${environment.ocrApiUrl}/extract`);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toBeInstanceOf(FormData);
    expect((request.request.body as FormData).get('file')).toBeTruthy();
    request.flush({
      filename: file.name,
      language: 'por+eng',
      text: 'texto reconhecido',
      characters: 17,
    });
  });
});
