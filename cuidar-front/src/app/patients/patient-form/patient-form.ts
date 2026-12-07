import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { PatientRequestDto, PatientService } from '../../service/PatientService';

@Component({
  standalone: true,
  selector: 'app-patient-form',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './patient-form.html',
  styleUrl: './patient-form.scss'
})
export class PatientForm implements OnInit {
  patientId: number | null = null;
  loading = false;
  saving = false;
  errorMessage = '';
  model: PatientRequestDto = {
    name: '', email: '', birthDate: '', gender: 'OUTRO', cpf: '', phone: '',
    address: '', bloodType: '', medicalHistory: ''
  };

  constructor(
    private patientService: PatientService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) return;

    this.patientId = Number(id);
    this.loading = true;
    this.patientService.findById(this.patientId).subscribe({
      next: patient => {
        this.model = {
          name: patient.name,
          email: patient.email,
          birthDate: patient.birthDate,
          gender: patient.gender,
          cpf: patient.cpf,
          phone: patient.phone,
          address: patient.address,
          bloodType: patient.bloodType,
          medicalHistory: patient.medicalHistory
        };
      },
      error: () => this.errorMessage = 'Paciente não encontrado.',
      complete: () => this.loading = false
    });
  }

  submit(): void {
    this.saving = true;
    this.errorMessage = '';
    const request = this.patientId
      ? this.patientService.updatePatient(this.patientId, this.model)
      : this.patientService.createPatient(this.model);

    request.subscribe({
      next: patient => void this.router.navigate(['/patients', patient.id]),
      error: error => {
        this.saving = false;
        if (error.status === 409) this.errorMessage = 'CPF ou e-mail já cadastrado.';
        else if (error.status === 400) this.errorMessage = 'Revise os campos obrigatórios.';
        else this.errorMessage = 'Não foi possível salvar o paciente.';
      }
    });
  }
}
