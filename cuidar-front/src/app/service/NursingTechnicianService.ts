import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface NursingTechnicianRequestDto {
  name: string;
  email: string;
  password: string;
}

export interface NursingTechnicianDto {
  id: number;
  name: string;
  email: string;
}

@Injectable({ providedIn: 'root' })
export class NursingTechnicianService {
  private readonly apiUrl = 'http://localhost:8080/nursing-technician';

  constructor(private http: HttpClient) {}

  create(request: NursingTechnicianRequestDto): Observable<NursingTechnicianDto> {
    return this.http.post<NursingTechnicianDto>(this.apiUrl, request);
  }

  findAll(): Observable<NursingTechnicianDto[]> {
    return this.http.get<NursingTechnicianDto[]>(this.apiUrl);
  }

  findById(id: number): Observable<NursingTechnicianDto> {
    return this.http.get<NursingTechnicianDto>(`${this.apiUrl}/${id}`);
  }

  update(id: number, request: NursingTechnicianRequestDto): Observable<NursingTechnicianDto> {
    return this.http.put<NursingTechnicianDto>(`${this.apiUrl}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
