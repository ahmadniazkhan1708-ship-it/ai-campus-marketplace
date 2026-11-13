package com.campus.marketplace.security;

import com.campus.marketplace.web.dto.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SessionLogin {

    private final SecurityContextRepository securityContextRepository;
    private final CsrfTokenRepository csrfTokenRepository;

    public SessionLogin(SecurityContextRepository securityContextRepository, CsrfTokenRepository csrfTokenRepository) {
        this.securityContextRepository = securityContextRepository;
        this.csrfTokenRepository = csrfTokenRepository;
    }

    public void establish(UserResponse user, HttpServletRequest request, HttpServletResponse response) {
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        UserSessionPrincipal principal = new UserSessionPrincipal(
                user.id(),
                user.loginIdentifier(),
                user.displayName(),
                user.role()
        );
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.role().name()))
        );
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        this.securityContextRepository.saveContext(context, request, response);
        rotateCsrfToken(request, response);
    }

    public void logout(HttpServletRequest request, HttpServletResponse response) {
        SecurityContextLogoutHandler handler = new SecurityContextLogoutHandler();
        handler.setSecurityContextRepository(this.securityContextRepository);
        handler.logout(request, response, SecurityContextHolder.getContext().getAuthentication());
        rotateCsrfToken(request, response);
    }

    public CsrfToken currentCsrfToken(HttpServletRequest request, HttpServletResponse response) {
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (token == null) {
            token = this.csrfTokenRepository.generateToken(request);
            this.csrfTokenRepository.saveToken(token, request, response);
            request.setAttribute(CsrfToken.class.getName(), token);
            request.setAttribute(token.getParameterName(), token);
        }
        token.getToken();
        return token;
    }

    private void rotateCsrfToken(HttpServletRequest request, HttpServletResponse response) {
        this.csrfTokenRepository.saveToken(null, request, response);
        CsrfToken token = this.csrfTokenRepository.generateToken(request);
        this.csrfTokenRepository.saveToken(token, request, response);
        request.setAttribute(CsrfToken.class.getName(), token);
        request.setAttribute(token.getParameterName(), token);
    }
}
