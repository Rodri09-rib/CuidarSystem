import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { NursingTechnicianRequestDto, NursingTechnicianService } from '../../service/NursingTechnicianService';

@Component({
  standalone: true,
  selector: 'app-nursing-technician-form',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './nursing-technician-form.html',
  styleUrl: '../../patients/patient-form/patient-form.scss'
})
export class NursingTechnicianForm implements OnInit {
  technicianId: number | null = null;
  loading = false;
  saving = false;
  errorMessage = '';
  model: NursingTechnicianRequestDto = { name: '', email: '', password: '' };

  constructor(private technicianService: NursingTechnicianService, private route: ActivatedRoute, private router: Router) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) return;
    this.technicianId = Number(id);
    this.loading = true;
    this.technicianService.findById(this.technicianId).subscribe({
      next: technician => this.model = { name: technician.name, email: technician.email, password: '' },
      error: () => this.errorMessage = 'Técnico de enfermagem não encontrado.',
      complete: () => this.loading = false
    });
  }

  submit(): void {
    this.saving = true;
    this.errorMessage = '';
    const request = this.technicianId
      ? this.technicianService.update(this.technicianId, this.model)
      : this.technicianService.create(this.model);
    request.subscribe({
      next: technician => void this.router.navigate(['/nursing-technicians', technician.id]),
      error: error => {
        this.saving = false;
        if (error.status === 409) this.errorMessage = 'Este e-mail já está cadastrado.';
        else if (error.status === 400) this.errorMessage = 'Revise os campos obrigatórios.';
        else this.errorMessage = 'Não foi possível salvar o técnico de enfermagem.';
      }
    });
  }
}
