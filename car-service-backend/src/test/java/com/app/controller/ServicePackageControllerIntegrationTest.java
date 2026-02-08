package com.app.controller;

import com.app.config.WebSecurityConfig;
import com.app.controller.ServicePackageCRUDController.ServicePackageCreateDTO;
import com.app.customException.GlobalExceptionHandler;
import com.app.customException.UnAuthenticatedHandler;
import com.app.filters.JwtAuthenticationFilter;
import com.app.pojos.ServicePackage;
import com.app.service.ServicePackageService;
import com.app.utils.JwtTokenUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ServicePackageCRUDController.class)
@Import({ WebSecurityConfig.class, JwtAuthenticationFilter.class, UnAuthenticatedHandler.class,
        GlobalExceptionHandler.class })
@ActiveProfiles("test")
public class ServicePackageControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private JwtTokenUtil jwtTokenUtil;

    @MockBean
    private ServicePackageService servicePackageService;

    @MockBean
    private UserDetailsService userDetailsService;

    private String adminToken = "mocked-admin-token";

    @BeforeEach
    public void setup() {
        // Mock UserDetailsService for JwtAuthenticationFilter
        UserDetails adminDetails = org.springframework.security.core.userdetails.User
                .withUsername("admin@carservice.com")
                .password("admin123")
                .roles("ADMIN")
                .build();

        Mockito.when(userDetailsService.loadUserByUsername("admin@carservice.com"))
                .thenReturn(adminDetails);

        // Mock JwtTokenUtil
        Mockito.when(jwtTokenUtil.getUsernameFromToken(adminToken)).thenReturn("admin@carservice.com");
        Mockito.when(jwtTokenUtil.validateToken(eq(adminToken), any(UserDetails.class))).thenReturn(true);
    }

    @Test
    public void testGetAllServicePackages() throws Exception {
        ServicePackage sp = new ServicePackage();
        sp.setPackageId(1L);
        sp.setPackageName("Basic Service");
        sp.setPackagePrice(100.0);
        sp.setActive(true);

        Mockito.when(servicePackageService.findAll()).thenReturn(Collections.singletonList(sp));
        Mockito.when(servicePackageService.findAllActive()).thenReturn(Collections.singletonList(sp));

        mockMvc.perform(get("/servicepackages/all")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].packageName").value("Basic Service"));
    }

    @Test
    public void testCreateServicePackage() throws Exception {
        ServicePackageCreateDTO createDTO = new ServicePackageCreateDTO();
        createDTO.setPackageName("New Package");
        createDTO.setPackageDescription("Test Description");
        createDTO.setPackagePrice(1500.0);
        createDTO.setActive(true);

        ServicePackage savedPackage = new ServicePackage();
        savedPackage.setPackageId(10L);
        savedPackage.setPackageName(createDTO.getPackageName());
        savedPackage.setPackageDescription(createDTO.getPackageDescription());
        savedPackage.setPackagePrice(createDTO.getPackagePrice());
        savedPackage.setActive(createDTO.getActive());

        Mockito.when(servicePackageService.findAll()).thenReturn(Collections.emptyList()); // No duplicates
        Mockito.when(servicePackageService.saveServicePackage(any(ServicePackage.class))).thenReturn(savedPackage);

        mockMvc.perform(post("/servicepackages/create")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.packageName").value(createDTO.getPackageName()));
    }

    @Test
    public void testCreateServicePackageWithoutAuth() throws Exception {
        ServicePackageCreateDTO createDTO = new ServicePackageCreateDTO();
        createDTO.setPackageName("Test Package No Auth");
        createDTO.setPackageDescription("Test Description");
        createDTO.setPackagePrice(1500.0);
        createDTO.setActive(true);

        mockMvc.perform(post("/servicepackages/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isUnauthorized()); // Expect 401 (Unauthorized) as it's blocked by Security Filter
    }
}