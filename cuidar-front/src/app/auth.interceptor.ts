import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const publicRequest =
    request.url.endsWith('/user') && request.method === 'POST' ||
    request.url.endsWith('/user/login');

  if (publicRequest) {
    return next(request);
  }

  const token = localStorage.getItem('token') ?? sessionStorage.getItem('token');

  if (!token) {
    return next(request);
  }

  return next(request.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`
    }
  }));
};
