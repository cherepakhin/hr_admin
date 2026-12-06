package ru.perm.v.hradmin.controller;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;
import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;
import ru.perm.v.hradmin.service.EmployeeService;
import ru.perm.v.hradmin.service.PositionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/employees")
public class EmployeeController {
    private static final Logger log = LoggerFactory.getLogger(EmployeeController.class);

    private static final String defaultSortField = Fields.ID;

    private final EmployeeService employeeService;
    private final PositionService positionService;
    private final Validator validator;

    public EmployeeController(EmployeeService employeeService, PositionService positionService) {
        this.employeeService = employeeService;
        this.positionService = positionService;
        this.validator = buildDefaultValidatorFactory().getValidator();
    }

    private static ValidatorFactory buildDefaultValidatorFactory() {
        return jakarta.validation.Validation.buildDefaultValidatorFactory();
    }

    @org.springframework.web.bind.annotation.GetMapping("/")
    public String listEmployees(Model model,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size,
                                @RequestParam(defaultValue = "id") String sortField,
                                @RequestParam(defaultValue = "asc") String direction

    ) {
        log.info("listEmployees. page: {}, sortField: {}, direction: {}", page, sortField, direction);
        this.refreshEmployees(model, page, size, sortField, direction);
        log.info("/employees");
        log.info("/ -> /");
        return "index";
    }

    @GetMapping("/new")
    public String showCreateForm(@NotNull Model model) {
        log.info("showCreateForm");
        model.addAttribute("employee", new Employee());
        model.addAttribute("positions", positionService.getAll());
        return NamesView.CREATE_EMPLOYEE;
    }

    @PostMapping("/")
    public String createEmployee(@ModelAttribute Employee employee, Model model) {
        log.info("createEmployee {}:", employee);
        // Validate @Size and @Email annotations
        Set<ConstraintViolation<Employee>> violations = validator.validate(employee);
        if (!violations.isEmpty()) {
            model.addAttribute("employee", employee);
            model.addAttribute("positions", positionService.getAll());
            for (ConstraintViolation<Employee> v : violations) {
                String field = v.getPropertyPath().toString();
                model.addAttribute("error_for_" + field, v.getMessage());
            }
            return NamesView.CREATE_EMPLOYEE;
        }
        employeeService.createEmployee(employee);
        return "redirect:/";
    }

    @PostMapping("")
    public String createEmployeeForEmptyURL(@ModelAttribute Employee employee) {
        return "redirect:" + "/employees/";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@org.springframework.web.bind.annotation.PathVariable("id") Long id, Model model) {
        log.info("showEditForm");
        Employee employee = employeeService.getEmployeeById(id);
        log.info("/employees/edit/{id}");
        log.info("Edit employee = {}", employee);
        model.addAttribute("employee", employee);
        model.addAttribute("positions", positionService.getAll());
        model.addAttribute("prevPage", "/");
        return NamesView.EDIT_EMPLOYEE;
    }

    @PostMapping("/update/{id}")
    public String updateEmployee(@org.springframework.web.bind.annotation.PathVariable("id") Long id,
                                 @ModelAttribute Employee employee,
                                 Model model) {
        log.info("updateEmployee");
        log.info("Update employee = {}", employee);
        // Validate @Size and @Email annotations
        Set<ConstraintViolation<Employee>> violations = validator.validate(employee);
        log.info("updateEmployee: {} constraint violations found", violations.size());
        if (!violations.isEmpty()) {
            String errors = violations.stream().map(ConstraintViolation::getMessage).collect(Collectors.joining(", "));
            log.info("updateEmployee validation errors: {}", errors);
            model.addAttribute("employee", employee);
            model.addAttribute("positions", positionService.getAll());
            model.addAttribute("error", errors);
            model.addAttribute("prevPage", "/");
            return NamesView.EDIT_EMPLOYEE;
        }
        employeeService.updateEmployee(id, employee);
        log.info("/employees/update/");
        return "redirect:/employees/";
    }

    @GetMapping("/delete/{id}")
    public String deleteEmployee(@org.springframework.web.bind.annotation.PathVariable Long id) {
        log.info("deleteEmployee");
        employeeService.deleteEmployee(id);
        log.info("/employees/delete/{}", id);
        return "redirect:/employees/";
    }

    protected void refreshEmployees(Model model, int page, int size, String sortField, String direction) {
        if (sortField.isEmpty()) {
            sortField = defaultSortField;
        }

        Sort.Direction directionSort;
        if (direction.equals(Direction.DESC)) {
            directionSort = Sort.Direction.DESC;
        } else {
            directionSort = Sort.Direction.ASC;
        }

        log.info("refreshEmployees.sortField: {}", sortField);
        log.info("refreshEmployees.directionSort: {}", directionSort);
        Sort sort = Sort.by(directionSort, sortField);
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Employee> employeePage = employeeService.getAllEmployees(pageable);
        model.addAttribute("employees", employeePage.getContent());
        model.addAttribute("sortField", sortField);
        model.addAttribute("direction", directionSort);
        model.addAttribute("currentPage", employeePage.getNumber());
        model.addAttribute("totalPages", employeePage.getTotalPages());
        model.addAttribute("totalElements", employeePage.getTotalElements());
    }

    @GetMapping("/filter_employees")
    public String showFilterPage(Model model) {
        log.info("showFilterPage");
        model.addAttribute("positions", positionService.getAll());
        return NamesView.FILTER_EMPLOYEES;
    }

    @GetMapping("/show_employees")
    public String showAllEmployees(
            Model model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "") String firstName,
            @RequestParam(required = false, defaultValue = "") String lastName,
            @RequestParam(required = false, defaultValue = "") String email,
            @RequestParam(required = false, defaultValue = "-1") Long positionId,
            @RequestParam(required = false, defaultValue = "table") String displayMode,
            @RequestParam(required = false, defaultValue = "lastName") String sortField,
            @RequestParam(required = false, defaultValue = "asc") String direction
    ) {
        log.info("showAllEmployees");
        log.info("firstName: {}", firstName);
        log.info("lastName: {}", lastName);
        log.info("email: {}", email);
        log.info("positionId: {}", positionId);
        log.info("sortField: {}", sortField);
        log.info("direction: {}", direction);

        List<Long> positions = positionService.getAll().stream()
                .map(Position::getId)
                .collect(Collectors.toList());
        log.debug("positions: {}", positions);
        if (!positionId.equals(-1L)) {
            positions = positions.stream().filter(p -> p.equals(positionId)).toList();
        }
        if (sortField.equals("position")) {
            sortField = "position.name";
        }
        log.info("sortField: {}", sortField);
        log.info("direction: {}", direction);
        Sort sort = Sort.by(direction.equals("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortField);
        Pageable pageable = PageRequest.of(page, size, sort);
        log.info(pageable.toString());
        Page<Employee> employeePage = employeeService.searchEmployees(
                firstName, lastName, positions, email, pageable);

        model.addAttribute("employees", employeePage.getContent());
        model.addAttribute("currentPage", employeePage.getNumber());
        model.addAttribute("totalPages", employeePage.getTotalPages());
        model.addAttribute("totalElements", employeePage.getTotalElements());

        model.addAttribute("firstName", firstName);
        model.addAttribute("lastName", lastName);
        model.addAttribute("email", email);
        model.addAttribute("displayMode", displayMode);

        model.addAttribute("sortField", sortField);
        model.addAttribute("direction", direction);

        return NamesView.SHOW_EMPLOYEES;
    }
}
