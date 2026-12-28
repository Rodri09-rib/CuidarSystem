import { Component, OnDestroy, signal } from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {LoginRequestDto, UserRequestDto, UserService} from './service/UserService';
import {NavigationEnd, Router, RouterModule} from '@angular/router';
import { Subscription } from 'rxjs';


@Component({
  imports: [CommonModule, FormsModule, RouterModule],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App implements OnDestroy {
  protected readonly title = signal('cuidar-front');
  readonly isDashboard = signal(false);
  private readonly routerSubscription: Subscription;

  manterConectado = false;

  currentMode : 'login' | 'register' = 'login';

  constructor(private userService: UserService, private router: Router) {
    this.isDashboard.set(this.isProtectedRoute(this.router.url));
    this.routerSubscription = this.router.events.subscribe(event => {
      if (event instanceof NavigationEnd) {
        this.isDashboard.set(this.isProtectedRoute(event.urlAfterRedirects));
      }
    });
  }

  ngOnDestroy(): void {
    this.routerSubscription.unsubscribe();
  }

  private isProtectedRoute(url: string): boolean {
    return ['/dashboard', '/patients', '/nursing-technicians', '/account'].some(path => url.startsWith(path));
  }

  newUser : UserRequestDto = {
    name: '',
    email: '',
    password: ''
  }

  loginData : LoginRequestDto = {
    email: '',
    password: ''
  }

  changeMode(mode: 'login' | 'register') {
    this.currentMode = mode;
  }

  loginUser() {
    this.userService.login(this.loginData).subscribe({
      next: (token) => {
        localStorage.removeItem('token');
        sessionStorage.removeItem('token');
        localStorage.removeItem('user');
        sessionStorage.removeItem('user');

        if (this.manterConectado) {
          localStorage.setItem('token', token);
        } else {
          sessionStorage.setItem('token', token);
        }

        const userId = this.getUserIdFromToken(token);

        if (userId) {
          this.userService.findById(userId).subscribe({
            next: (user) => {
              const storage = this.manterConectado ? localStorage : sessionStorage;
              storage.setItem('user', JSON.stringify(user));
            },
            error: () => {
              const storage = this.manterConectado ? localStorage : sessionStorage;
              storage.setItem('user', JSON.stringify({ name: 'Usuário autenticado', email: this.loginData.email.trim() }));
            }
          });
        }

        void this.router.navigate(['/dashboard']);
      },
      error: (erro) => {
        if (erro.status === 401) {
          alert('E-mail ou senha incorretos.');
        } else {
          alert('Erro ao realizar login.');
        }
      }
    });
  }

  private getUserIdFromToken(token: string): number | null {
    try {
      const payload = token.split('.')[1]
        .replace(/-/g, '+')
        .replace(/_/g, '/');
      const base64 = payload.padEnd(payload.length + (4 - payload.length % 4) % 4, '=');
      const decoded = JSON.parse(atob(base64));
      const id = Number(decoded.sub);
      return Number.isFinite(id) ? id : null;
    } catch {
      return null;
    }
  }

  registerUser() {
    this.userService.createUser(this.newUser).subscribe({
      next : () => {
        alert('User created!');
        this.changeMode('login');
      },
      error : (erro) => {
        if (erro.status === 409) {
          alert('Este e-mail já está em uso.');
        } else {
          alert('Não foi possível criar o usuário.');
        }
      }
    });
  }

}




