import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { routes } from './app.routes';

describe('app routes', () => {
  it('accepts the route configuration', () => {
    TestBed.configureTestingModule({
      providers: [provideRouter(routes)],
    });

    const router = TestBed.inject(Router);
    const authenticatedRoutes = router.config.find((route) => route.path === '')?.children ?? [];
    expect(authenticatedRoutes.some((route) =>
      route.path === 'regras' && route.redirectTo === 'condicoes-teste',
    )).toBe(true);
  });
});
