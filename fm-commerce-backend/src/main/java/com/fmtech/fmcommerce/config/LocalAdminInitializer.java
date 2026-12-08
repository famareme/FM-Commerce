
package com.fmtech.fmcommerce.config;

import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fmtech.fmcommerce.entity.Role;
import com.fmtech.fmcommerce.entity.User;
import com.fmtech.fmcommerce.repository.RoleRepository;
import com.fmtech.fmcommerce.repository.UserRepository;

@Component
@Profile("local")
public class LocalAdminInitializer implements CommandLineRunner {

    private static final String ADMIN_EMAIL = "famareme_seck@yahoo.fr";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${LOCAL_ADMIN_PASSWORD:}")
    private String adminPassword;

    public LocalAdminInitializer(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {

        Role clientRole = roleRepository.findByName("ROLE_CLIENT")
                .orElseThrow(() ->
                        new IllegalStateException("ROLE_CLIENT introuvable."));

        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() ->
                        new IllegalStateException("ROLE_ADMIN introuvable."));

        User user = userRepository.findByEmail(ADMIN_EMAIL)
                .orElseGet(() -> createAdminUser());

        Set<Role> roles = new HashSet<>(user.getRoles());
        roles.add(clientRole);
        roles.add(adminRole);

        user.setRoles(roles);
        user.setEnabled(true);

        userRepository.save(user);

        System.out.println(
                "Compte administrateur local initialisé : " + ADMIN_EMAIL
        );
    }

    private User createAdminUser() {

        if (adminPassword == null || adminPassword.isBlank()) {
            throw new IllegalStateException(
                    "La variable LOCAL_ADMIN_PASSWORD doit être définie."
            );
        }

        User user = new User();
        user.setFirstName("Fatou");
        user.setLastName("Seck");
        user.setEmail(ADMIN_EMAIL);
        user.setPassword(passwordEncoder.encode(adminPassword));
        user.setEnabled(true);

        return user;
    }
}
