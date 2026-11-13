package com.campus.marketplace.security;

import com.campus.marketplace.domain.User;
import com.campus.marketplace.domain.UserRole;
import com.campus.marketplace.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdministratorAccountProvisionerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AdministratorAccountProvisioner provisioner;

    @BeforeEach
    void setUp() {
        provisioner = new AdministratorAccountProvisioner(null, userRepository, passwordEncoder);
    }

    @Test
    void doesNothingWhenBothValuesAreAbsent() {
        provisioner.provision("  ", null);

        verify(userRepository, never()).findByLoginIdentifier(org.mockito.ArgumentMatchers.any());
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void failsWhenOnlyOneValueIsPresent() {
        assertThatThrownBy(() -> provisioner.provision("admin", " "))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("CAMPUS_ADMIN_LOGIN and CAMPUS_ADMIN_PASSWORD must both be set or both be omitted");
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void createsAdministratorWhenLoginDoesNotExist() {
        when(userRepository.findByLoginIdentifier("admin")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secret-value")).thenReturn("encoded-secret");

        provisioner.provision("  admin  ", "secret-value");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertThat(saved.getLoginIdentifier()).isEqualTo("admin");
        assertThat(saved.getRole()).isEqualTo(UserRole.CAMPUS_ADMINISTRATOR);
        assertThat(saved.getPasswordHash()).isEqualTo("encoded-secret");
        assertThat(saved.getPasswordHash()).isNotEqualTo("secret-value");
    }

    @Test
    void doesNothingWhenLoginAlreadyBelongsToAnAdministrator() {
        User existing = new User();
        existing.setLoginIdentifier("admin");
        existing.setRole(UserRole.CAMPUS_ADMINISTRATOR);
        existing.setPasswordHash("already-encoded");
        when(userRepository.findByLoginIdentifier("admin")).thenReturn(Optional.of(existing));

        provisioner.provision("admin", "secret-value");

        verify(passwordEncoder, never()).encode(org.mockito.ArgumentMatchers.any());
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void doesNotPromoteAnExistingStudent() {
        User student = new User();
        student.setLoginIdentifier("ada");
        student.setRole(UserRole.STUDENT_SHOPPER);
        student.setPasswordHash("student-hash");
        when(userRepository.findByLoginIdentifier("ada")).thenReturn(Optional.of(student));

        assertThatThrownBy(() -> provisioner.provision("ada", "secret-value"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("CAMPUS_ADMIN_LOGIN is already registered as a student shopper and was not promoted")
                .hasMessageNotContaining("secret-value");
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any());
        assertThat(student.getRole()).isEqualTo(UserRole.STUDENT_SHOPPER);
    }
}
