import { Routes } from '@angular/router';
import { Account } from './account/account';
import { authGuard } from './auth/auth.guard';
import { Dashboard } from './dashboard/dashboard';
import { PatientsList } from './patients/patients-list/patients-list';
import { PatientForm } from './patients/patient-form/patient-form';
import { PatientDetail } from './patients/patient-detail/patient-detail';

export const routes: Routes = [
  { path: 'account', component: Account, canActivate: [authGuard] },
  { path: 'dashboard', component: Dashboard, canActivate: [authGuard] },
  { path: 'patients', component: PatientsList, canActivate: [authGuard] },
  { path: 'patients/new', component: PatientForm, canActivate: [authGuard] },
  { path: 'patients/:id/edit', component: PatientForm, canActivate: [authGuard] },
  { path: 'patients/:id', component: PatientDetail, canActivate: [authGuard] }
];
