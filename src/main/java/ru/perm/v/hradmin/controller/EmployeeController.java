package ru.perm.v.hradmin.controller;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;
import ru.perm.v.hradmin.service.EmployeeService;
import ru.perm.v.hradmin.service.PositionService;
import ru.perm.v.hradmin.exception.EmployeeNotFoundException;
import ru.perm.v.hradmin.exception.EmployeeEmailAlreadyExistsException;

import java.util.Collections;
import java.util.List;
import java.util.Map;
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
                                @RequestParam(required = false, defaultValue = "0") int page,
                                @RequestParam(required = false, defaultValue = "10") int size,
                                @RequestParam(required = false, defaultValue = "id") String sortField,
                                @RequestParam(required = false, defaultValue = "asc") String direction
    ) {
        log.info("listEmployees. page: {}, sortField: {}, direction: {}", page, sortField, direction);
        this.refreshEmployees(model, page, size, sortField, direction);
        log.info("/employees");
        log.info("/ -> /");
        return "index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        log.info("showCreateForm");
        model.addAttribute("employee", new Employee());
        model.addAttribute("positions", positionService.getAllPositions(Sort.by("id")));
        return NamesView.CREATE_EMPLOYEE;
    }

    @PostMapping("/")
    public String createEmployee(@ModelAttribute Employee employee, Model model) {
        log.info("createEmployee {}:", employee);
        Map<String, String> errors = validateEmployee(employee);
        if (!errors.isEmpty()) {
            model.addAttribute("employee", employee);
            model.addAttribute("positions", positionService.getAllPositions(Sort.by("id")));
            errors.forEach((field, msg) -> model.addAttribute("error_for_" + field, msg));
            return NamesView.CREATE_EMPLOYEE;
        }
        try {
            employeeService.createEmployee(employee);
        } catch (EmployeeEmailAlreadyExistsException e) {
            model.addAttribute("employee", employee);
            model.addAttribute("positions", positionService.getAllPositions(Sort.by("id")));
            model.addAttribute("error_for_email", e.getMessage());
            return NamesView.CREATE_EMPLOYEE;
        }
        return "redirect:/";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@org.springframework.web.bind.annotation.PathVariable("id") Long id, Model model,
                               @org.springframework.web.bind.annotation.RequestHeader(value = "Referer", required = false) String referer) {
        log.info("showEditForm");
        try {
            Employee employee = employeeService.getEmployeeById(id);
            log.info("/employees/edit/{id}");
            log.info("Edit employee = {}", employee);
            model.addAttribute("employee", employee);
            model.addAttribute("positions", positionService.getAllPositions(Sort.by("id")));
            model.addAttribute("prevPage", getRefererPath(referer));
            return NamesView.EDIT_EMPLOYEE;
        } catch (EmployeeNotFoundException e) {
            return "redirect:/employees/";
        }
    }

    @PostMapping("/update/{id}")
    public String updateEmployee(@org.springframework.web.bind.annotation.PathVariable("id") Long id,
                                 @ModelAttribute Employee employee,
                                 Model model,
                                 @org.springframework.web.bind.annotation.RequestHeader(value = "Referer", required = false) String referer) {
        log.info("updateEmployee");
        log.info("Update employee = {}", employee);
        Map<String, String> errors = validateEmployee(employee);
        if (!errors.isEmpty()) {
            model.addAttribute("employee", employee);
            model.addAttribute("positions", positionService.getAllPositions(Sort.by("id")));
            model.addAttribute("prevPage", getRefererPath(referer));
            errors.forEach((field, msg) -> model.addAttribute("error_for_" + field, msg));
            return NamesView.EDIT_EMPLOYEE;
        }
        try {
            employeeService.updateEmployee(id, employee);
        } catch (EmployeeNotFoundException e) {
            return "redirect:" + getRefererPath(referer);
        }
        log.info("/employees/update/");
        return "redirect:" + getRefererPath(referer);
    }

    @GetMapping("/delete/{id}")
    public String deleteEmployee(@org.springframework.web.bind.annotation.PathVariable Long id,
                                 @org.springframework.web.bind.annotation.RequestHeader(value = "Referer", required = false) String referer) {
        log.info("deleteEmployee");
        try {
            employeeService.deleteEmployee(id);
        } catch (EmployeeNotFoundException e) {
            return "redirect:" + getRefererPath(referer);
        }
        log.info("/employees/delete/{}", id);
        return "redirect:" + getRefererPath(referer);
    }

    protected void refreshEmployees(Model model, int page, int size, String sortField, String direction) {
        if (sortField.isEmpty()) {
            sortField = defaultSortField;
        }

        Sort sort = SortUtils.by(direction, sortField);
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Employee> employeePage = employeeService.getAllEmployees(pageable);
        model.addAttribute("employees", employeePage.getContent());
        model.addAttribute("sortField", sortField);
        model.addAttribute("direction", "desc".equals(direction) ? "desc" : "asc");
        model.addAttribute("currentPage", employeePage.getNumber());
        model.addAttribute("totalPages", employeePage.getTotalPages());
        model.addAttribute("totalElements", employeePage.getTotalElements());
    }

    @GetMapping("/filter_employees")
    public String showFilterPage(Model model) {
        log.info("showFilterPage");
        model.addAttribute("positions", positionService.getAllPositions(Sort.by("id")));
        return NamesView.FILTER_EMPLOYEES;
    }

    @GetMapping("/show_employees")
    public String showAllEmployees(
            Model model,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String email,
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

        List<Long> positions = positionService.getAllPositions(Sort.by("id")).stream()
                .map(Position::getId)
                .collect(Collectors.toList());
        log.debug("positions: {}", positions);
        if (!positionId.equals(-1L)) {
            positions = Collections.singletonList(positionId);
        }
        if (sortField.equals("position")) {
            sortField = "position.name";
        }
        Sort sort = SortUtils.by(direction, sortField);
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

    private Map<String, String> validateEmployee(Employee employee) {
        Set<ConstraintViolation<Employee>> violations = validator.validate(employee);
        if (violations.isEmpty()) {
            return Map.of();
        }
        return violations.stream().collect(
                Collectors.toMap(
                        v -> v.getPropertyPath().toString(),
                        ConstraintViolation::getMessage,
                        (existing, replacement) -> existing
                )
        );
    }

    private String getRefererPath(String referer) {
        if (referer == null || referer.isBlank()) {
            return "/employees/";
        }
        try {
            return ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path(referer.substring(referer.indexOf('/', 9)))
                    .build().toUriString();
        } catch (Exception e) {
            return "/employees/";
        }
    }
}
