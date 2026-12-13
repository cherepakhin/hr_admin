package ru.perm.v.hradmin.service;

import ru.perm.v.hradmin.dto.EmployeeUpdateDTO;
import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

public interface EmployeeService {
    Page<Employee> getAllEmployees(Pageable pageable);
    Employee getEmployeeById(Long id);
    Employee createEmployee(Employee employee);
    Employee updateEmployee(Long id, EmployeeUpdateDTO dto, Position position);
    void deleteEmployee(Long id);
    List<Employee> getEmployeesByPosition(Long positionId);
    Page<Employee> searchEmployees(String firstName, String lastName, List<Long> positionIds, String email, Pageable pageable);
    Optional<Employee> findByFirstNameAndLastName(String firstName, String lastName);
    Optional<Employee> findByEmail(String email);
}
