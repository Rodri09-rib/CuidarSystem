package com.rodri.dev.cuidar.service;

import com.rodri.dev.cuidar.dto.LoginRequestDto;
import com.rodri.dev.cuidar.dto.UserDto;
import com.rodri.dev.cuidar.dto.UserRequestDto;
import com.rodri.dev.cuidar.entity.User;
import com.rodri.dev.cuidar.exception.ResourceNotFoundException;
import com.rodri.dev.cuidar.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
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
       User newUser = new User();
       String passCript = passwordEncoder.encode(userRequestDto.password());
       newUser.setName(userRequestDto.name());
       newUser.setEmail(normalizeEmail(userRequestDto.email()));
       newUser.setPassword(passCript);

       return userRepository.save(newUser);
    }

    public UserDto login(LoginRequestDto loginRequestDto) {
        User user = userRepository.findByEmail(normalizeEmail(loginRequestDto.email()))
                .orElseThrow(() -> new ResourceNotFoundException("Email não encontrado"));

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        if(encoder.matches(loginRequestDto.password(), user.getPassword())) {



            return new UserDto(user);
        }
         else {
             throw new ResourceNotFoundException("Senha incorreta");
        }
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(Long id ) {
       return userRepository.findById(id).orElseThrow(()
               -> new ResourceNotFoundException("Usuário não encontrado"));
    }

    public User updateById(Long id, UserRequestDto userRequestDto) {
        User updateUser = userRepository.findById(id).orElseThrow(()
                -> new ResourceNotFoundException("Usuário não encontrado"));

        String newPassCript = passwordEncoder.encode(userRequestDto.password());
        updateUser.setName(userRequestDto.name());
        updateUser.setEmail(normalizeEmail(userRequestDto.email()));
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
