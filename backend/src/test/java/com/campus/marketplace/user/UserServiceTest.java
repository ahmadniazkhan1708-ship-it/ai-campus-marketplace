package com.campus.marketplace.user;

import com.campus.marketplace.domain.User;
import com.campus.marketplace.domain.UserRole;
import com.campus.marketplace.repository.UserRepository;
import com.campus.marketplace.web.dto.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserService(userRepository, passwordEncoder);
    }

    @Test
    void registerStudentSucceedsAndStoresHashedPassword() {
        when(userRepository.existsByLoginIdentifier("alice")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            setId(saved, 11L);
            return saved;
        });

        UserResponse response = userService.registerStudent(" alice ", "plain-secret", "Alice Chen");

        assertThat(response.id()).isEqualTo(11L);
        assertThat(response.loginIdentifier()).isEqualTo("alice");
        assertThat(response.role()).isEqualTo(UserRole.STUDENT_SHOPPER);
        assertThat(response.displayName()).isEqualTo("Alice Chen");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User persisted = captor.getValue();
        assertThat(persisted.getPasswordHash()).isNotEqualTo("plain-secret");
        assertThat(persisted.getPasswordHash()).startsWith("$2");
        assertThat(passwordEncoder.matches("plain-secret", persisted.getPasswordHash())).isTrue();
        assertThat(persisted.getRole()).isEqualTo(UserRole.STUDENT_SHOPPER);
    }

    @Test
    void registerStudentRejectsDuplicateLoginIdentifier() {
        when(userRepository.existsByLoginIdentifier("alice")).thenReturn(true);

        assertThatThrownBy(() -> userService.registerStudent("alice", "secret", null))
                .isInstanceOf(DuplicateLoginIdentifierException.class)
                .hasMessage("Login identifier already exists");
    }

    @Test
    void publicRegistrationAlwaysCreatesStudentShopper() {
        when(userRepository.existsByLoginIdentifier("bob")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.registerStudent("bob", "secret", null);

        assertThat(response.role()).isEqualTo(UserRole.STUDENT_SHOPPER);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo(UserRole.STUDENT_SHOPPER);
        assertThat(captor.getValue().getRole()).isNotEqualTo(UserRole.CAMPUS_ADMINISTRATOR);
    }

    @Test
    void successfulLoginReturnsUserWithoutCheckingPlaintextStorage() {
        User user = storedStudent("alice", "correct-password");
        when(userRepository.findByLoginIdentifier("alice")).thenReturn(Optional.of(user));

        UserResponse response = userService.verifyLogin("alice", "correct-password");

        assertThat(response.loginIdentifier()).isEqualTo("alice");
        assertThat(response.role()).isEqualTo(UserRole.STUDENT_SHOPPER);
        assertThat(response.displayName()).isEqualTo("Alice");
    }

    @Test
    void loginRejectsIncorrectPassword() {
        when(userRepository.findByLoginIdentifier("alice"))
                .thenReturn(Optional.of(storedStudent("alice", "correct-password")));

        assertThatThrownBy(() -> userService.verifyLogin("alice", "wrong-password"))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid login identifier or password");
    }

    @Test
    void loginRejectsUnknownUser() {
        when(userRepository.findByLoginIdentifier("nobody")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.verifyLogin("nobody", "any-password"))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid login identifier or password");
    }

    @Test
    void findByLoginIdentifierUsesRepository() {
        User user = storedStudent("alice", "secret");
        when(userRepository.findByLoginIdentifier("alice")).thenReturn(Optional.of(user));

        assertThat(userService.findByLoginIdentifier(" alice ")).contains(user);
    }

    private User storedStudent(String loginIdentifier, String rawPassword) {
        User user = new User();
        setId(user, 5L);
        user.setLoginIdentifier(loginIdentifier);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(UserRole.STUDENT_SHOPPER);
        user.setDisplayName("Alice");
        return user;
    }

    private static void setId(User user, Long id) {
        try {
            var field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(user, id);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
