package com.rodri.dev.cuidar.service;

import com.rodri.dev.cuidar.dto.UserRequestDto;
import com.rodri.dev.cuidar.entity.User;
import com.rodri.dev.cuidar.exception.ResourceNotFoundException;
import com.rodri.dev.cuidar.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

  @Test
  void createUser() {
      UserRequestDto userRequestDto = new UserRequestDto("Rodri", " rodri@email.com ", "1234");

      when(passwordEncoder.encode("1234")).thenReturn("password-encoded");
      when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

      User createdUser = userService.createUser(userRequestDto);

      assertAll(
              () -> assertNotNull(createdUser),
              () -> assertEquals("Rodri", createdUser.getName()),
              () -> assertEquals("rodri@email.com", createdUser.getEmail()),
              () -> assertEquals("password-encoded", createdUser.getPassword())
      );

      verify(passwordEncoder).encode("1234");
      verify(userRepository).save(createdUser);
  }

  @Test
  void findAll() {
      User user1 = new User("Rodri", "rodri@email.com", "1234");
      User user2 = new User("Ana", "ana@email.com", "1234");

      when(userRepository.findAll()).thenReturn(List.of(user1, user2));

      List<User> users = userService.findAll();

      assertAll(
              () -> assertEquals("Rodri", users.get(0).getName()),
              () -> assertEquals("Ana", users.get(1).getName())
      );

      verify(userRepository).findAll();
  }

  @Test
  void findById() {
      User user = new User("Rodri", "rodri@email.com", "1234");

      when(userRepository.findById(1L)).thenReturn(Optional.of(user));

      User userFound = userService.findById(1L);

      assertAll(
              () -> assertNotNull(userFound),
              () -> assertEquals("Rodri", userFound.getName())
      );

      verify(userRepository).findById(1L);
  }

  @Test
  void userNotFoundById() {
      when(userRepository.findById(99L)).thenReturn(Optional.empty());

      ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
              () -> userService.findById(99L));

      assertNotNull(exception.getMessage());
      verify(userRepository).findById(99L);
  }

   @Test
   void updateByIdSuccess() {
        User existingUser = new User("Rodri Antigo", "antigo@email.com", "old-encoded-password");
        UserRequestDto updateDto = new UserRequestDto("Rodri Novo", "  Novo@Email.com  ", "nova123");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.encode("nova123")).thenReturn("new-encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User updatedUser = userService.updateById(1L, updateDto);

        assertAll(
                () -> assertNotNull(updatedUser),
                () -> assertEquals("Rodri Novo", updatedUser.getName()),
                () -> assertEquals("novo@email.com", updatedUser.getEmail()),
                () -> assertEquals("new-encoded-password", updatedUser.getPassword())
        );

        verify(userRepository).findById(1L);
        verify(passwordEncoder).encode("nova123");
        verify(userRepository).save(existingUser);
   }

    @Test
    void updateByIdNotFound() {
        UserRequestDto updateDto = new UserRequestDto("Rodri Novo", "novo@email.com", "nova123");
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateById(99L, updateDto)
        );

        verify(userRepository).findById(99L);
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void deleteByIdSuccess() {
        User user = new User("Rodri", "rodri@email.com", "encoded-password");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertDoesNotThrow(() -> userService.deleteById(1L));

        verify(userRepository).findById(1L);
        verify(userRepository).deleteById(1L);
    }

    @Test
    void deleteByIdNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.deleteById(99L)
        );

        assertEquals("Usuário não encontrado", exception.getMessage());
        verify(userRepository).findById(99L);
        verify(userRepository, never()).deleteById(anyLong());
   }

}