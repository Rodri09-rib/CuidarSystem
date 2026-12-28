import { Component, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { NursingTechnicianDto, NursingTechnicianService } from '../../service/NursingTechnicianService';

@Component({
  standalone: true,
  selector: 'app-nursing-technicians-list',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './nursing-technicians-list.html',
  styleUrl: '../../patients/patients-list/patients-list.scss'
})
export class NursingTechniciansList {
  readonly technicians = signal<NursingTechnicianDto[]>([]);
  readonly searchQuery = signal('');
  loading = true;
  errorMessage = '';

  readonly filteredTechnicians = computed(() => {
    const query = this.searchQuery().trim().toLowerCase();
    if (!query) return this.technicians();
    return this.technicians().filter(technician =>
      technician.name.toLowerCase().includes(query) || technician.email.toLowerCase().includes(query)
    );
  });

  constructor(private technicianService: NursingTechnicianService) {
    this.loadTechnicians();
  }

  loadTechnicians(): void {
    this.loading = true;
    this.errorMessage = '';
    this.technicianService.findAll().subscribe({
      next: technicians => this.technicians.set(technicians),
      error: () => this.errorMessage = 'Não foi possível carregar os técnicos de enfermagem.',
      complete: () => this.loading = false
    });
  }

  deleteTechnician(technician: NursingTechnicianDto): void {
    if (!confirm(`Deseja excluir o técnico ${technician.name}?`)) return;
    this.technicianService.delete(technician.id).subscribe({
      next: () => this.technicians.update(items => items.filter(item => item.id !== technician.id)),
      error: () => this.errorMessage = 'Não foi possível excluir o técnico de enfermagem.'
    });
  }
}
