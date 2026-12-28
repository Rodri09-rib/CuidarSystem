import { Component, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { PatientDto, PatientService } from '../service/PatientService';
import { NursingTechnicianDto, NursingTechnicianService } from '../service/NursingTechnicianService';

interface DashboardUser {
  fullName: string;
  name: string;
  email: string;
}

interface Patient {
  id: number;
  name: string;
  email: string;
  birthDate: string;
  cpf: string;
  phone: string;
  bloodType: string;
  active: boolean;
}

interface Task {
  id: number;
  time: string;
  urgent: boolean;
  title: string;
  patientInfo: string;
  done: boolean;
}

@Component({
  standalone: true,
  selector: 'app-dashboard',
  imports: [CommonModule, FormsModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class Dashboard {
  readonly activeMenu = signal('overview');
  readonly searchQuery = signal('');

  readonly user: DashboardUser = this.loadUser();

  readonly patients = signal<Patient[]>([]);

  readonly filteredPatients = computed(() => {
    const query = this.searchQuery().trim().toLowerCase();
    if (!query) return this.patients();

    return this.patients().filter(patient =>
      patient.name.toLowerCase().includes(query) ||
      patient.cpf.toLowerCase().includes(query) ||
      patient.email.toLowerCase().includes(query)
    );
  });

  readonly activePatientsCount = computed(() =>
    this.patients().filter(patient => patient.active).length
  );

  readonly pendingTasks = computed(() => this.tasks().filter(task => !task.done).length);
  readonly pendingTasksLabel = computed(() => String(this.pendingTasks()).padStart(2, '0'));

  readonly tasks = signal<Task[]>([]);

  readonly team = signal<NursingTechnicianDto[]>([]);

  constructor(
    private patientService: PatientService,
    private nursingTechnicianService: NursingTechnicianService,
    private router: Router
  ) {
    this.patientService.findAll().subscribe({
      next: patients => this.patients.set(patients.map(patient => this.toDashboardPatient(patient)))
    });
    this.nursingTechnicianService.findAll().subscribe({
      next: technicians => this.team.set(technicians)
    });
  }

  openPatients(): void {
    void this.router.navigate(['/patients']);
  }

  openNewPatient(): void {
    void this.router.navigate(['/patients/new']);
  }

  openNursingTechnicians(): void {
    void this.router.navigate(['/nursing-technicians']);
  }

  toggleTask(id: number): void {
    this.tasks.update(tasks =>
      tasks.map(task => task.id === id ? { ...task, done: !task.done } : task)
    );
  }

  getStatusClass(status: string): string {
    if (status === 'Atenção') return 'badge-attention';
    if (status === 'Pendente') return 'badge-pending';
    return 'badge-ok';
  }

  private toDashboardPatient(patient: PatientDto): Patient {
    return {
      id: patient.id,
      name: patient.name,
      email: patient.email,
      birthDate: patient.birthDate,
      cpf: patient.cpf,
      phone: patient.phone,
      bloodType: patient.bloodType,
      active: patient.active
    };
  }

  getAge(birthDate: string): number {
    const birth = new Date(`${birthDate}T00:00:00`);
    const today = new Date();
    let age = today.getFullYear() - birth.getFullYear();
    if (
      today.getMonth() < birth.getMonth() ||
      (today.getMonth() === birth.getMonth() && today.getDate() < birth.getDate())
    ) age--;
    return age;
  }

  private loadUser(): DashboardUser {
    const savedUser = localStorage.getItem('user') ?? sessionStorage.getItem('user');
    let stored: { name?: string; email?: string } = {};

    if (savedUser) {
      try {
        stored = JSON.parse(savedUser);
      } catch {
        stored = {};
      }
    }

    const fullName = stored.name?.trim() || 'Usuário autenticado';

    return {
      fullName,
      name: fullName.split(' ')[0],
      email: stored.email?.trim() || ''
    };
  }
}
