import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])],
    }).compileComponents();
  });

  it('muestra el título y los enlaces a /libros y /prestamos', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const html = fixture.nativeElement as HTMLElement;

    expect(html.querySelector('h1')?.textContent).toContain('BiblioTech');
    const enlaces = Array.from(html.querySelectorAll('nav a')).map((a) => a.getAttribute('href'));
    expect(enlaces).toEqual(['/libros', '/prestamos']);
  });
});
