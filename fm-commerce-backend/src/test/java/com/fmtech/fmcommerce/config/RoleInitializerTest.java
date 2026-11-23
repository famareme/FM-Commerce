
package com.fmtech.fmcommerce.config;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;

import com.fmtech.fmcommerce.entity.Role;
import com.fmtech.fmcommerce.repository.RoleRepository;

class RoleInitializerTest {

    private RoleRepository roleRepository;
    private RoleInitializer roleInitializer;

    @BeforeEach
    void setUp() {
        roleRepository = mock(RoleRepository.class);
        roleInitializer = new RoleInitializer();
    }

    @Test
    void shouldCreateBothRolesWhenTheyDoNotExist() throws Exception {

        when(roleRepository.findByName("ROLE_CLIENT"))
                .thenReturn(Optional.empty());

        when(roleRepository.findByName("ROLE_ADMIN"))
                .thenReturn(Optional.empty());

        CommandLineRunner runner = roleInitializer.initializeRoles(roleRepository);

        assertNotNull(runner);
        runner.run();

        verify(roleRepository).save(argThat(role ->
                "ROLE_CLIENT".equals(role.getName())));

        verify(roleRepository).save(argThat(role ->
                "ROLE_ADMIN".equals(role.getName())));

        verify(roleRepository, times(2)).save(any(Role.class));
    }

    @Test
    void shouldNotCreateRolesWhenTheyAlreadyExist() throws Exception {

        when(roleRepository.findByName("ROLE_CLIENT"))
                .thenReturn(Optional.of(new Role("ROLE_CLIENT")));

        when(roleRepository.findByName("ROLE_ADMIN"))
                .thenReturn(Optional.of(new Role("ROLE_ADMIN")));

        CommandLineRunner runner = roleInitializer.initializeRoles(roleRepository);

        runner.run();

        verify(roleRepository, never()).save(any(Role.class));
    }

    @Test
    void shouldCreateOnlyMissingRole() throws Exception {

        when(roleRepository.findByName("ROLE_CLIENT"))
                .thenReturn(Optional.of(new Role("ROLE_CLIENT")));

        when(roleRepository.findByName("ROLE_ADMIN"))
                .thenReturn(Optional.empty());

        CommandLineRunner runner = roleInitializer.initializeRoles(roleRepository);

        runner.run();

        verify(roleRepository, times(1)).save(argThat(role ->
                "ROLE_ADMIN".equals(role.getName())));

        verify(roleRepository, times(1)).save(any(Role.class));
    }
}
