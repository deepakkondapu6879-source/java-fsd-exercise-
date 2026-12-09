package com.example.employeemanagement.controller;
import com.example.employeemanagement.model.Employee;
import com.example.employeemanagement.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
 private final EmployeeService service;
 public EmployeeController(EmployeeService service){this.service=service;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED)
 public Employee create(@Valid @RequestBody Employee e){e.setId(null);return service.create(e);}
 @GetMapping public List<Employee> all(){return service.getAll();}
 @GetMapping("/{id}") public Employee one(@PathVariable String id){return service.getById(id);}
 @PutMapping("/{id}") public Employee update(@PathVariable String id,@Valid @RequestBody Employee e){return service.update(id,e);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable String id){service.delete(id);}
 @GetMapping("/department/{department}") public List<Employee> department(@PathVariable String department){return service.byDepartment(department);}
}
