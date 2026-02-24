package com.ringcentral.rbac;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ringcentral.rbac.modules.auth.dto.OnboardingRequest;
import com.ringcentral.rbac.modules.auth.dto.UserDto;
import com.ringcentral.rbac.modules.employee_management.dto.EmployeeDto;
import com.ringcentral.rbac.modules.employee_management.entity.Employee;
import com.ringcentral.rbac.modules.employee_management.service.EmployeeService;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@SpringBootTest
@AutoConfigureMockMvc
public class OnboardingUnitTest {
    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper=new ObjectMapper();

    @MockitoBean
    private EmployeeService employeeService;

    @Test
    @WithMockUser(roles = "HR")
    public void succesfullyOnboardUsingHrRoleTest() throws Exception{
        OnboardingRequest request = new OnboardingRequest(new EmployeeDto(), new UserDto());


        when(employeeService.onboardEmployee(any(),any())).thenReturn(new Employee());
        mockMvc.perform(post("/api/admin/onboard").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    public void unsuccesfullyOnboardUsingEmployeeRoleTest() throws Exception{
        OnboardingRequest request = new OnboardingRequest(new EmployeeDto(), new UserDto());


        when(employeeService.onboardEmployee(any(),any())).thenReturn(new Employee());
        mockMvc.perform(post("/api/admin/onboard").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    public void unsuccesfullyOnboardUsingManagerRoleTest() throws Exception{
        OnboardingRequest request = new OnboardingRequest(new EmployeeDto(), new UserDto());


        when(employeeService.onboardEmployee(any(),any())).thenReturn(new Employee());
        mockMvc.perform(post("/api/admin/onboard").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "AUDITOR")
    public void unsuccesfullyOnboardUsingAuditorRoleTest() throws Exception{
        OnboardingRequest request = new OnboardingRequest(new EmployeeDto(), new UserDto());


        when(employeeService.onboardEmployee(any(),any())).thenReturn(new Employee());
        mockMvc.perform(post("/api/admin/onboard").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isForbidden());
    }
}
