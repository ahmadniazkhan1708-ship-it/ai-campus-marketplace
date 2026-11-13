package com.campus.marketplace.web;

import com.campus.marketplace.domain.UserRole;
import com.campus.marketplace.security.SecurityConfig;
import com.campus.marketplace.security.SessionLogin;
import com.campus.marketplace.user.DuplicateLoginIdentifierException;
import com.campus.marketplace.user.InvalidCredentialsException;
import com.campus.marketplace.user.UserService;
import com.campus.marketplace.web.dto.UserResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@Import({SecurityConfig.class, SessionLogin.class, RestExceptionHandler.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void registerReturnsCreatedStudentWithoutPasswordFields() throws Exception {
        when(userService.registerStudent("alice", "secret", "Alice"))
                .thenReturn(new UserResponse(3L, "alice", UserRole.STUDENT_SHOPPER, "Alice"));

        mockMvc.perform(post("/api/auth/register").with(ApiSecurity.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"loginIdentifier":"alice","password":"secret","displayName":"Alice","role":"CAMPUS_ADMINISTRATOR"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.loginIdentifier").value("alice"))
                .andExpect(jsonPath("$.role").value("STUDENT_SHOPPER"))
                .andExpect(jsonPath("$.displayName").value("Alice"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        verify(userService).registerStudent("alice", "secret", "Alice");
    }

    @Test
    void registerRejectsDuplicateLoginIdentifier() throws Exception {
        when(userService.registerStudent(eq("alice"), eq("secret"), isNull()))
                .thenThrow(new DuplicateLoginIdentifierException("alice"));

        mockMvc.perform(post("/api/auth/register").with(ApiSecurity.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"loginIdentifier":"alice","password":"secret"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Login identifier already exists"));
    }

    @Test
    void registerRejectsMissingFields() throws Exception {
        mockMvc.perform(post("/api/auth/register").with(ApiSecurity.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void loginReturnsMinimumUserInformation() throws Exception {
        when(userService.verifyLogin("alice", "secret"))
                .thenReturn(new UserResponse(3L, "alice", UserRole.STUDENT_SHOPPER, "Alice"));

        mockMvc.perform(post("/api/auth/login").with(ApiSecurity.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"loginIdentifier":"alice","password":"secret"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.loginIdentifier").value("alice"))
                .andExpect(jsonPath("$.role").value("STUDENT_SHOPPER"))
                .andExpect(jsonPath("$.displayName").value("Alice"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void loginRejectsIncorrectPassword() throws Exception {
        when(userService.verifyLogin("alice", "wrong"))
                .thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/api/auth/login").with(ApiSecurity.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"loginIdentifier":"alice","password":"wrong"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid login identifier or password"));
    }

    @Test
    void loginRejectsUnknownUser() throws Exception {
        when(userService.verifyLogin("nobody", "secret"))
                .thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/api/auth/login").with(ApiSecurity.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"loginIdentifier":"nobody","password":"secret"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid login identifier or password"));
    }
}
