package ru.perm.v.hradmin.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Validator;
import ru.perm.v.hradmin.dto.EmployeeCreateDTO;
import ru.perm.v.hradmin.dto.EmployeeUpdateDTO;
import ru.perm.v.hradmin.exception.EmployeeNotFoundException;
import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;
import ru.perm.v.hradmin.service.EmployeeService;
import ru.perm.v.hradmin.service.PositionService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for EmployeeController using service layer.
 */
@ExtendWith(MockitoExtension.class)
class EmployeeControllerUnitTest {

    @Mock
    private EmployeeService employeeService;

    @Mock
    private PositionService positionService;

    @Mock
    private Validator validator;

    @Mock
    private HttpServletRequest request;

    @Mock
    private Model model;

    @org.mockito.InjectMocks
    private EmployeeController controller;

    private Position position() {
        return new Position(1L, "Developer");
    }

    private Employee employee() {
        return new Employee("John", "Doe", "john@example.com", position());
    }

    @Test
    void listEmployees_returnsIndexView() {
        when(employeeService.getAllEmployees(any(Pageable.class))).thenReturn(new PageImpl<>(
                List.of(employee()), PageRequest.of(0, 10), 1));

        String view = controller.listEmployees(model, 0, 10, "id", "asc");

        assertEquals("index", view);
        verify(model).addAttribute(eq("employees"), any());
        verify(model).addAttribute("currentPage", 0);
    }

    @Test
    void listEmployees_defaultParams_returnsIndexView() {
        when(employeeService.getAllEmployees(any(Pageable.class))).thenReturn(new PageImpl<>(
                List.of(employee()), PageRequest.of(0, 10), 1));

        String view = controller.listEmployees(model, 0, 10, "id", "desc");

        assertEquals("index", view);
    }

    @Test
    void createEmployee_validEmployee_savesAndRedirects() {
        EmployeeCreateDTO dto = new EmployeeCreateDTO();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setEmail("john@example.com");
        dto.setPositionId(1L);
        when(positionService.getPositionById(1L)).thenReturn(position());
        when(employeeService.createEmployee(any(Employee.class))).thenReturn(employee());

        String view = controller.createEmployee(dto, model);

        assertEquals("redirect:/", view);
        verify(employeeService, times(1)).createEmployee(any(Employee.class));
    }

    // Note: Validation tests use MockMvc (EmployeeControllerTest) because @Valid + BindingResult
    // only works through Spring MVC, not direct method calls

    @Test
    void showCreateForm_addsAttributesAndReturnsView() {
        when(positionService.getAllPositions(Sort.by("id"))).thenReturn(List.of(position()));

        String view = controller.showCreateForm(model);

        assertEquals(NamesView.CREATE_EMPLOYEE, view);
        verify(model).addAttribute(eq("dto"), any(EmployeeCreateDTO.class));
        verify(model).addAttribute(eq("positions"), any());
    }

    @Test
    void showEditForm_existingEmployee_returnsEditView() {
        Employee employee = employee();
        employee.setId(1L);
        when(employeeService.getEmployeeById(1L)).thenReturn(employee);
        when(positionService.getAllPositions(Sort.by("id"))).thenReturn(List.of(position()));
        when(request.getContextPath()).thenReturn("/hradmin");
        when(request.getHeader("Referer")).thenReturn("http://localhost:8080/hradmin/employees/");

        String view = controller.showEditForm(1L, model, request);

        assertEquals(NamesView.EDIT_EMPLOYEE, view);
        verify(model).addAttribute("employee", employee);
        verify(model).addAttribute("positions", List.of(position()));
    }

    @Test
    void showEditForm_missingEmployee_redirects() {
        when(employeeService.getEmployeeById(999L)).thenThrow(new EmployeeNotFoundException("Employee not found with id=999"));

        String view = controller.showEditForm(999L, model, request);

        assertEquals("redirect:/employees/", view);
    }

    @Test
    void updateEmployee_setsIdAndSavesAndRedirects() {
        EmployeeUpdateDTO dto = new EmployeeUpdateDTO();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setEmail("john@example.com");
        dto.setPositionId(1L);

        when(employeeService.getEmployeeById(1L)).thenReturn(employee());
        when(positionService.getPositionById(1L)).thenReturn(position());
        when(request.getContextPath()).thenReturn("/hradmin");
        when(request.getHeader("Referer")).thenReturn("http://localhost:8080/hradmin/employees/");

        String view = controller.updateEmployee(1L, dto, model, request);

        assertEquals("redirect:/employees/", view);
        verify(employeeService, times(1)).updateEmployee(eq(1L), any(Employee.class));
    }

    @Test
    void deleteEmployee_existingEmployee_deletesAndRedirects() {
        doNothing().when(employeeService).deleteEmployee(1L);
        when(request.getContextPath()).thenReturn("/hradmin");
        when(request.getHeader("Referer")).thenReturn("http://localhost:8080/hradmin/employees/");

        String view = controller.deleteEmployee(1L, request);

        assertEquals("redirect:/employees/", view);
        verify(employeeService, times(1)).deleteEmployee(1L);
    }

    @Test
    void deleteEmployee_missingEmployee_redirects() {
        doThrow(new EmployeeNotFoundException("Employee not found with id=999")).when(employeeService).deleteEmployee(999L);

        String view = controller.deleteEmployee(999L, request);

        assertEquals("redirect:/employees/", view);
    }

    @Test
    void refreshEmployees_setsModelAttributes() {
        Page<Employee> page = new PageImpl<>(List.of(employee()), PageRequest.of(0, 10), 1);
        when(employeeService.getAllEmployees(any(Pageable.class))).thenReturn(page);

        controller.refreshEmployees(model, 0, 10, "firstName", "asc");

        verify(model).addAttribute("employees", page.getContent());
        verify(model).addAttribute("sortField", "firstName");
        verify(model).addAttribute("direction", "asc");
        verify(model).addAttribute("currentPage", 0);
        verify(model).addAttribute("totalPages", 1);
        verify(model).addAttribute("totalElements", 1L);
    }

    @Test
    void refreshEmployees_emptySortField_usesId() {
        Page<Employee> page = new PageImpl<>(List.of(employee()), PageRequest.of(0, 10), 1);
        when(employeeService.getAllEmployees(any(Pageable.class))).thenReturn(page);

        controller.refreshEmployees(model, 0, 10, "", "desc");

        verify(model).addAttribute("sortField", "id");
    }

    @Test
    void refreshEmployees_unknownDirection_usesAsc() {
        Page<Employee> page = new PageImpl<>(List.of(employee()), PageRequest.of(0, 10), 1);
        when(employeeService.getAllEmployees(any(Pageable.class))).thenReturn(page);

        controller.refreshEmployees(model, 0, 10, "lastName", "unknown");

        verify(model).addAttribute("direction", "asc");
    }

    @Test
    void showFilterPage_addsPositionsAndReturnsView() {
        when(positionService.getAllPositions(Sort.by("id"))).thenReturn(List.of(position()));

        String view = controller.showFilterPage(model);

        assertEquals(NamesView.FILTER_EMPLOYEES, view);
        verify(model).addAttribute("positions", List.of(position()));
    }

    @Test
    void showAllEmployees_withoutPositionId_searchesAllPositions() {
        when(positionService.getAllPositions(Sort.by("id"))).thenReturn(List.of(position()));
        when(employeeService.searchEmployees(anyString(), anyString(), anyList(), anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(employee())));

        String view = controller.showAllEmployees(model, 0, 10, "", "", "", -1L, "table", "lastName", "asc");

        assertEquals(NamesView.SHOW_EMPLOYEES, view);
        verify(model).addAttribute("firstName", "");
        verify(model).addAttribute("sortField", "lastName");
        verify(employeeService, times(1))
                .searchEmployees(eq(""), eq(""), eq(List.of(1L)), eq(""), any(Pageable.class));
    }

    @Test
    void showAllEmployees_withPositionId_searchesOnlyThatPosition() {
        Position other = new Position(2L, "Manager");
        when(positionService.getAllPositions(Sort.by("id"))).thenReturn(List.of(position(), other));
        when(employeeService.searchEmployees(anyString(), anyString(), anyList(), anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(employee())));

        String view = controller.showAllEmployees(model, 0, 10, "", "", "", 2L, "table", "lastName", "asc");
        assertEquals(NamesView.SHOW_EMPLOYEES, view);

        verify(employeeService, times(1))
                .searchEmployees(eq(""), eq(""), eq(List.of(2L)), eq(""), any(Pageable.class));
    }

    @Test
    void showAllEmployees_sortByPosition_usesPositionName() {
        when(positionService.getAllPositions(Sort.by("id"))).thenReturn(List.of(position()));
        when(employeeService.searchEmployees(anyString(), anyString(), anyList(), anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(employee())));

        String view = controller.showAllEmployees(model, 0, 10, "", "", "", -1L, "table", "position", "asc");

        assertEquals(NamesView.SHOW_EMPLOYEES, view);
        verify(model).addAttribute("sortField", "position.name");
    }
}
