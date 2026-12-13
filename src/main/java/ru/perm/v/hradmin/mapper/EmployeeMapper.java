package ru.perm.v.hradmin.mapper;

import ru.perm.v.hradmin.dto.EmployeeCreateDTO;
import ru.perm.v.hradmin.dto.EmployeeUpdateDTO;
import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;

import java.util.Objects;

public class EmployeeMapper {

    private EmployeeMapper() {
        throw new UnsupportedOperationException("This class should never be instantiated");
    }

    public static Employee toCreateEmployee(EmployeeCreateDTO dto, Position position) {
        Objects.requireNonNull(dto, "dto must not be null");
        Objects.requireNonNull(position, "position must not be null");
        Employee employee = new Employee();
        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setEmail(dto.getEmail());
        employee.setPosition(position);
        return employee;
    }

    public static void updateFromDTO(EmployeeUpdateDTO dto, Employee employee, Position position) {
        Objects.requireNonNull(dto, "dto must not be null");
        Objects.requireNonNull(employee, "employee must not be null");
        Objects.requireNonNull(position, "position must not be null");
        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setEmail(dto.getEmail());
        employee.setPosition(position);
    }
}
