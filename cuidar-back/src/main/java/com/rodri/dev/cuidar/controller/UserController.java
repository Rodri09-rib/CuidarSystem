package com.rodri.dev.cuidar.controller;

import com.rodri.dev.cuidar.dto.LoginRequestDto;
import com.rodri.dev.cuidar.dto.UserDto;
import com.rodri.dev.cuidar.dto.UserRequestDto;
import com.rodri.dev.cuidar.entity.AuthenticatedUser;
import com.rodri.dev.cuidar.entity.User;
import com.rodri.dev.cuidar.service.TokenService;
import com.rodri.dev.cuidar.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;


    public UserController(UserService userService, AuthenticationManager authenticationManager, TokenService tokenService) {
        this.userService = userService;

        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @PostMapping
    public ResponseEntity<UserDto> createUser(@RequestBody @Valid UserRequestDto userRequestDto) {
        User newUser = userService.createUser(userRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(new UserDto(newUser));
    }

    @PostMapping("/login")
    public ResponseEntity<String> userLogin(@RequestBody LoginRequestDto loginRequestDto) {

        var userPass = new UsernamePasswordAuthenticationToken(loginRequestDto.email(), loginRequestDto.password());
        var auth = this.authenticationManager.authenticate(userPass);
        var user = ((AuthenticatedUser)auth.getPrincipal()).getUser();
        var token = tokenService.createToken(user);

        return ResponseEntity.ok(token);
    }

    @GetMapping
    public List<UserDto> findAll() {
        return userService.findAll().stream()
                .map(UserDto :: new)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> findById(@PathVariable Long id) {
        User user = userService.findById(id);

        return ResponseEntity.ok().body(new UserDto(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateById(@PathVariable Long id, @RequestBody @Valid UserRequestDto userRequestDto) {
        User updateUser = userService.updateById(id, userRequestDto);

        return  ResponseEntity.ok().body(new UserDto(updateUser));
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Long id) {
        userService.findById(id);
        userService.deleteById(id);
    }

}


