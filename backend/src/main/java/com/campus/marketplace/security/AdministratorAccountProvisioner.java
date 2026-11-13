package com.campus.marketplace.security;

import com.campus.marketplace.domain.User;
import com.campus.marketplace.domain.UserRole;
import com.campus.marketplace.repository.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdministratorAccountProvisioner implements ApplicationRunner {

    static final String LOGIN_PROPERTY = "CAMPUS_ADMIN_LOGIN";
    static final String PASSWORD_PROPERTY = "CAMPUS_ADMIN_PASSWORD";

    private final Environment environment;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdministratorAccountProvisioner(
            Environment environment,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.environment = environment;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        provision(
                this.environment.getProperty(LOGIN_PROPERTY),
                this.environment.getProperty(PASSWORD_PROPERTY)
        );
    }

    void provision(String login, String password) {
        String normalizedLogin = blankToNull(login);
        String normalizedPassword = blankToNull(password);
        if (normalizedLogin == null && normalizedPassword == null) {
            return;
        }
        if (normalizedLogin == null || normalizedPassword == null) {
            throw new IllegalStateException(
                    "CAMPUS_ADMIN_LOGIN and CAMPUS_ADMIN_PASSWORD must both be set or both be omitted"
            );
        }

        this.userRepository.findByLoginIdentifier(normalizedLogin).ifPresentOrElse(existing -> {
            if (existing.getRole() != UserRole.CAMPUS_ADMINISTRATOR) {
                throw new IllegalStateException(
                        "CAMPUS_ADMIN_LOGIN is already registered as a student shopper and was not promoted"
                );
            }
        }, () -> {
            User administrator = new User();
            administrator.setLoginIdentifier(normalizedLogin);
            administrator.setPasswordHash(this.passwordEncoder.encode(normalizedPassword));
            administrator.setRole(UserRole.CAMPUS_ADMINISTRATOR);
            this.userRepository.save(administrator);
        });
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
