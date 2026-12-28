import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { NursingTechnicianDto, NursingTechnicianService } from '../../service/NursingTechnicianService';

@Component({
  standalone: true,
  selector: 'app-nursing-technician-detail',
  imports: [CommonModule, RouterLink],
  templateUrl: './nursing-technician-detail.html',
  styleUrl: '../../patients/patient-detail/patient-detail.scss'
})
export class NursingTechnicianDetail implements OnInit {
  technician: NursingTechnicianDto | null = null;
  loading = true;
  errorMessage = '';

  constructor(private route: ActivatedRoute, private technicianService: NursingTechnicianService) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.technicianService.findById(id).subscribe({
      next: technician => this.technician = technician,
      error: () => this.errorMessage = 'Técnico de enfermagem não encontrado.',
      complete: () => this.loading = false
    });
  }
}
