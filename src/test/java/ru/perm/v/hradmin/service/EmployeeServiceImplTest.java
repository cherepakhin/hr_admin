package ru.perm.v.hradmin.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.perm.v.hradmin.dto.EmployeeDTO;
import ru.perm.v.hradmin.exception.EmployeeEmailAlreadyExistsException;
import ru.perm.v.hradmin.exception.EmployeeNotFoundException;
import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;
import ru.perm.v.hradmin.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Position position() {
        return new Position(1L, "Developer");
    }

    private Employee employee() {
        return new Employee(1L, "John", "Doe", "john@example.com", position());
    }

    private EmployeeDTO dto(String firstName, String email) {
        EmployeeDTO d = new EmployeeDTO();
        d.setFirstName(firstName);
        d.setLastName("Doe");
        d.setEmail(email);
        d.setPositionId(1L);
        return d;
    }

    // --- getAllEmployees ---

    @Test
    void getAllEmployeesWhenCalledReturnsPage() {
        List<Employee> content = List.of(employee());
        Page<Employee> page = new PageImpl<>(content);
        when(employeeRepository.findAll(any(Pageable.class))).thenReturn(page);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeService.getAllEmployees(pageable);

        assertEquals(1, result.getTotalElements());
        verify(employeeRepository).findAll(pageable);
    }

    // --- getEmployeeById ---

    @Test
    void getEmployeeByIdWhenExistsReturnsEmployee() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee()));

        Employee result = employeeService.getEmployeeById(1L);

        assertEquals("John", result.getFirstName());
    }

    @Test
    void getEmployeeByIdWhenNotFoundThrows() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeById(99L));
    }

    // --- createEmployee ---

    @Test
    void createEmployeeWhenEmailFreeSavesAndReturns() {
        Employee newEmp = new Employee("Jane", "Doe", "jane@example.com", position());
        when(employeeRepository.existsByEmail("jane@example.com")).thenReturn(false);
        when(employeeRepository.save(newEmp)).thenReturn(new Employee(2L, "Jane", "Doe", "jane@example.com", position()));

        Employee result = employeeService.createEmployee(newEmp);

        assertEquals(2L, result.getId());
        verify(employeeRepository).save(newEmp);
    }

    @Test
    void createEmployeeWhenEmailExistsThrows() {
        Employee newEmp = new Employee("Jane", "Doe", "taken@example.com", position());
        when(employeeRepository.existsByEmail("taken@example.com")).thenReturn(true);

        assertThrows(EmployeeEmailAlreadyExistsException.class, () -> employeeService.createEmployee(newEmp));

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void createEmployeeWhenEmailIsNullSaves() {
        Employee newEmp = new Employee("Jane", "Doe", null, position());
        when(employeeRepository.save(newEmp)).thenReturn(newEmp);

        Employee result = employeeService.createEmployee(newEmp);

        assertNotNull(result);
        verify(employeeRepository).save(newEmp);
    }

    // --- updateEmployee ---

    @Test
    void updateEmployeeWhenEmployeeNotFoundThrows() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.updateEmployee(99L, dto("X", "x@x.com"), position()));
    }

    @Test
    void updateEmployeeWhenEmailBelongsToAnotherThrows() {
        Employee existing = new Employee(1L, "John", "Doe", "old@example.com", position());
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.existsByEmail("taken@example.com")).thenReturn(true);

        assertThrows(EmployeeEmailAlreadyExistsException.class,
                () -> employeeService.updateEmployee(1L, dto("John", "taken@example.com"), position()));

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void updateEmployeeWhenEmailChangedToFreeSaves() {
        Employee existing = new Employee(1L, "John", "Doe", "old@example.com", position());
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(employeeRepository.save(existing)).thenReturn(existing);

        Employee result = employeeService.updateEmployee(1L, dto("Johnny", "new@example.com"), position());

        assertEquals("Johnny", result.getFirstName());
        assertEquals("new@example.com", result.getEmail());
        verify(employeeRepository).save(existing);
    }

    @Test
    void updateEmployeeWhenEmailUnchangedSavesWithoutDuplicateCheck() {
        Employee existing = new Employee(1L, "John", "Doe", "same@example.com", position());
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.save(existing)).thenReturn(existing);

        Employee result = employeeService.updateEmployee(1L, dto("John", "same@example.com"), position());

        assertEquals("same@example.com", result.getEmail());
        verify(employeeRepository, never()).existsByEmail(any());
        verify(employeeRepository).save(existing);
    }

    // --- deleteEmployee ---

    @Test
    void deleteEmployeeWhenCalledDeletesById() {
        employeeService.deleteEmployee(1L);

        verify(employeeRepository).deleteById(1L);
    }

    // --- getEmployeesByPosition ---

    @Test
    void getEmployeesByPositionWhenCalledReturnsList() {
        List<Employee> list = List.of(employee());
        when(employeeRepository.findAllByPositionId(1L)).thenReturn(list);

        List<Employee> result = employeeService.getEmployeesByPosition(1L);

        assertEquals(1, result.size());
        verify(employeeRepository).findAllByPositionId(1L);
    }

    // --- searchEmployees ---

    @Test
    void searchEmployeesWhenCalledDelegatesToRepository() {
        List<Employee> content = List.of(employee());
        Page<Employee> page = new PageImpl<>(content);
        Pageable pageable = PageRequest.of(0, 10, Sort.by("id"));
        when(employeeRepository.findByFiltersAndSort("John", null, null, null, pageable)).thenReturn(page);

        Page<Employee> result = employeeService.searchEmployees("John", null, null, null, pageable);

        assertEquals(1, result.getTotalElements());
        verify(employeeRepository).findByFiltersAndSort("John", null, null, null, pageable);
    }

    // --- findByFirstNameAndLastName ---

    @Test
    void findByFirstNameAndLastNameWhenExistsReturnsPresent() {
        when(employeeRepository.findByFirstNameAndLastName("John", "Doe")).thenReturn(Optional.of(employee()));

        Optional<Employee> result = employeeService.findByFirstNameAndLastName("John", "Doe");

        assertTrue(result.isPresent());
    }

    @Test
    void findByFirstNameAndLastNameWhenNotFoundReturnsEmpty() {
        when(employeeRepository.findByFirstNameAndLastName("X", "Y")).thenReturn(Optional.empty());

        Optional<Employee> result = employeeService.findByFirstNameAndLastName("X", "Y");

        assertTrue(result.isEmpty());
    }

    // --- findByEmail ---

    @Test
    void findByEmailWhenExistsReturnsPresent() {
        when(employeeRepository.findByEmail("john@example.com")).thenReturn(Optional.of(employee()));

        Optional<Employee> result = employeeService.findByEmail("john@example.com");

        assertTrue(result.isPresent());
    }

    @Test
    void findByEmailWhenNotFoundReturnsEmpty() {
        when(employeeRepository.findByEmail("no@example.com")).thenReturn(Optional.empty());

        Optional<Employee> result = employeeService.findByEmail("no@example.com");

        assertTrue(result.isEmpty());
    }
}
