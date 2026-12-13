package ru.perm.v.hradmin.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;
import ru.perm.v.hradmin.service.EmployeeService;
import ru.perm.v.hradmin.service.PositionService;

import java.util.List;

import static java.util.Arrays.asList;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for EmployeeController validation behavior.
 * Uses real validator to verify constraint violations.
 */
@WebMvcTest(EmployeeController.class)
public class EmployeeControllerValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private PositionService positionService;

    @Test
    public void createEmployeeWhenFirstNameTooLong_DoRedirected() throws Exception {
        mockMvc.perform(post("/employees/")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "0123456789_0123456789_0123456789_0123456789")
                        .param("lastName", "LastName")
                        .param("email", "user@example.com")
                        .param("position.id", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.CREATE_EMPLOYEE))
                .andExpect(model().attributeExists("error_for_firstName"));
    }

    @Test
    public void shouldReturnCreateFormWithErrorWhenFirstNameTooShort() throws Exception {
        Position position1 = new Position(1L, "Position1");
        Employee emp1 = new Employee("John", "Doe", "john.doe@example.com", position1);
        emp1.setId(1L);

        List<Employee> employees = asList(emp1);
        Page<Employee> employeePage = new PageImpl<>(employees, PageRequest.of(0, 10), 1);

        given(this.employeeService.getAllEmployees(any(Pageable.class))).willReturn(employeePage);
        given(this.positionService.getAllPositions(any())).willReturn(List.of(position1));

        mockMvc.perform(post("/employees/")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "Jo")
                        .param("lastName", "Doe")
                        .param("email", "jo@example.com")
                        .param("position.id", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.CREATE_EMPLOYEE))
                .andExpect(model().attributeExists("error_for_firstName"));

        verify(employeeService, never()).createEmployee(any(Employee.class));
    }

    @Test
    public void shouldNotUpdateEmployeeWithShortFirstName() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        given(this.positionService.getAllPositions(any())).willReturn(List.of(position));
        given(this.positionService.getPositionById(1L)).willReturn(position);
        given(this.employeeService.getEmployeeById(1L)).willReturn(new Employee("John", "Doe", "john@example.com", position));

        // When & Then — validation fails, returns edit form with error
        mockMvc.perform(post("/employees/update/1")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "Jo")
                        .param("lastName", "Doe")
                        .param("email", "john@example.com")
                        .param("positionId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.EDIT_EMPLOYEE))
                .andExpect(model().attributeExists("error_for_firstName"));

        verify(employeeService, never()).updateEmployee(any(Long.class), any(Employee.class));
    }
}
