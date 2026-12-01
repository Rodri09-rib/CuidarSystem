import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class UserService {
  private readonly apiUrl = 'http://localhost:8080/user';

  constructor(private http: HttpClient) {}

  createUser(user: UserRequestDto): Observable<UserDto> {
    return this.http.post<UserDto>(this.apiUrl, user);
  }

  login(credentials: LoginRequestDto): Observable<string> {
    return this.http.post(this.apiUrl + '/login', credentials, {
      responseType: 'text'
    });
  }

  findById(id: number): Observable<UserDto> {
    return this.http.get<UserDto>(`${this.apiUrl}/${id}`);
  }

  updateUser(id: number, user: UpdateUserDto): Observable<UserDto> {
    return this.http.put<UserDto>(`${this.apiUrl}/${id}`, user);
  }

  deleteUser(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}

export interface UserRequestDto {
  name: string;
  email: string;
  password: string;
}

export interface LoginRequestDto {
  email: string;
  password: string;
}

export interface UserDto {
  id: number;
  name: string;
  email: string;
  token?: string;
}

export interface UpdateUserDto {
  name: string;
  email: string;
  password: string;
  currentPassword?: string;
}


