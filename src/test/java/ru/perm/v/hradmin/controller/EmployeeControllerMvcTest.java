package ru.perm.v.hradmin.controller;

import ru.perm.v.hradmin.exception.EmployeeEmailAlreadyExistsException;
import ru.perm.v.hradmin.exception.EmployeeNotFoundException;
import ru.perm.v.hradmin.exception.PositionNotFoundException;
import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;
import ru.perm.v.hradmin.service.EmployeeService;
import ru.perm.v.hradmin.service.PositionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.mockito.ArgumentCaptor;

import java.util.Collections;
import java.util.List;

import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
public class EmployeeControllerMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private PositionService positionService;

    @Test
    public void shouldListEmployeesWithPagination() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        Employee emp1 = new Employee("Firstname1", "Lastname1", "empl1@example.com", position);
        emp1.setId(1L);
        Employee emp2 = new Employee("Firstname2", "Lastname2", "empl2@example.com", position);
        emp2.setId(2L);
        Page<Employee> employeePage = new PageImpl<>(asList(emp1, emp2), PageRequest.of(0, 10), 2);
        given(this.employeeService.getAllEmployees(any(Pageable.class))).willReturn(employeePage);

        // When & Then
        mockMvc.perform(get("/employees/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("employees"))
                .andExpect(model().attribute("currentPage", 0))
                .andExpect(model().attribute("totalPages", 1))
                .andExpect(model().attribute("totalElements", 2L))
                .andExpect(model().attribute("employees", asList(emp1, emp2)))
                .andDo(MockMvcResultHandlers.print());

        verify(this.employeeService, times(1)).getAllEmployees(any(Pageable.class));
    }

    @Test
    public void shouldShowCreateForm() throws Exception {
        // Given
        given(this.positionService.getAllPositions(Sort.by("id"))).willReturn(Collections.singletonList(new Position(1L, "Developer")));

        // When & Then
        mockMvc.perform(get("/employees/new"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.CREATE_EMPLOYEE))
                .andExpect(model().attributeExists("dto", "positions"));

        verify(this.positionService, times(1)).getAllPositions(Sort.by("id"));
    }

    @Test
    public void showEditFormForEmployee() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        Employee employee = new Employee("John", "Doe", "john.doe@example.com", position);
        employee.setId(1L);

        given(this.positionService.getAllPositions(Sort.by("id"))).willReturn(List.of(position));
        given(this.employeeService.getEmployeeById(1L)).willReturn(employee);

        // When & Then
        mockMvc.perform(get("/employees/edit/1"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.EDIT_EMPLOYEE))
                .andExpect(model().attributeExists("employee", "positions"))
                .andExpect(model().attribute("employee", employee));

        verify(this.positionService, times(1)).getAllPositions(Sort.by("id"));
        verify(this.employeeService, times(1)).getEmployeeById(1L);
    }

    @Test
    public void shouldRedirectWhenEditEmployeeNotFound() throws Exception {
        // Given
        given(this.employeeService.getEmployeeById(999L)).willThrow(new EmployeeNotFoundException("Employee not found with id=999"));

        // When & Then
        mockMvc.perform(get("/employees/edit/999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees/"));
    }

    @Test
    public void shouldDeleteEmployeeAndRedirect() throws Exception {
        Position position = new Position(1L, "Developer");
        Employee employee = new Employee("John", "Doe", "john.doe@example.com", position);
        Long EMPLOYEE_ID = 1L;
        employee.setId(EMPLOYEE_ID);

        doNothing().when(this.employeeService).deleteEmployee(EMPLOYEE_ID);

        mockMvc.perform(get("/employees/delete/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees/"));

        verify(this.employeeService, times(1)).deleteEmployee(EMPLOYEE_ID);
    }

    @Test
    public void showFilterPage() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        given(this.positionService.getAllPositions(Sort.by("id"))).willReturn(List.of(position));

        // When & Then
        mockMvc.perform(get("/employees/filter_employees"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.FILTER_EMPLOYEES))
                .andExpect(model().attributeExists("positions"))
                .andExpect(model().attribute("positions", List.of(position)));

        verify(this.positionService, times(1)).getAllPositions(Sort.by("id"));
    }

    @Test
    public void shouldRedirectWhenDeleteNonExistentEmployee() throws Exception {
        // Given
        Long id = 999L;
        doThrow(new EmployeeNotFoundException("Employee not found with id=" + id)).when(this.employeeService).deleteEmployee(id);

        // When & Then
        mockMvc.perform(get("/employees/delete/" + id))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees/"));
    }

    @Test
    public void refreshEmployeesWithSortingAndPagination() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        Employee emp1 = new Employee("Firstname1", "Lastname1", "empl1@example.com", position);
        emp1.setId(1L);
        Employee emp2 = new Employee("Firstname2", "Lastname2", "empl2@example.com", position);
        emp2.setId(2L);
        Page<Employee> employeePage = new PageImpl<>(asList(emp1, emp2), PageRequest.of(0, 10), 2);
        given(this.employeeService.getAllEmployees(any(Pageable.class))).willReturn(employeePage);

        // When & Then
        mockMvc.perform(get("/employees/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("employees"))
                .andExpect(model().attribute("currentPage", 0))
                .andExpect(model().attribute("totalPages", 1))
                .andExpect(model().attribute("totalElements", 2L))
                .andExpect(model().attribute("employees", asList(emp1, emp2)))
                .andDo(MockMvcResultHandlers.print());

        verify(this.employeeService, times(1)).getAllEmployees(any(Pageable.class));
    }

    @Test
    public void shouldSaveEmployeeWhenValidData() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        given(this.positionService.getAllPositions(Sort.by("id"))).willReturn(List.of(position));
        given(this.positionService.getPositionById(1L)).willReturn(position);
        given(this.employeeService.createEmployee(any(Employee.class))).willReturn(new Employee("John", "Doe", "john@example.com", position));

        // When & Then
        mockMvc.perform(post("/employees/")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "John")
                        .param("lastName", "Doe")
                        .param("email", "john@example.com")
                        .param("positionId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(employeeService, times(1)).createEmployee(any(Employee.class));
    }

    @Test
    public void shouldShowPositionErrorWhenPositionNotFoundOnCreate() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        given(this.positionService.getAllPositions(Sort.by("id"))).willReturn(List.of(position));
        given(this.positionService.getPositionById(999L))
                .willThrow(new PositionNotFoundException("Invalid position ID: 999"));

        // When & Then
        mockMvc.perform(post("/employees/")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "John")
                        .param("lastName", "Doe")
                        .param("email", "john@example.com")
                        .param("positionId", "999"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.CREATE_EMPLOYEE))
                .andExpect(model().attributeExists("error_for_positionId"));

        verify(employeeService, never()).createEmployee(any(Employee.class));
    }

    @Test
    public void shouldShowPositionErrorWhenPositionNotFoundOnUpdate() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        Employee employee = new Employee("John", "Doe", "john@example.com", position);
        employee.setId(1L);
        given(this.employeeService.getEmployeeById(1L)).willReturn(employee);
        given(this.positionService.getAllPositions(Sort.by("id"))).willReturn(List.of(position));
        given(this.positionService.getPositionById(999L))
                .willThrow(new PositionNotFoundException("Invalid position ID: 999"));

        // When & Then
        mockMvc.perform(post("/employees/update/1")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "John")
                        .param("lastName", "Doe")
                        .param("email", "john@example.com")
                        .param("positionId", "999"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.EDIT_EMPLOYEE))
                .andExpect(model().attributeExists("employee", "error_for_positionId"));

        verify(employeeService, never()).updateEmployee(anyLong(), any(Employee.class));
    }

    @Test
    public void shouldRejectCreateWithoutFirstName() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        given(this.positionService.getAllPositions(Sort.by("id"))).willReturn(List.of(position));

        // When & Then
        mockMvc.perform(post("/employees/")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("lastName", "Doe")
                        .param("email", "john@example.com")
                        .param("positionId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.CREATE_EMPLOYEE))
                .andExpect(model().attributeExists("error_for_firstName"));

        verify(employeeService, never()).createEmployee(any(Employee.class));
    }

    @Test
    public void shouldRejectCreateWithoutPosition() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        given(this.positionService.getAllPositions(Sort.by("id"))).willReturn(List.of(position));

        // When & Then
        mockMvc.perform(post("/employees/")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "John")
                        .param("lastName", "Doe")
                        .param("email", "john@example.com"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.CREATE_EMPLOYEE))
                .andExpect(model().attributeExists("error_for_positionId"));

        verify(employeeService, never()).createEmployee(any(Employee.class));
    }

    @Test
    public void shouldUpdateEmployeeWithNewPosition() throws Exception {
        // Given
        Position oldPosition = new Position(1L, "Developer");
        Position newPosition = new Position(2L, "Manager");
        Employee employee = new Employee("John", "Doe", "john@example.com", oldPosition);
        employee.setId(1L);
        given(this.employeeService.getEmployeeById(1L)).willReturn(employee);
        given(this.positionService.getPositionById(2L)).willReturn(newPosition);

        // When & Then
        mockMvc.perform(post("/employees/update/1")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "Johnny")
                        .param("lastName", "Doe")
                        .param("email", "john@example.com")
                        .param("positionId", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees/"));

        ArgumentCaptor<Employee> employeeCaptor = ArgumentCaptor.forClass(Employee.class);
        verify(employeeService).updateEmployee(eq(1L), employeeCaptor.capture());
        assertEquals("Johnny", employeeCaptor.getValue().getFirstName());
        assertEquals(newPosition, employeeCaptor.getValue().getPosition());
    }

    @Test
    public void shouldShowEmailErrorWhenUpdatingToExistingEmail() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        Employee employee = new Employee("John", "Doe", "john@example.com", position);
        employee.setId(1L);
        given(this.employeeService.getEmployeeById(1L)).willReturn(employee);
        given(this.positionService.getPositionById(1L)).willReturn(position);
        given(this.positionService.getAllPositions(Sort.by("id"))).willReturn(List.of(position));
        given(this.employeeService.updateEmployee(eq(1L), any(Employee.class)))
                .willThrow(new EmployeeEmailAlreadyExistsException(
                        "Employee with email taken@example.com already exists"));

        // When & Then
        mockMvc.perform(post("/employees/update/1")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "John")
                        .param("lastName", "Doe")
                        .param("email", "taken@example.com")
                        .param("positionId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.EDIT_EMPLOYEE))
                .andExpect(model().attributeExists("employee", "error_for_email"));
    }

    @Test
    public void shouldShowValidationErrorWhenEmailAlreadyExists() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        given(this.positionService.getAllPositions(Sort.by("id"))).willReturn(List.of(position));
        given(this.positionService.getPositionById(1L)).willReturn(position);
        given(this.employeeService.createEmployee(any(Employee.class)))
                .willThrow(new EmployeeEmailAlreadyExistsException("Employee with email john@example.com already exists"));

        // When & Then
        mockMvc.perform(post("/employees/")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "John")
                        .param("lastName", "Doe")
                        .param("email", "john@example.com")
                        .param("positionId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.CREATE_EMPLOYEE))
                .andExpect(model().attributeExists("error_for_email"));
    }
}
