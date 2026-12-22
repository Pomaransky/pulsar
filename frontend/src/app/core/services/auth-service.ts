import { Injectable, inject } from '@angular/core';
import { Observable, tap, catchError, of, map, finalize } from 'rxjs';
import { ApiService } from './api-service';
import { LoginCredentials, RegisterCredentials, ChangePassword, User } from '../models/auth';
import { UserStore } from '../store/user.store';
import { Router } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';
import { ToastService } from './toast-service';

@Injectable({
  providedIn: 'root',
})
export class AuthService extends ApiService {
  private userStore = inject(UserStore);
  private router = inject(Router);
  private toastService = inject(ToastService);
  private translate = inject(TranslateService);

  changePassword(data: ChangePassword): Observable<void> {
    return this.post<void>('auth/change-password', {
      currentPassword: data.currentPassword,
      password: data.password,
      passwordConfirmation: data.passwordConfirmation,
    }).pipe(
      tap(() => {
        this.toastService.successToast(this.translate.instant('changePassword.passwordChangedSuccess'));
      })
    );
  }

  login(credentials: LoginCredentials): Observable<User> {
    return this.post<User>('auth/login', credentials).pipe(
      tap((user: User) => {
        this.userStore.setMe(user);
        this.router.navigate(['/']);
      })
    );
  }

  register(credentials: RegisterCredentials): Observable<User> {
    return this.post<User>('auth/register', credentials).pipe(
      tap((user: User) => {
        this.toastService.successToast(
          this.translate.instant('auth.registerSuccess', {
            username: user.username,
          })
        );
        this.router.navigate(['/login']);
      })
    );
  }

  logout(): void {
    this.post<void>('auth/logout', {}).pipe(
      finalize(() => {
        this.clearSessionAndRedirect()
      })
    ).subscribe();
  }

  getAuthState(): Observable<boolean> {
    if (this.userStore.me().data?.id) {
      return of(true);
    }

    return this.get<User>('auth/me').pipe(
      tap((user: User) => this.userStore.setMe(user)),
      map(() => true),
      catchError(() => {
        this.userStore.setMe(null);
        return of(false);
      })
    );
  }

  private clearSessionAndRedirect(): void {
    this.userStore.setMe(null);
    this.router.navigate(['/login']);
  }
}