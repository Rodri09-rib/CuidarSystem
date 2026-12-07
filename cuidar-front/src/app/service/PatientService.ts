import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type Gender = 'MASCULINO' | 'FEMININO' | 'OUTRO';

export interface PatientRequestDto {
  name: string;
  email: string;
  birthDate: string;
  gender: Gender;
  cpf: string;
  phone: string;
  address: string;
  bloodType: string;
  medicalHistory: string;
}

export interface PatientDto {
  id: number;
  name: string;
  email: string;
  birthDate: string;
  gender: Gender;
  cpf: string;
  phone: string;
  address: string;
  bloodType: string;
  medicalHistory: string;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

@Injectable({ providedIn: 'root' })
export class PatientService {
  private readonly apiUrl = 'http://localhost:8080/patient';

  constructor(private http: HttpClient) {}

  createPatient(patient: PatientRequestDto): Observable<PatientDto> {
    return this.http.post<PatientDto>(this.apiUrl, patient);
  }

  findAll(): Observable<PatientDto[]> {
    return this.http.get<PatientDto[]>(this.apiUrl);
  }

  findById(id: number): Observable<PatientDto> {
    return this.http.get<PatientDto>(`${this.apiUrl}/${id}`);
  }

  updatePatient(id: number, patient: PatientRequestDto): Observable<PatientDto> {
    return this.http.put<PatientDto>(`${this.apiUrl}/${id}`, patient);
  }

  deletePatient(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
