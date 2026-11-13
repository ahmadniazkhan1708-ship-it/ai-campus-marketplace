package com.campus.marketplace.user;

import com.campus.marketplace.domain.User;
import com.campus.marketplace.domain.UserRole;
import com.campus.marketplace.repository.UserRepository;
import com.campus.marketplace.web.dto.UserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse registerStudent(String loginIdentifier, String password, String displayName) {
        String normalizedLogin = normalizeLoginIdentifier(loginIdentifier);
        if (userRepository.existsByLoginIdentifier(normalizedLogin)) {
            throw new DuplicateLoginIdentifierException(normalizedLogin);
        }

        User user = new User();
        user.setLoginIdentifier(normalizedLogin);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(UserRole.STUDENT_SHOPPER);
        user.setDisplayName(normalizeDisplayName(displayName));
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public Optional<User> findByLoginIdentifier(String loginIdentifier) {
        return userRepository.findByLoginIdentifier(normalizeLoginIdentifier(loginIdentifier));
    }

    @Transactional(readOnly = true)
    public UserResponse verifyLogin(String loginIdentifier, String password) {
        User user = findByLoginIdentifier(loginIdentifier)
                .orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return UserResponse.from(user);
    }

    private static String normalizeLoginIdentifier(String loginIdentifier) {
        return loginIdentifier == null ? "" : loginIdentifier.trim();
    }

    private static String normalizeDisplayName(String displayName) {
        if (displayName == null) {
            return null;
        }
        String trimmed = displayName.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
