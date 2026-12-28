import { Routes } from '@angular/router';
import { Account } from './account/account';
import { authGuard } from './auth/auth.guard';
import { Dashboard } from './dashboard/dashboard';
import { PatientsList } from './patients/patients-list/patients-list';
import { PatientForm } from './patients/patient-form/patient-form';
import { PatientDetail } from './patients/patient-detail/patient-detail';
import { NursingTechniciansList } from './nursing-technicians/nursing-technicians-list/nursing-technicians-list';
import { NursingTechnicianForm } from './nursing-technicians/nursing-technician-form/nursing-technician-form';
import { NursingTechnicianDetail } from './nursing-technicians/nursing-technician-detail/nursing-technician-detail';

export const routes: Routes = [
  { path: 'account', component: Account, canActivate: [authGuard] },
  { path: 'dashboard', component: Dashboard, canActivate: [authGuard] },
  { path: 'patients', component: PatientsList, canActivate: [authGuard] },
  { path: 'patients/new', component: PatientForm, canActivate: [authGuard] },
  { path: 'patients/:id/edit', component: PatientForm, canActivate: [authGuard] },
  { path: 'patients/:id', component: PatientDetail, canActivate: [authGuard] },
  { path: 'nursing-technicians', component: NursingTechniciansList, canActivate: [authGuard] },
  { path: 'nursing-technicians/new', component: NursingTechnicianForm, canActivate: [authGuard] },
  { path: 'nursing-technicians/:id/edit', component: NursingTechnicianForm, canActivate: [authGuard] },
  { path: 'nursing-technicians/:id', component: NursingTechnicianDetail, canActivate: [authGuard] }
];
