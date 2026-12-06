package ru.perm.v.hradmin.controller;

import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;
import ru.perm.v.hradmin.service.EmployeeService;
import ru.perm.v.hradmin.service.PositionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(
        classes = EmployeeController.class
)
@AutoConfigureMockMvc
public class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private PositionService positionService;

    @Test
    public void createEmployeeWhenFirstNameTooLong_DoRedirected() throws Exception {
        Position position1 = new Position(1L, "Position1");
        mockMvc.perform(post("/employees/")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "0123456789_0123456789_0123456789_0123456789")  // > 15 символов
                        .param("lastName", "LastName")
                        .param("email", "user@example.com")
                        .param("position.id", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.CREATE_EMPLOYEE))
                .andExpect(model().attributeExists("error_for_firstName"));
    }

    @Test
    public void shouldListEmployeesWithPagination() {
        // Given
        Position position = new Position(1L, "Developer");
        Employee emp1 = new Employee("Firstname1", "Lastname1", "empl1@example.com", position);
        emp1.setId(1L);
        Employee emp2 = new Employee("Firstname2", "Lastname2", "empl2@example.com", position);
        emp2.setId(2L);
        Page<Employee> employeePage = new PageImpl<>(asList(emp1, emp2), PageRequest.of(0, 10), 2);
        given(this.employeeService.getAllEmployees(any(Pageable.class))).willReturn(employeePage);

        try {
            // When & Then
            ResultActions resultActions = mockMvc.perform(get("/employees/"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("index"))
                    .andExpect(model().attributeExists("employees"))
                    .andExpect(model().attribute("currentPage", 0))
                    .andExpect(model().attribute("totalPages", 1))
                    .andExpect(model().attribute("totalElements", 2L))
                    .andExpect(model().attribute("employees", asList(emp1, emp2)))
                    .andDo(print());
        } catch (Exception e) {
            fail(e.getMessage());
        }
        verify(this.employeeService, times(1)).getAllEmployees(any(Pageable.class));
    }

    @Test
    public void shouldShowCreateForm() {
        // Given
        given(this.positionService.getAllPositions(Sort.unsorted())).willReturn(Collections.singletonList(new Position(1L, "Developer")));

        // When & Then
        try {
            mockMvc.perform(get("/employees/new"))
                    .andExpect(status().isOk())
                    .andExpect(view().name(NamesView.CREATE_EMPLOYEE))
                    .andExpect(model().attributeExists("employee", "positions"));
        } catch (Exception e) {
            fail(e.getMessage());
        }

        verify(this.positionService, times(1)).getAll();
    }

    @Test
    public void createEmployeeAndRedirectForEmptyPreviousURL() {
        Employee employee = new Employee("John", "Doe", "john.doe@example.com", new Position(1L, "Manager"));

        try {
            mockMvc.perform(post("/employees")
                            .flashAttr("employee", employee))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/employees/"));
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    @Test
    public void showEditFormForEmployee() {
        // Given
        Position position = new Position(1L, "Developer");
        Employee employee = new Employee("John", "Doe", "john.doe@example.com", position);
        employee.setId(1L);

        given(this.positionService.getAll()).willReturn(List.of(position));
        given(this.employeeService.getEmployeeById(1L)).willReturn(employee);

        // When & Then
        try {
            mockMvc.perform(get("/employees/edit/1"))
                    .andExpect(status().isOk())
                    .andExpect(view().name(NamesView.EDIT_EMPLOYEE))
                    .andExpect(model().attributeExists("employee", "positions"))
                    .andExpect(model().attribute("employee", employee));
        } catch (Exception e) {
            fail(e.getMessage());
        }

        verify(this.positionService, times(1)).getAll();
        verify(this.employeeService, times(1)).getEmployeeById(1L);
    }

    @Test
    public void shouldReturn404WhenEditEmployeeNotFound() {
        // Given
        given(this.employeeService.getEmployeeById(999L)).willThrow(new IllegalArgumentException("Employee not exist with id=999"));

        // When & Then
        Exception excp = null;
        try {
            mockMvc.perform(get("/employees/edit/999"));
        } catch (Exception e) {
            excp = e;
        }

        assertNotNull(excp);
        assertEquals("Request processing failed: java.lang.IllegalArgumentException: Employee not exist with id=999", excp.getMessage());
    }

    @Test
    public void shouldDeleteEmployeeAndRedirect() {
        Position position = new Position(1L, "Developer");
        Employee employee = new Employee("John", "Doe", "john.doe@example.com", position);
        Long EMPLOYEE_ID = 1L;
        employee.setId(EMPLOYEE_ID);

        doNothing().when(this.employeeService).deleteEmployee(EMPLOYEE_ID);
        given(this.employeeService.getAllEmployees(any(Pageable.class)))
                .willReturn(new PageImpl<>(List.of(employee)));

        try {
            mockMvc.perform(get("/employees/")); // set current page for return
            mockMvc.perform(get("/employees/delete/1"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/employees/"));
        } catch (Exception e) {
            fail(e.getMessage());
        }

        verify(this.employeeService, times(1)).deleteEmployee(EMPLOYEE_ID);
    }

    @Test
    public void showFilterPage() {
        // Given
        Position position = new Position(1L, "Developer");
        given(this.positionService.getAll()).willReturn(List.of(position));

        // When & Then
        try {
            mockMvc.perform(get("/employees/filter_employees"))
                    .andExpect(status().isOk())
                    .andExpect(view().name(NamesView.FILTER_EMPLOYEES))
                    .andExpect(model().attributeExists("positions"))
                    .andExpect(model().attribute("positions", List.of(position)));
        } catch (Exception e) {
            fail(e.getMessage());
        }
        verify(this.positionService, times(1)).getAll();
    }

    @Test
    public void shouldThrowExceptionWhenDeleteNonExistentEmployee() {
        // Given
        Long id = 999L;
        doThrow(new IllegalArgumentException("Employee not exist with id=" + id)).when(this.employeeService).deleteEmployee(id);

        // When & Then
        Exception exception = null;
        try {
            mockMvc.perform(get("/employees/delete/" + id));
        } catch (Exception e) {
            exception = e;
        }

        assertNotNull(exception);
        assertTrue(exception.getMessage().contains("Employee not exist with id=" + id));
    }

    @Test
    public void refreshEmployeesWithSortingAndPagination() {
        // Given
        Position position = new Position(1L, "Developer");
        Employee emp1 = new Employee("Firstname1", "Lastname1", "empl1@example.com", position);
        emp1.setId(1L);
        Employee emp2 = new Employee("Firstname2", "Lastname2", "empl2@example.com", position);
        emp2.setId(2L);
        Page<Employee> employeePage = new PageImpl<>(asList(emp1, emp2), PageRequest.of(0, 10), 2);
        given(this.employeeService.getAllEmployees(any(Pageable.class))).willReturn(employeePage);

        try {
            // When & Then
            ResultActions resultActions = mockMvc.perform(get("/employees/"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("index"))
                    .andExpect(model().attributeExists("employees"))
                    .andExpect(model().attribute("currentPage", 0))
                    .andExpect(model().attribute("totalPages", 1))
                    .andExpect(model().attribute("totalElements", 2L))
                    .andExpect(model().attribute("employees", asList(emp1, emp2)))
                    .andDo(print());
        } catch (Exception e) {
            fail(e.getMessage());
        }
        verify(this.employeeService, times(1)).getAllEmployees(any(Pageable.class));
    }

    @Test
    public void shouldReturnCreateFormWithErrorWhenFirstNameTooShort() throws Exception {
        Position position1 = new Position(1L, "Position1");
        Employee emp1 = new Employee("John", "Doe", "john.doe@example.com", position1);
        emp1.setId(1L);

        List<Employee> employees = asList(emp1);
        Page<Employee> employeePage = new PageImpl<>(employees, PageRequest.of(0, 10), 1);

        given(this.employeeService.getAllEmployees(any(Pageable.class))).willReturn(employeePage);
        given(this.positionService.getAll()).willReturn(List.of(position1));

        mockMvc.perform(post("/employees/")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "Jo")  // слишком короткое (менее 3 символов)
                        .param("lastName", "Doe")
                        .param("email", "jo@example.com")
                        .param("position.id", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.CREATE_EMPLOYEE))
                .andExpect(model().attributeExists("error_for_firstName"));

        verify(employeeService, never()).createEmployee(any(Employee.class));
    }

    @Test
    public void shouldSaveEmployeeWhenValidData() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        given(this.positionService.getAllPositions(Sort.unsorted())).willReturn(List.of(position));
        given(this.employeeService.createEmployee(any(Employee.class))).willReturn(new Employee("John", "Doe", "john@example.com", position));

        // When & Then
        mockMvc.perform(post("/employees/")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "John")
                        .param("lastName", "Doe")
                        .param("email", "john@example.com")
                        .param("position.id", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(employeeService, times(1)).createEmployee(any(Employee.class));
    }

    @Test
    public void shouldNotUpdateEmployeeWithShortFirstName() throws Exception {
        // Given
        Position position = new Position(1L, "Developer");
        given(this.positionService.getAll()).willReturn(List.of(position));

        // When & Then — validation fails, returns edit form with error
        mockMvc.perform(post("/employees/update/1")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("firstName", "Jo")  // < 3 символов
                        .param("lastName", "Doe")
                        .param("email", "john@example.com")
                        .param("position.id", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name(NamesView.EDIT_EMPLOYEE))
                .andExpect(model().attributeExists("error_for_firstName"));

        verify(employeeService, never()).updateEmployee(any(Long.class), any(Employee.class));
    }
}
