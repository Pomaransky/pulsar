import { HttpRequest, HttpHandlerFn, HttpEvent } from '@angular/common/http';
import { inject } from '@angular/core';
import { Observable } from 'rxjs';
import { LanguageService } from '../services/language-service';

export function authInterceptor(request: HttpRequest<unknown>, next: HttpHandlerFn): Observable<HttpEvent<unknown>> {
  const languageService = inject(LanguageService);

  const authRequest = request.clone({
    withCredentials: true,
    setHeaders: {
      'Accept-Language': languageService.getFromStorage() || 'en',
    },
  });

  return next(authRequest);
}
