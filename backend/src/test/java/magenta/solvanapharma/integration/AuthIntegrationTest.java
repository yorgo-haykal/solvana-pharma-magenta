package magenta.solvanapharma.integration;

import magenta.solvanapharma.enums.Role;
import magenta.solvanapharma.enums.UserStatus;
import magenta.solvanapharma.model.User;
import magenta.solvanapharma.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request
        .MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result
        .MockMvcResultMatchers.*;

import jakarta.servlet.http.Cookie;
import com.jayway.jsonpath.JsonPath;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    private static final String PASSWORD = "TestPassword123!";
    private static final String ADMIN_EMAIL = "admin@test.example";
    private static final String INACTIVE_EMAIL = "inactive@test.example";
    private static final String PENDING_EMAIL = "pending@test.example";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        cleanUp();

        createUser(ADMIN_EMAIL, Role.ADMIN, UserStatus.ACTIVE);
        createUser(INACTIVE_EMAIL, Role.QUALITY, UserStatus.INACTIVE);
        createUser(PENDING_EMAIL, Role.QUALITY, UserStatus.PENDING);
    }

    @AfterEach
    void tearDown() {
        cleanUp();
    }

    private void cleanUp() {
        deleteTestUser(ADMIN_EMAIL);
        deleteTestUser(INACTIVE_EMAIL);
        deleteTestUser(PENDING_EMAIL);
    }

    private void deleteTestUser(String email) {
        userRepository.findByEmail(email)
                .ifPresent(userRepository::delete);
    }

    private User createUser(String email, Role role, UserStatus status) {
        User user = new User();

        user.setFirstName("Test");
        user.setLastName("User");
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(PASSWORD));
        user.setRole(role);
        user.setStatus(status);

        return userRepository.save(user);
    }

    private static final String AUTH_URL = "/api/v1/auth";

    private String loginBody(String email, String password) {
        return """
            {
                "email": "%s",
                "password": "%s"
            }
            """.formatted(email, password);
    }

    private MockHttpSession loginAsAdmin() throws Exception {
        MvcResult result = mockMvc.perform(
                        post(AUTH_URL + "/login")
                                .with(realCsrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginBody(ADMIN_EMAIL, PASSWORD))
                )
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) result.getRequest().getSession(false);

        assertNotNull(session);

        return session;
    }

    private RequestPostProcessor realCsrf() throws Exception {
        MvcResult result = mockMvc.perform(get(AUTH_URL + "/csrf"))
                .andExpect(status().isOk())
                .andReturn();

        Cookie csrfCookie = result.getResponse()
                .getCookie("XSRF-TOKEN");

        assertNotNull(csrfCookie);

        String responseBody = result.getResponse()
                .getContentAsString();

        String token = JsonPath.read(responseBody, "$.token");
        String headerName = JsonPath.read(responseBody, "$.headerName");

        assertEquals("X-XSRF-TOKEN", headerName);

        return request -> {
            request.setCookies(csrfCookie);
            request.addHeader(headerName, token);
            return request;
        };
    }

    @Test
    void shouldInitializeTestUsers() {
        assertTrue(userRepository.findByEmail(ADMIN_EMAIL).isPresent());
        assertTrue(userRepository.findByEmail(INACTIVE_EMAIL).isPresent());
        assertTrue(userRepository.findByEmail(PENDING_EMAIL).isPresent());
    }

    @Test
    void shouldReturnCsrfToken() throws Exception {
        mockMvc.perform(get(AUTH_URL + "/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.headerName").value("X-XSRF-TOKEN"))
                .andExpect(cookie().exists("XSRF-TOKEN"));
    }

    @Test
    void shouldLoginSuccessfully() throws Exception {
        MvcResult result = mockMvc.perform(
                        post(AUTH_URL + "/login")
                                .with(realCsrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginBody(ADMIN_EMAIL, PASSWORD))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(ADMIN_EMAIL))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn();

        assertNotNull(result.getRequest().getSession(false));
    }

    @Test
    void shouldRejectWrongPassword() throws Exception {
        mockMvc.perform(
                        post(AUTH_URL + "/login")
                                .with(realCsrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginBody(ADMIN_EMAIL, "WrongPassword"))
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectUnknownEmail() throws Exception {
        mockMvc.perform(
                        post(AUTH_URL + "/login")
                                .with(realCsrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginBody(
                                        "unknown@test.example", PASSWORD))
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectInactiveAccount() throws Exception {
        mockMvc.perform(
                        post(AUTH_URL + "/login")
                                .with(realCsrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginBody(INACTIVE_EMAIL, PASSWORD))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectPendingAccount() throws Exception {
        mockMvc.perform(
                        post(AUTH_URL + "/login")
                                .with(realCsrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginBody(PENDING_EMAIL, PASSWORD))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectInactiveAccountWithWrongPassword() throws Exception {
        mockMvc.perform(
                        post(AUTH_URL + "/login")
                                .with(realCsrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginBody(
                                        INACTIVE_EMAIL, "WrongPassword"))
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectLoginWithoutCsrf() throws Exception {
        mockMvc.perform(
                        post(AUTH_URL + "/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginBody(ADMIN_EMAIL, PASSWORD))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectInvalidCsrfToken() throws Exception {
        mockMvc.perform(
                        post(AUTH_URL + "/login")
                                .with(realCsrf())
                                .with(request -> {
                                    request.removeHeader("X-XSRF-TOKEN");
                                    request.addHeader("X-XSRF-TOKEN", "invalid-token");
                                    return request;
                                })
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginBody(ADMIN_EMAIL, PASSWORD))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnAuthenticatedUser() throws Exception {
        MockHttpSession session = loginAsAdmin();

        mockMvc.perform(
                        get(AUTH_URL + "/me")
                                .session(session)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(ADMIN_EMAIL))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void shouldRejectUnauthenticatedUser() throws Exception {
        mockMvc.perform(get(AUTH_URL + "/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldLogoutSuccessfully() throws Exception {
        MockHttpSession session = loginAsAdmin();

        mockMvc.perform(
                        post(AUTH_URL + "/logout")
                                .session(session)
                                .with(realCsrf())
                )
                .andExpect(status().isNoContent());

        assertTrue(session.isInvalid());
    }

    @Test
    void shouldRejectAccessAfterLogout() throws Exception {
        MockHttpSession session = loginAsAdmin();

        mockMvc.perform(
                        post(AUTH_URL + "/logout")
                                .session(session)
                                .with(realCsrf())
                )
                .andExpect(status().isNoContent());

        assertTrue(session.isInvalid());

        mockMvc.perform(get(AUTH_URL + "/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldUpdateLastLogin() throws Exception {
        User beforeLogin = userRepository.findByEmail(ADMIN_EMAIL)
                .orElseThrow();

        assertNull(beforeLogin.getLastLogin());

        loginAsAdmin();

        User afterLogin = userRepository.findByEmail(ADMIN_EMAIL)
                .orElseThrow();

        assertNotNull(afterLogin.getLastLogin());
    }

    @Test
    void shouldNotExposePassword() throws Exception {
        mockMvc.perform(
                        post(AUTH_URL + "/login")
                                .with(realCsrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginBody(ADMIN_EMAIL, PASSWORD))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.passwordHash").doesNotHaveJsonPath());

        MockHttpSession session = loginAsAdmin();

        mockMvc.perform(
                        get(AUTH_URL + "/me")
                                .session(session)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.passwordHash").doesNotHaveJsonPath());
    }

    @Test
    void shouldPreventSessionFixation() throws Exception {
        MockHttpSession initialSession = new MockHttpSession();

        String initialSessionId = initialSession.getId();

        MvcResult result = mockMvc.perform(
                        post(AUTH_URL + "/login")
                                .session(initialSession)
                                .with(realCsrf())
                                .with(request -> {
                                    request.setRequestedSessionId(initialSessionId);
                                    request.setRequestedSessionIdValid(true);
                                    request.setRequestedSessionIdFromCookie(true);
                                    return request;
                                })
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginBody(ADMIN_EMAIL, PASSWORD))
                )
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession authenticatedSession =
                (MockHttpSession) result.getRequest().getSession(false);

        assertNotNull(authenticatedSession);

        assertNotEquals(
                initialSessionId,
                authenticatedSession.getId()
        );
    }

    @Test
    void shouldRejectInvalidLoginRequest() throws Exception {
        mockMvc.perform(
                        post(AUTH_URL + "/login")
                                .with(realCsrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                    {
                                        "email": "invalid-email",
                                        "password": ""
                                    }
                                    """)
                )
                .andExpect(status().isBadRequest());
    }


}