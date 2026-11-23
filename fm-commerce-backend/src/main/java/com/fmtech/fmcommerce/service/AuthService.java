package com.fmtech.fmcommerce.service;

import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fmtech.fmcommerce.dto.AuthResponse;
import com.fmtech.fmcommerce.dto.LoginRequest;
import com.fmtech.fmcommerce.dto.RegisterRequest;
import com.fmtech.fmcommerce.entity.Role;
import com.fmtech.fmcommerce.entity.User;
import com.fmtech.fmcommerce.repository.RoleRepository;
import com.fmtech.fmcommerce.repository.UserRepository;
import com.fmtech.fmcommerce.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final long jwtExpiration;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            @Value("${app.jwt.expiration}") long jwtExpiration) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.jwtExpiration = jwtExpiration;
    }

    @Transactional
        public AuthResponse register(RegisterRequest request) {

            String email = request.getEmail().trim().toLowerCase();

            if (userRepository.existsByEmail(email)) {
                throw new IllegalArgumentException(
                        "Cette adresse courriel est déjà utilisée."
                );
            }

            Role clientRole = roleRepository.findByName("ROLE_CLIENT")
                    .orElseThrow(() -> new IllegalStateException(
                            "Le rôle ROLE_CLIENT n'existe pas."
                    ));

            User user = new User();
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setEnabled(true);
            user.setRoles(Set.of(clientRole));

            User savedUser = userRepository.save(user);

            String token = jwtService.generateToken(savedUser);

            return new AuthResponse(token, jwtExpiration);
        }
        public AuthResponse login(LoginRequest request) {

            String email = request.getEmail().trim().toLowerCase();

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            request.getPassword()
                    )
            );

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalStateException(
                            "Utilisateur authentifié introuvable."
                    ));

            String token = jwtService.generateToken(user);

            return new AuthResponse(token, jwtExpiration);
        }
}
