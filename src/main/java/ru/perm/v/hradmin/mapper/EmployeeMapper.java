package ru.perm.v.hradmin.mapper;

import ru.perm.v.hradmin.dto.EmployeeCreateDTO;
import ru.perm.v.hradmin.dto.EmployeeUpdateDTO;
import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;

public class EmployeeMapper {

    private EmployeeMapper() {
        throw new UnsupportedOperationException("This class should never be instantiated");
    }

    public static Employee toCreateEmployee(EmployeeCreateDTO dto, Position position) {
        if (dto == null || position == null) {
            return null;
        }
        Employee employee = new Employee();
        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setEmail(dto.getEmail());
        employee.setPosition(position);
        return employee;
    }

    public static void updateFromDTO(EmployeeUpdateDTO dto, Employee employee, Position position) {
        if (dto == null || employee == null || position == null) {
            return;
        }
        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setEmail(dto.getEmail());
        employee.setPosition(position);
    }
}
