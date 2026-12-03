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
        Employee employee = employee();
        when(positionService.getAllPositions(Sort.unsorted())).thenReturn(List.of(position()));
        when(employeeService.createEmployee(employee)).thenReturn(employee);

        String view = controller.createEmployee(employee, model);

        assertEquals("redirect:/", view);
        verify(employeeService, times(1)).createEmployee(employee);
    }

    // Note: Validation tests use MockMvc (EmployeeControllerTest) because @Valid + BindingResult
    // only works through Spring MVC, not direct method calls

    @Test
    void showCreateForm_addsAttributesAndReturnsView() {
        when(positionService.getAllPositions(Sort.unsorted())).thenReturn(List.of(position()));

        String view = controller.showCreateForm(model);

        assertEquals(NamesView.CREATE_EMPLOYEE, view);
        verify(model).addAttribute(eq("employee"), any(Employee.class));
        verify(model).addAttribute(eq("positions"), any());
    }

    @Test
    void showEditForm_existingEmployee_returnsEditView() {
        Employee employee = employee();
        employee.setId(1L);
        when(employeeService.getEmployeeById(1L)).thenReturn(employee);
        when(positionService.getAllPositions(Sort.unsorted())).thenReturn(List.of(position()));

        String view = controller.showEditForm(1L, model);

        assertEquals(NamesView.EDIT_EMPLOYEE, view);
        verify(model).addAttribute("employee", employee);
        verify(model).addAttribute("positions", List.of(position()));
    }

    @Test
    void showEditForm_missingEmployee_throws() {
        when(employeeService.getEmployeeById(999L)).thenThrow(new IllegalArgumentException("Employee not exist with id=999"));

        assertThrows(IllegalArgumentException.class,
                () -> controller.showEditForm(999L, model));
    }

    @Test
    void updateEmployee_setsIdAndSavesAndRedirects() {
        Employee employee = employee();
        employee.setId(1L);

        String view = controller.updateEmployee(1L, employee, model);

        assertEquals(1L, employee.getId());
        assertEquals("redirect:/employees/", view);
        verify(employeeService, times(1)).updateEmployee(eq(1L), eq(employee));
    }

    @Test
    void deleteEmployee_existingEmployee_deletesAndRedirects() {
        doNothing().when(employeeService).deleteEmployee(1L);

        String view = controller.deleteEmployee(1L);

        assertEquals("redirect:/employees/", view);
        verify(employeeService, times(1)).deleteEmployee(1L);
    }

    @Test
    void deleteEmployee_missingEmployee_throws() {
        doThrow(new IllegalArgumentException("Employee not exist with id=999")).when(employeeService).deleteEmployee(999L);

        assertThrows(IllegalArgumentException.class,
                () -> controller.deleteEmployee(999L));
    }

    @Test
    void refreshEmployees_setsModelAttributes() {
        Page<Employee> page = new PageImpl<>(List.of(employee()), PageRequest.of(0, 10), 1);
        when(employeeService.getAllEmployees(any(Pageable.class))).thenReturn(page);

        controller.refreshEmployees(model, 0, 10, "firstName", "asc");

        verify(model).addAttribute("employees", page.getContent());
        verify(model).addAttribute("sortField", "firstName");
        verify(model).addAttribute("direction", Sort.Direction.ASC);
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

        verify(model).addAttribute("direction", Sort.Direction.ASC);
    }

    @Test
    void showFilterPage_addsPositionsAndReturnsView() {
        when(positionService.getAllPositions(Sort.unsorted())).thenReturn(List.of(position()));

        String view = controller.showFilterPage(model);

        assertEquals(NamesView.FILTER_EMPLOYEES, view);
        verify(model).addAttribute("positions", List.of(position()));
    }

    @Test
    void showAllEmployees_withoutPositionId_searchesAllPositions() {
        when(positionService.getAllPositions(Sort.unsorted())).thenReturn(List.of(position()));
        when(employeeService.searchEmployees(anyString(), anyString(), anyList(), anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(employee())));

        String view = controller.showAllEmployees(model, 0, 10, "", "", "", -1L, "lastName", "asc");

        assertEquals(NamesView.SHOW_EMPLOYEES, view);
        verify(model).addAttribute("firstName", "");
        verify(model).addAttribute("sortField", "lastName");
        verify(employeeService, times(1))
                .searchEmployees(eq(""), eq(""), eq(List.of(1L)), eq(""), any(Pageable.class));
    }

    @Test
    void showAllEmployees_withPositionId_searchesOnlyThatPosition() {
        Position other = new Position(2L, "Manager");
        when(positionService.getAllPositions(Sort.unsorted())).thenReturn(List.of(position(), other));
        when(employeeService.searchEmployees(anyString(), anyString(), anyList(), anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(employee())));

        String view = controller.showAllEmployees(model, 0, 10, "", "", "", 2L, "lastName", "asc");
        assertEquals(NamesView.SHOW_EMPLOYEES, view);

        verify(employeeService, times(1))
                .searchEmployees(eq(""), eq(""), eq(List.of(2L)), eq(""), any(Pageable.class));
    }

    @Test
    void showAllEmployees_sortByPosition_usesPositionName() {
        when(positionService.getAllPositions(Sort.unsorted())).thenReturn(List.of(position()));
        when(employeeService.searchEmployees(anyString(), anyString(), anyList(), anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(employee())));

        String view = controller.showAllEmployees(model, 0, 10, "", "", "", -1L, "position", "asc");

        assertEquals(NamesView.SHOW_EMPLOYEES, view);
        verify(model).addAttribute("sortField", "position.name");
    }
}
