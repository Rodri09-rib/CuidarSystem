import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { UpdateUserDto, UserDto, UserService } from '../service/UserService';

@Component({
  standalone: true,
  selector: 'app-account',
  imports: [CommonModule, FormsModule],
  templateUrl: './account.html'
})
export class Account {
  user: UserDto | null = null;
  updateData: UpdateUserDto = {
    name: '',
    email: '',
    password: '',
    currentPassword: ''
  };

  constructor(private userService: UserService, private router: Router) {
    const savedUser = localStorage.getItem('user') ?? sessionStorage.getItem('user');

    if (savedUser) {
      this.user = JSON.parse(savedUser);
      this.updateData.name = this.user?.name ?? '';
      this.updateData.email = this.user?.email ?? '';
    }
  }

  updateUser(): void {
    if (!this.user) {
      return;
    }

    this.userService.updateUser(this.user.id, this.updateData).subscribe({
      next: (answer) => {
        const updatedUser = { id: answer.id, name: answer.name, email: answer.email };
        const storage = localStorage.getItem('token') ? localStorage : sessionStorage;
        storage.setItem('user', JSON.stringify(updatedUser));
        this.user = updatedUser;
        this.updateData.password = '';
        this.updateData.currentPassword = '';
        alert('Usuário atualizado!');
      },
      error: (error) => {
        if (error.status === 401) {
          alert('Senha atual incorreta.');
        } else if (error.status === 403) {
          alert('Você não pode alterar outro usuário.');
        } else if (error.status === 409) {
          alert('Este e-mail já está em uso.');
        } else if (error.status === 404) {
          alert('Usuário não encontrado.');
        } else {
          alert('Erro ao atualizar usuário.');
        }
      }
    });
  }

  deleteUser(): void {
    if (!this.user || !confirm('Deseja realmente excluir sua conta?')) {
      return;
    }

    this.userService.deleteUser(this.user.id).subscribe({
      next: () => this.logout(),
      error: () => alert('Não foi possível excluir o usuário.')
    });
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    sessionStorage.removeItem('token');
    sessionStorage.removeItem('user');
    void this.router.navigate(['/']);
  }
}
