import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { CuentaApiService } from './cuentas'; // Ajusta nombre y ruta

describe('ApiService', () => {
  let service: CuentaApiService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        CuentaApiService,
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });

    service = TestBed.inject(CuentaApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('debería crearse', () => {
    expect(service).toBeTruthy();
  });

  it('debería obtener registros mediante GET', () => {
    const mockData = [{ id: 1, name: 'Ejemplo' }];

    const req = httpMock.expectOne((r) => r.method === 'GET');
    req.flush(mockData);
  });
});