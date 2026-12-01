import { Routes } from '@angular/router';
import { Account } from './account/account';
import { authGuard } from './auth.guard';
import { Dashboard } from './dashboard/dashboard';

export const routes: Routes = [
  { path: 'account', component: Account, canActivate: [authGuard] },
  { path: 'dashboard', component: Dashboard, canActivate: [authGuard] }
];
