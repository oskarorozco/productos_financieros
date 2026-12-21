import { HttpInterceptorFn } from '@angular/common/http';

export const apiInterceptor: HttpInterceptorFn = (req, next) => {
  const correlationId = req.headers.get('X-Correlation-Id') ?? crypto.randomUUID();

  const clonedRequest = req.clone({
    withCredentials: true,
    setHeaders: {
      'X-Correlation-Id': correlationId,
      'X-Requested-With': 'XMLHttpRequest',
    },
  });

  return next(clonedRequest);
};
