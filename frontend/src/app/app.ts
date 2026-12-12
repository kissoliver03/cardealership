import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './auth.service';
import { I18nService, Lang } from './i18n.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);
  protected readonly i18n = inject(I18nService);

  protected onLangChange(event: Event): void {
    const target = event.target as HTMLSelectElement;
    this.i18n.setLang(target.value as Lang);
  }

  protected logout(): void {
    this.auth.logout();
    this.router.navigateByUrl('/cars');
  }
}
