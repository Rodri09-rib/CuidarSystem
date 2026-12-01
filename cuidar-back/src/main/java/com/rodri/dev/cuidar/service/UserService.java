package com.rodri.dev.cuidar.service;

import com.rodri.dev.cuidar.dto.UserRequestDto;
import com.rodri.dev.cuidar.entity.User;
import com.rodri.dev.cuidar.exception.EmailAlreadyExistsException;
import com.rodri.dev.cuidar.exception.InvalidCurrentPasswordException;
import com.rodri.dev.cuidar.exception.ResourceNotFoundException;
import com.rodri.dev.cuidar.exception.UserAccessDeniedException;
import com.rodri.dev.cuidar.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;

    }

    public User createUser(UserRequestDto userRequestDto) {
        String email = normalizeEmail(userRequestDto.email());

        if (userRepository.findByEmail(email).isPresent()) {
            throw new EmailAlreadyExistsException("Este e-mail já está em uso");
        }

        User newUser = new User();
        String passCript = passwordEncoder.encode(userRequestDto.password());
        newUser.setName(userRequestDto.name());
        newUser.setEmail(email);
        newUser.setPassword(passCript);

        return userRepository.save(newUser);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(Long id ) {
       return userRepository.findById(id).orElseThrow(()
               -> new ResourceNotFoundException("Usuário não encontrado"));
    }

    public User updateById(Long id, UserRequestDto userRequestDto, Long authenticatedUserId) {
        if (!id.equals(authenticatedUserId)) {
            throw new UserAccessDeniedException("Você não pode alterar outro usuário");
        }

        User updateUser = userRepository.findById(id).orElseThrow(()
                -> new ResourceNotFoundException("Usuário não encontrado"));

        if (userRequestDto.currentPassword() == null
                || !passwordEncoder.matches(userRequestDto.currentPassword(), updateUser.getPassword())) {
            throw new InvalidCurrentPasswordException("Senha atual incorreta");
        }

        String email = normalizeEmail(userRequestDto.email());
        userRepository.findByEmail(email).ifPresent(existingUser -> {
            if (!existingUser.getId().equals(updateUser.getId())) {
                throw new EmailAlreadyExistsException("Este e-mail já está em uso");
            }
        });

        String newPassCript = passwordEncoder.encode(userRequestDto.password());
        updateUser.setName(userRequestDto.name());
        updateUser.setEmail(email);
        updateUser.setPassword(newPassCript);

        return userRepository.save(updateUser);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    public void deleteById(Long id) {
        userRepository.findById(id).orElseThrow(()
                -> new ResourceNotFoundException("Usuário não encontrado"));

        userRepository.deleteById(id);
    }
}
