import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { PatientDto, PatientService } from '../../service/PatientService';

@Component({
  standalone: true,
  selector: 'app-patient-detail',
  imports: [CommonModule, RouterLink],
  templateUrl: './patient-detail.html',
  styleUrl: './patient-detail.scss'
})
export class PatientDetail implements OnInit {
  patient: PatientDto | null = null;
  loading = true;
  errorMessage = '';

  constructor(private route: ActivatedRoute, private patientService: PatientService) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.patientService.findById(id).subscribe({
      next: patient => this.patient = patient,
      error: () => this.errorMessage = 'Paciente não encontrado.',
      complete: () => this.loading = false
    });
  }
}
