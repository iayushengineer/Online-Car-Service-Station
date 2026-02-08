package com.app.controller;

import com.app.dto.LoginRequestDTO;
import com.app.pojos.User;
import com.app.pojos.User.Role;
import com.app.pojos.User.UserType;
import com.app.service.*;
import com.app.utils.JwtTokenUtil;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
public class AuthControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private UserService userService;

    @MockBean
    private AdminService adminService;
    @MockBean
    private VendorService vendorService;
    @MockBean
    private EmployeeService employeeService;
    @MockBean
    private CustomerService customerService;

    // We can use the real JwtTokenUtil or mock it. Using real one needs secret
    // property.
    // If test profile has it, good. If not, mock it. Let's try mocking to be safe
    // or spy?
    // The integration test expects a token in response.
    // Let's assume real JwtTokenUtil works if context loads.

    private MockMvc mockMvc;

    @Test
    public void testLoginWithValidCredentials() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        // Mock AuthenticationManager
        Authentication authentication = Mockito.mock(Authentication.class);
        Mockito.when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        // Mock User
        User mockUser = new User();
        mockUser.setEmail("admin@carservice.com");
        mockUser.setId(1L);
        mockUser.setPassword("encodedPwd");
        mockUser.setRole(Role.ADMIN);
        mockUser.setUserType(UserType.ADMIN);
        mockUser.setActive(1); // 1 = Active

        Mockito.when(userService.findByEmail("admin@carservice.com")).thenReturn(mockUser);

        LoginRequestDTO loginRequest = new LoginRequestDTO();
        loginRequest.setEmail("admin@carservice.com");
        loginRequest.setPassword("admin123");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data.token").exists());
    }

    @Test
    public void testLoginWithInvalidCredentials() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        Mockito.when(userService.findByEmail("invalid@email.com")).thenReturn(null);

        // Ensure AuthManager throws exception or User return null check
        Mockito.when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(
                        new org.springframework.security.authentication.BadCredentialsException("Invalid credentials"));

        LoginRequestDTO loginRequest = new LoginRequestDTO();
        loginRequest.setEmail("invalid@email.com");
        loginRequest.setPassword("wrongpassword");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testLoginWithMissingCredentials() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest());
    }
}