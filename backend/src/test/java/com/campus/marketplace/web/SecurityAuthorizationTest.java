package com.campus.marketplace.web;

import com.campus.marketplace.cart.CartService;
import com.campus.marketplace.catalogue.CatalogueService;
import com.campus.marketplace.domain.OrderStatus;
import com.campus.marketplace.domain.UserRole;
import com.campus.marketplace.order.OrderService;
import com.campus.marketplace.security.SecurityConfig;
import com.campus.marketplace.security.SessionLogin;
import com.campus.marketplace.security.UserSessionPrincipal;
import com.campus.marketplace.user.InvalidCredentialsException;
import com.campus.marketplace.user.UserService;
import com.campus.marketplace.web.dto.CartResponse;
import com.campus.marketplace.web.dto.CategoryResponse;
import com.campus.marketplace.web.dto.CategorySummary;
import com.campus.marketplace.web.dto.OrderResponse;
import com.campus.marketplace.web.dto.ProductResponse;
import com.campus.marketplace.web.dto.UserResponse;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AuthController.class,
        CatalogueController.class,
        CartController.class,
        OrderController.class,
        AdminAuthorizationProbeController.class
})
@Import({SecurityConfig.class, SessionLogin.class, RestExceptionHandler.class})
class SecurityAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private CatalogueService catalogueService;

    @MockitoBean
    private CartService cartService;

    @MockitoBean
    private OrderService orderService;

    @Test
    void guestCanReadCatalogue() throws Exception {
        when(catalogueService.listCategories()).thenReturn(List.of(new CategoryResponse(1L, "snacks", "Snacks", 1)));
        when(catalogueService.listVisibleProducts(null)).thenReturn(List.of(sampleProduct()));
        when(catalogueService.getVisibleProduct(10L)).thenReturn(sampleProduct());

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("snacks"));
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Campus Notebook"));
        mockMvc.perform(get("/api/products/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void guestCannotAccessCartOrOrders() throws Exception {
        mockMvc.perform(get("/api/cart/7"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentication required"));
        mockMvc.perform(post("/api/orders/7/checkout")
                        .with(ApiSecurity.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pickupPoint":"Campus Gate A"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentication required"));
        mockMvc.perform(get("/api/orders/7").with(ApiSecurity.csrf()))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/orders/7/40/pay").with(ApiSecurity.csrf()))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/orders/7/40/cancel").with(ApiSecurity.csrf()))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(cartService);
        verifyNoInteractions(orderService);
    }

    @Test
    void studentCanAccessOwnCartAndOrders() throws Exception {
        when(cartService.getCart(7L)).thenReturn(new CartResponse(20L, 7L, List.of()));
        when(orderService.listOrders(7L)).thenReturn(List.of(sampleOrder(OrderStatus.PENDING, false)));
        when(orderService.checkout(7L, "Campus Gate A", null)).thenReturn(sampleOrder(OrderStatus.PENDING, false));
        when(orderService.pay(7L, 40L)).thenReturn(sampleOrder(OrderStatus.CONFIRMED, true));
        when(orderService.cancel(7L, 40L)).thenReturn(sampleOrder(OrderStatus.CANCELLED, false));

        mockMvc.perform(get("/api/cart/7").with(ApiSecurity.student(7L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(7));
        mockMvc.perform(get("/api/orders/7").with(ApiSecurity.student(7L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PENDING"));
        mockMvc.perform(post("/api/orders/7/checkout")
                        .with(ApiSecurity.student(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pickupPoint":"Campus Gate A"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.simulatedPaymentCompleted").value(false));
        mockMvc.perform(post("/api/orders/7/40/pay").with(ApiSecurity.student(7L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
        mockMvc.perform(post("/api/orders/7/40/cancel").with(ApiSecurity.student(7L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.simulatedPaymentCompleted").value(false));
    }

    @Test
    void studentCannotAccessAnotherUsersCartOrOrders() throws Exception {
        mockMvc.perform(get("/api/cart/8").with(ApiSecurity.student(7L)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You cannot access another user's resources"));
        mockMvc.perform(get("/api/orders/8").with(ApiSecurity.student(7L)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/orders/8/checkout")
                        .with(ApiSecurity.student(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pickupPoint":"Campus Gate A"}
                                """))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/orders/8/40/pay").with(ApiSecurity.student(7L)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/orders/8/40/cancel").with(ApiSecurity.student(7L)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(cartService);
        verifyNoInteractions(orderService);
    }

    @Test
    void wrongPasswordReturnsUnauthorizedAndDoesNotCreateASession() throws Exception {
        when(userService.verifyLogin("alice", "wrong")).thenThrow(new InvalidCredentialsException());
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/api/auth/login")
                        .session(session)
                        .with(ApiSecurity.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"loginIdentifier":"alice","password":"wrong"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid login identifier or password"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        assertThat(session.getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY)).isNull();
        mockMvc.perform(get("/api/cart/7").session(session).with(ApiSecurity.csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void successfulLoginPersistsTheSessionAndRotatesTheSessionId() throws Exception {
        when(userService.verifyLogin("alice", "secret"))
                .thenReturn(new UserResponse(7L, "alice", UserRole.STUDENT_SHOPPER, "Alice"));
        when(cartService.getCart(7L)).thenReturn(new CartResponse(20L, 7L, List.of()));
        MockHttpSession existing = new MockHttpSession();
        String originalId = existing.getId();

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .session(existing)
                        .with(ApiSecurity.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"loginIdentifier":"alice","password":"secret"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.loginIdentifier").value("alice"))
                .andExpect(jsonPath("$.role").value("STUDENT_SHOPPER"))
                .andExpect(jsonPath("$.displayName").value("Alice"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn();

        MockHttpSession authenticated = (MockHttpSession) login.getRequest().getSession(false);
        assertThat(authenticated).isNotNull();
        assertThat(authenticated.getId()).isNotEqualTo(originalId);
        SecurityContext context = (SecurityContext) authenticated.getAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY
        );
        assertThat(context.getAuthentication().getPrincipal()).isInstanceOf(UserSessionPrincipal.class);
        UserSessionPrincipal principal = (UserSessionPrincipal) context.getAuthentication().getPrincipal();
        assertThat(principal.userId()).isEqualTo(7L);
        assertThat(principal.loginIdentifier()).isEqualTo("alice");
        assertThat(principal.displayName()).isEqualTo("Alice");
        assertThat(principal.role()).isEqualTo(UserRole.STUDENT_SHOPPER);
        assertThat(principal.toString()).doesNotContain("secret");
        assertThat(context.getAuthentication().getCredentials()).isNull();

        mockMvc.perform(get("/api/cart/7").session(authenticated).with(ApiSecurity.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(7));
    }

    @Test
    void logoutInvalidatesTheSession() throws Exception {
        when(userService.verifyLogin("alice", "secret"))
                .thenReturn(new UserResponse(7L, "alice", UserRole.STUDENT_SHOPPER, "Alice"));
        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .with(ApiSecurity.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"loginIdentifier":"alice","password":"secret"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

        mockMvc.perform(post("/api/auth/logout").session(session).with(ApiSecurity.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logged out"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        assertThat(session.isInvalid()).isTrue();
        mockMvc.perform(get("/api/cart/7").with(ApiSecurity.csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void publicRegistrationCannotCreateAnAdministrator() throws Exception {
        when(userService.registerStudent("ada", "secret", null))
                .thenReturn(new UserResponse(4L, "ada", UserRole.STUDENT_SHOPPER, null));

        mockMvc.perform(post("/api/auth/register")
                        .with(ApiSecurity.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"loginIdentifier":"ada","password":"secret","role":"CAMPUS_ADMINISTRATOR"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("STUDENT_SHOPPER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        verify(userService).registerStudent("ada", "secret", null);
    }

    @Test
    void studentsCannotAccessAdministratorRoutes() throws Exception {
        mockMvc.perform(get("/api/admin/probe").with(ApiSecurity.student(7L)))
                .andExpect(status().isForbidden());
    }

    @Test
    void administratorsAreAuthorizedForAdministratorRoutes() throws Exception {
        mockMvc.perform(get("/api/admin/probe").with(ApiSecurity.administrator(1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authorized").value(true));
    }

    @Test
    void csrfProtectionRejectsMissingAndInvalidTokens() throws Exception {
        mockMvc.perform(post("/api/orders/7/checkout")
                        .with(ApiSecurity.studentWithoutCsrf(7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pickupPoint":"Campus Gate A"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("CSRF")));

        mockMvc.perform(post("/api/orders/7/checkout")
                        .with(ApiSecurity.studentWithoutCsrf(7L))
                        .with(ApiSecurity.invalidCsrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pickupPoint":"Campus Gate A"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("CSRF")));

        verifyNoInteractions(orderService);
    }

    @Test
    void csrfCookieAndHeaderAuthorizeAStateChangingRequest() throws Exception {
        MvcResult csrf = mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headerName").value("X-XSRF-TOKEN"))
                .andReturn();
        Cookie cookie = csrf.getResponse().getCookie(ApiSecurity.CSRF_COOKIE);
        assertThat(cookie).isNotNull();
        assertThat(cookie.isHttpOnly()).isFalse();
        assertThat(cookie.getValue()).isNotBlank();

        when(orderService.checkout(7L, "Campus Gate A", null)).thenReturn(sampleOrder(OrderStatus.PENDING, false));
        mockMvc.perform(post("/api/orders/7/checkout")
                        .with(ApiSecurity.studentWithoutCsrf(7L))
                        .cookie(cookie)
                        .header(ApiSecurity.CSRF_HEADER, cookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pickupPoint":"Campus Gate A"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void credentialedCorsAllowsOnlyTheConfiguredOrigin() throws Exception {
        when(catalogueService.listVisibleProducts(null)).thenReturn(List.of());

        mockMvc.perform(options("/api/products")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Content-Type,X-XSRF-TOKEN"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));

        mockMvc.perform(get("/api/products").header(HttpHeaders.ORIGIN, "http://localhost:5173"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));

        mockMvc.perform(get("/api/products").header(HttpHeaders.ORIGIN, "http://evil.example"))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        mockMvc.perform(options("/api/products")
                        .header(HttpHeaders.ORIGIN, "https://evil.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    private static ProductResponse sampleProduct() {
        return new ProductResponse(
                10L,
                "Campus Notebook",
                "Ruled notebook",
                new BigDecimal("12.50"),
                8,
                "Campus Gate A",
                false,
                new CategorySummary(1L, "stationery", "Stationery")
        );
    }

    private static OrderResponse sampleOrder(OrderStatus status, boolean paid) {
        return new OrderResponse(
                40L,
                7L,
                status,
                "Campus Gate A",
                null,
                paid,
                List.of(),
                Instant.parse("2026-11-13T00:00:00Z"),
                Instant.parse("2026-11-13T00:00:00Z")
        );
    }
}
