import { Component, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

interface DashboardUser {
  fullName: string;
  name: string;
  email: string;
}

interface Patient {
  name: string;
  age: number;
  record: string;
  bed: string;
  care: string;
  status: string;
  responsible: string;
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

  readonly patients: Patient[] = [];

  readonly filteredPatients = computed(() => {
    const query = this.searchQuery().trim().toLowerCase();
    if (!query) return this.patients;

    return this.patients.filter(patient =>
      patient.name.toLowerCase().includes(query) ||
      patient.record.toLowerCase().includes(query)
    );
  });

  readonly pendingTasks = computed(() => this.tasks().filter(task => !task.done).length);
  readonly pendingTasksLabel = computed(() => String(this.pendingTasks()).padStart(2, '0'));

  readonly tasks = signal<Task[]>([]);

  readonly team: Array<{ name: string; role: string; status: string; patientsCount: number }> = [];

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
