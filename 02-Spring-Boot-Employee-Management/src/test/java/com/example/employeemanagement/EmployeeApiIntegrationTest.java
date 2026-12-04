package com.example.employeemanagement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Exercises the API over HTTP using an isolated H2 database. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:employees;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class EmployeeApiIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testsEmployeeCrudSearchAndValidationOverHttp() {
        Map<String, Object> sampleRequest = employeeRequest(
                "Karthik", "karthik@gmail.com", "9876543210", "IT",
                "Software Developer", 35000.0, "2026-12-03");

        ResponseEntity<Map> created = restTemplate.postForEntity("/employees", sampleRequest, Map.class);
        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        assertNotNull(created.getBody());
        Long employeeId = ((Number) created.getBody().get("id")).longValue();
        assertEquals("Karthik", created.getBody().get("name"));
        assertEquals("IT", created.getBody().get("department"));
        assertEquals("2026-12-03", created.getBody().get("joiningDate"));

        ResponseEntity<List<Map<String, Object>>> allEmployees = restTemplate.exchange(
                "/employees", HttpMethod.GET, null, new ParameterizedTypeReference<>() { });
        assertEquals(HttpStatus.OK, allEmployees.getStatusCode());
        assertNotNull(allEmployees.getBody());
        assertEquals(1, allEmployees.getBody().size());

        ResponseEntity<Map> byId = restTemplate.getForEntity("/employees/{id}", Map.class, employeeId);
        assertEquals(HttpStatus.OK, byId.getStatusCode());
        assertEquals(employeeId.intValue(), ((Number) byId.getBody().get("id")).intValue());

        ResponseEntity<List<Map<String, Object>>> byName = restTemplate.exchange(
                "/employees/search?name=Karthik", HttpMethod.GET, null,
                new ParameterizedTypeReference<>() { });
        assertEquals(HttpStatus.OK, byName.getStatusCode());
        assertEquals(1, byName.getBody().size());

        ResponseEntity<List<Map<String, Object>>> byDepartment = restTemplate.exchange(
                "/employees/department/IT", HttpMethod.GET, null,
                new ParameterizedTypeReference<>() { });
        assertEquals(HttpStatus.OK, byDepartment.getStatusCode());
        assertEquals(1, byDepartment.getBody().size());

        Map<String, Object> updateRequest = employeeRequest(
                "Karthik Kumar", "karthik@gmail.com", "9876543211", "Engineering",
                "Senior Software Developer", 42000.0, "2026-12-03");
        ResponseEntity<Map> updated = restTemplate.exchange("/employees/{id}", HttpMethod.PUT,
                new HttpEntity<>(updateRequest), Map.class, employeeId);
        assertEquals(HttpStatus.OK, updated.getStatusCode());
        assertEquals("Karthik Kumar", updated.getBody().get("name"));
        assertEquals("Engineering", updated.getBody().get("department"));
        assertEquals(42000.0, ((Number) updated.getBody().get("salary")).doubleValue());

        assertEquals(HttpStatus.CONFLICT,
                restTemplate.postForEntity("/employees", sampleRequest, Map.class).getStatusCode());

        Map<String, Object> invalidEmail = employeeRequest(
                "Invalid Email", "not-an-email", "9876543210", "IT", "Developer", 35000.0, "2026-12-03");
        assertEquals(HttpStatus.BAD_REQUEST,
                restTemplate.postForEntity("/employees", invalidEmail, Map.class).getStatusCode());

        Map<String, Object> invalidPhone = employeeRequest(
                "Invalid Phone", "bad-phone@example.com", "12345", "IT", "Developer", 35000.0, "2026-12-03");
        assertEquals(HttpStatus.BAD_REQUEST,
                restTemplate.postForEntity("/employees", invalidPhone, Map.class).getStatusCode());

        Map<String, Object> invalidSalary = employeeRequest(
                "Invalid Salary", "bad-salary@example.com", "9876543210", "IT", "Developer", 0.0, "2026-12-03");
        assertEquals(HttpStatus.BAD_REQUEST,
                restTemplate.postForEntity("/employees", invalidSalary, Map.class).getStatusCode());

        Map<String, Object> invalidDate = employeeRequest(
                "Invalid Date", "bad-date@example.com", "9876543210", "IT", "Developer", 35000.0, "not-a-date");
        assertEquals(HttpStatus.BAD_REQUEST,
                restTemplate.postForEntity("/employees", invalidDate, Map.class).getStatusCode());

        long missingId = 999999L;
        assertEquals(HttpStatus.NOT_FOUND,
                restTemplate.getForEntity("/employees/{id}", Map.class, missingId).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, restTemplate.exchange("/employees/{id}", HttpMethod.PUT,
                new HttpEntity<>(updateRequest), Map.class, missingId).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, restTemplate.exchange("/employees/{id}", HttpMethod.DELETE,
                null, Void.class, missingId).getStatusCode());

        ResponseEntity<Void> deleted = restTemplate.exchange("/employees/{id}", HttpMethod.DELETE,
                null, Void.class, employeeId);
        assertEquals(HttpStatus.NO_CONTENT, deleted.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                restTemplate.getForEntity("/employees/{id}", Map.class, employeeId).getStatusCode());
    }

    private Map<String, Object> employeeRequest(String name, String email, String phone, String department,
                                                String designation, Double salary, String joiningDate) {
        Map<String, Object> request = new HashMap<>();
        request.put("name", name);
        request.put("email", email);
        request.put("phone", phone);
        request.put("department", department);
        request.put("designation", designation);
        request.put("salary", salary);
        request.put("joiningDate", joiningDate);
        return request;
    }
}
