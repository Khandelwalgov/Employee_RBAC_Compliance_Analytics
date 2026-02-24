package com.ringcentral.rbac;

import com.ringcentral.rbac.modules.employee_management.entity.Employee;
import com.ringcentral.rbac.modules.employee_management.entity.Location;
import com.ringcentral.rbac.modules.employee_management.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class RecurisveCteTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmployeeRepository employeeRepository;

    public Employee createAndSave(String name, Employee manager, Location location ){
        Employee emp=new Employee();
        emp.setLocation(location);
        emp.setManager(manager);
        emp.setIsActive(true);
        emp.setFirstName(name);
        emp.setLastName("Bob");
        emp.setEmail(name+"@gmail.com");
        return entityManager.persist(emp);
    }

    @Test
    public void checkNumberOfSubordinatesFetched(){
        Location location = new Location();
        location.setName("London");
        location.setTimezoneId("Europe/London");
        location.setIsRemoteAllowed(true);

        Location saved = entityManager.persist(location);

        Employee m1 = createAndSave("Anaar", null, location);
        Employee m2= createAndSave("kali", m1,location);
        Employee m3=createAndSave("Disco", m2,location);
        Employee m4=createAndSave("Chali",m3,location);

        entityManager.flush();
        entityManager.clear();
        List<Employee> list1=employeeRepository.findAllReportsRecursive(m1.getId());
        List<Employee> list2=employeeRepository.findAllReportsRecursive(m2.getId());
        List<Employee> list3=employeeRepository.findAllReportsRecursive(m3.getId());

        assertEquals(3,list1.size());
        assertEquals(2,list2.size());
        assertEquals(1,list3.size());




    }
}
