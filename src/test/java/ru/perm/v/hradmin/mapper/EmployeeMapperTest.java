package ru.perm.v.hradmin.mapper;

import org.junit.jupiter.api.Test;
import ru.perm.v.hradmin.dto.EmployeeDTO;
import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeMapperTest {

    private Position position() {
        return new Position(1L, "Developer");
    }

    private EmployeeDTO dto() {
        EmployeeDTO d = new EmployeeDTO();
        d.setFirstName("John");
        d.setLastName("Doe");
        d.setEmail("john@example.com");
        d.setPositionId(1L);
        return d;
    }

    // --- toCreateEmployee ---

    @Test
    void toCreateEmployeeWhenValidReturnsEmployee() {
        Employee result = EmployeeMapper.toCreateEmployee(dto(), position());

        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
        assertEquals("john@example.com", result.getEmail());
        assertEquals(position(), result.getPosition());
        assertNull(result.getId());
    }

    @Test
    void toCreateEmployeeWhenDtoIsNullThrows() {

        assertThrows(NullPointerException.class, () -> EmployeeMapper.toCreateEmployee(null, position()));
    }

    @Test
    void toCreateEmployeeWhenPositionIsNullThrows() {

        assertThrows(NullPointerException.class, () -> EmployeeMapper.toCreateEmployee(dto(), null));
    }

    // --- updateFromDTO ---

    @Test
    void updateFromDTOWhenValidUpdatesFields() {
        Employee employee = new Employee("Old", "Name", "old@example.com", position());
        EmployeeDTO d = new EmployeeDTO();
        d.setFirstName("New");
        d.setLastName("LastName");
        d.setEmail("new@example.com");
        d.setPositionId(2L);

        EmployeeMapper.updateFromDTO(d, employee, position());

        assertEquals("New", employee.getFirstName());
        assertEquals("LastName", employee.getLastName());
        assertEquals("new@example.com", employee.getEmail());
        assertEquals(position(), employee.getPosition());
    }

    @Test
    void updateFromDTOWhenDtoIsNullThrows() {
        Employee employee = new Employee("X", "Y", "x@y.com", position());

        assertThrows(NullPointerException.class, () -> EmployeeMapper.updateFromDTO(null, employee, position()));
    }

    @Test
    void updateFromDTOWhenEmployeeIsNullThrows() {

        assertThrows(NullPointerException.class, () -> EmployeeMapper.updateFromDTO(dto(), null, position()));
    }

    @Test
    void updateFromDTOWhenPositionIsNullThrows() {
        Employee employee = new Employee("X", "Y", "x@y.com", position());

        assertThrows(NullPointerException.class, () -> EmployeeMapper.updateFromDTO(dto(), employee, null));
    }

    @Test
    void updateFromDTODoesNotChangeId() {
        Employee employee = new Employee(99L, "Old", "Name", "old@example.com", position());
        Long originalId = employee.getId();

        EmployeeMapper.updateFromDTO(dto(), employee, position());

        assertEquals(originalId, employee.getId());
    }
}
