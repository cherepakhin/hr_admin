package ru.perm.v.hradmin.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.perm.v.hradmin.dto.EmployeeUpdateDTO;
import ru.perm.v.hradmin.exception.EmployeeEmailAlreadyExistsException;
import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;
import ru.perm.v.hradmin.repository.EmployeeRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Position position() {
        return new Position(1L, "Developer");
    }

    private EmployeeUpdateDTO dto(String firstName, String email) {
        EmployeeUpdateDTO dto = new EmployeeUpdateDTO();
        dto.setFirstName(firstName);
        dto.setLastName("Doe");
        dto.setEmail(email);
        dto.setPositionId(1L);
        return dto;
    }

    @Test
    void updateEmployeeWhenEmailBelongsToAnotherEmployeeThrows() {
        Employee existing = new Employee(1L, "John", "Doe", "old@example.com", position());
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.existsByEmail("taken@example.com")).thenReturn(true);

        assertThrows(EmployeeEmailAlreadyExistsException.class,
                () -> employeeService.updateEmployee(1L, dto("John", "taken@example.com"), position()));

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void updateEmployeeWhenEmailChangedToFreeEmailSaves() {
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
}
