import { Component, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { PatientDto, PatientService } from '../../service/PatientService';

@Component({
  standalone: true,
  selector: 'app-patients-list',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './patients-list.html',
  styleUrl: './patients-list.scss'
})
export class PatientsList {
  readonly patients = signal<PatientDto[]>([]);
  readonly searchQuery = signal('');
  loading = true;
  errorMessage = '';

  readonly filteredPatients = computed(() => {
    const query = this.searchQuery().trim().toLowerCase();
    if (!query) return this.patients();

    return this.patients().filter(patient =>
      patient.name.toLowerCase().includes(query) ||
      patient.cpf.toLowerCase().includes(query) ||
      patient.email.toLowerCase().includes(query)
    );
  });

  constructor(private patientService: PatientService) {
    this.loadPatients();
  }

  loadPatients(): void {
    this.loading = true;
    this.errorMessage = '';
    this.patientService.findAll().subscribe({
      next: patients => this.patients.set(patients),
      error: () => this.errorMessage = 'Não foi possível carregar os pacientes.',
      complete: () => this.loading = false
    });
  }

  deletePatient(patient: PatientDto): void {
    if (!confirm(`Deseja excluir o paciente ${patient.name}?`)) return;

    this.patientService.deletePatient(patient.id).subscribe({
      next: () => this.patients.update(items => items.filter(item => item.id !== patient.id)),
      error: () => this.errorMessage = 'Não foi possível excluir o paciente.'
    });
  }
}
