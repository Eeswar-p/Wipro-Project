import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-header',
  imports: [RouterLink],
  template: `
    <header style="background:#1e3a8a;color:#fff;padding:1rem 2rem;display:flex;align-items:center;gap:1.5rem;">
      <h1 style="margin:0;font-size:1.3rem;">Wipro TalentNext — Student App (Angular)</h1>
      <nav style="display:flex;gap:1rem;margin-left:auto;">
        <a routerLink="/" style="color:#fff;text-decoration:none;">Home</a>
        <a routerLink="/students" style="color:#fff;text-decoration:none;">Students</a>
      </nav>
    </header>
  `,
})
export class Header {}
