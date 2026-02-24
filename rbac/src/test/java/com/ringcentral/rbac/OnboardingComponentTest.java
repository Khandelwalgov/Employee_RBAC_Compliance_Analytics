package com.ringcentral.rbac;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ringcentral.rbac.modules.auth.dto.OnboardingRequest;
import com.ringcentral.rbac.modules.auth.dto.UserDto;
import com.ringcentral.rbac.modules.auth.repository.UserRepository;
import com.ringcentral.rbac.modules.employee_management.dto.EmployeeDto;
import com.ringcentral.rbac.modules.employee_management.entity.Employee;
import com.ringcentral.rbac.modules.employee_management.entity.Location;
import com.ringcentral.rbac.modules.employee_management.repository.EmployeeRepository;
import com.ringcentral.rbac.modules.employee_management.repository.LocationRepository;
import com.ringcentral.rbac.modules.employee_management.service.EmployeeService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.mapstruct.control.MappingControl;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",       // Force Hibernate to create tables
        "spring.jpa.defer-datasource-initialization=true", // Defer until Hibernate is ready
        "spring.sql.init.mode=never"                       // Prevents conflict with real SQL scripts
})
@AutoConfigureMockMvc
@Transactional
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY) // Automatically swaps MySQL for H2
public class OnboardingComponentTest {
    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper=new ObjectMapper();
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LocationRepository locationRepository;




    @Autowired
    private EmployeeService employeeService;
    private EmployeeDto employeeDto;
    private UserDto userDto;
    @BeforeEach
    public void setUp(){
        employeeDto=new EmployeeDto(null,null,null,1,"London",null,null,"Bob","Builder","bob@karkedikhayenge.com","manager",true);
        userDto=new UserDto();
        userDto.setPassword("hello");
        userDto.setUsername("Bob The Builder");
        userDto.setIsEnabled(true);

        Location location=new Location();
        location.setName("London");
        location.setTimezoneId("Europe/London");
        location.setId(1);

        locationRepository.save(location);

    }

    @Test
    @WithMockUser(roles = "HR")
    public void succesfullyOnboardUsingHrRoleTest() throws Exception{

        OnboardingRequest request = new OnboardingRequest(employeeDto,userDto);

        mockMvc.perform(post("/api/v1/admin/onboard").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        var savedUser = userRepository.findByUsername("Bob The Builder");
        assertTrue(savedUser.isPresent());

        var savedEmp = employeeRepository.findByEmail("bob@karkedikhayenge.com");
        assertTrue(savedEmp.isPresent());
        assertEquals(savedUser.get().getUsername(), userDto.getUsername());


        assertEquals(savedUser.get().getId(), savedEmp.get().getUser().getId());

    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    public void unsuccesfullyOnboardUsingEmployeeRoleTest() throws Exception{
        OnboardingRequest request = new OnboardingRequest(employeeDto,userDto);


        mockMvc.perform(post("/api/v1/admin/onboard").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isForbidden());
        var savedUser = userRepository.findByUsername("Bob The Builder");
        assertFalse(savedUser.isPresent());

        var savedEmp = employeeRepository.findByEmail("bob@karkedikhayenge.com");
        assertFalse(savedEmp.isPresent());

    }

    @Test
    @WithMockUser(roles = "MANAGER")
    public void unsuccesfullyOnboardUsingManagerRoleTest() throws Exception{
        OnboardingRequest request = new OnboardingRequest(employeeDto,userDto);


        mockMvc.perform(post("/api/v1/admin/onboard").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isForbidden());
        var savedUser = userRepository.findByUsername("Bob The Builder");
        assertFalse(savedUser.isPresent());

        var savedEmp = employeeRepository.findByEmail("bob@karkedikhayenge.com");
        assertFalse(savedEmp.isPresent());
    }

    @Test
    @WithMockUser(roles = "AUDITOR")
    public void unsuccesfullyOnboardUsingAuditorRoleTest() throws Exception{
        OnboardingRequest request = new OnboardingRequest(employeeDto,userDto);
        mockMvc.perform(post("/api/admin/onboard").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isNotFound());
        var savedUser = userRepository.findByUsername("Bob The Builder");
        assertFalse(savedUser.isPresent());
        var savedEmp = employeeRepository.findByEmail("bob@karkedikhayenge.com");
        assertFalse(savedEmp.isPresent());
    }
}
