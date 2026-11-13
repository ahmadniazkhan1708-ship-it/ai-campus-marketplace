package com.campus.marketplace.web;

import com.campus.marketplace.domain.UserRole;
import com.campus.marketplace.security.UserSessionPrincipal;
import jakarta.servlet.http.Cookie;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;
import java.util.UUID;

public final class ApiSecurity {

    public static final String CSRF_COOKIE = "XSRF-TOKEN";
    public static final String CSRF_HEADER = "X-XSRF-TOKEN";

    private ApiSecurity() {
    }

    public static RequestPostProcessor csrf() {
        String token = UUID.randomUUID().toString();
        return request -> {
            request.setCookies(new Cookie(CSRF_COOKIE, token));
            request.addHeader(CSRF_HEADER, token);
            return request;
        };
    }

    public static RequestPostProcessor student(long userId) {
        return compose(authentication(userId, UserRole.STUDENT_SHOPPER), csrf());
    }

    public static RequestPostProcessor studentWithoutCsrf(long userId) {
        return authentication(userId, UserRole.STUDENT_SHOPPER);
    }

    public static RequestPostProcessor invalidCsrf() {
        return request -> {
            request.setCookies(new Cookie(CSRF_COOKIE, "cookie-token"));
            request.addHeader(CSRF_HEADER, "other-token");
            return request;
        };
    }

    public static RequestPostProcessor administrator(long userId) {
        return compose(authentication(userId, UserRole.CAMPUS_ADMINISTRATOR), csrf());
    }

    public static RequestPostProcessor administratorWithoutCsrf(long userId) {
        return authentication(userId, UserRole.CAMPUS_ADMINISTRATOR);
    }

    private static RequestPostProcessor authentication(long userId, UserRole role) {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                new UserSessionPrincipal(userId, "user-" + userId, "User " + userId, role),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))
        );
        return SecurityMockMvcRequestPostProcessors.authentication(authentication);
    }

    private static RequestPostProcessor compose(RequestPostProcessor first, RequestPostProcessor second) {
        return request -> second.postProcessRequest(first.postProcessRequest(request));
    }
}
