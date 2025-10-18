package com.gilles.labyrinthe.authentication.services;

import com.gilles.labyrinthe.authentication.dto.*;
import com.gilles.labyrinthe.authentication.entities.User;
import com.gilles.labyrinthe.authentication.repositories.UserRepository;
import com.gilles.labyrinthe.commons.services.JWTService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserRepository userRepository;
    private final JWTService jwtService;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .filter(u -> passwordEncoder.matches(request.getPassword(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants invalides"));
        String token = jwtService.generateToken(user);
        return new LoginResponse(token);
    }

    public LoginResponse register(RegisterRequest request) {
        userRepository.findByEmail(request.getEmail())
                .ifPresent(u -> {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email déjà utilisé");
                });
        User user = new User();
        BeanUtils.copyProperties(request, user);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
        String token = jwtService.generateToken(user);
        return new LoginResponse(token);
    }

    public void resetPassword(ResetPasswordRequest request) {
        userRepository.findByEmail(request.getEmail())
                .ifPresentOrElse(
                        user -> {/* Simulation d'envoi d'email */},
                        () -> {
                            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Email introuvable");
                        }
                );
    }

    public void updatePassword(UpdatePasswordRequest request) {
        User user = getAuthenticatedUserOrElseThrow();
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Ancien mot de passe incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    public void updateProfile(UpdateProfileRequest request) {
        User user = getAuthenticatedUserOrElseThrow();
        user.setName(request.getUsername());
        user.setEmail(request.getEmail());
        userRepository.save(user);
    }


    public User getAuthenticatedUserOrElseThrow() {

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Utilisateur introuvable");
        }
        return user;
    }
}
