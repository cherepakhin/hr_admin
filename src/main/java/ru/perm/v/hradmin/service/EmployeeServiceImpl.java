package ru.perm.v.hradmin.service;

import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public Page<Employee> getAllEmployees(Pageable pageable) {
        log.info("getAllEmployees pageable={}", pageable);
        return employeeRepository.findAll(pageable);
    }

    @Override
    public Employee getEmployeeById(Long id) {
        log.info("getEmployeeById id={}", id);
        return employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with id=" + id));
    }

    @Override
    public Employee createEmployee(Employee employee) {
        log.info("createEmployee employee={}", employee);
        return employeeRepository.save(employee);
    }

    @Override
    public Employee updateEmployee(Long id, Employee employee) {
        log.info("updateEmployee id={} employee={}", id, employee);
        Employee existing = employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with id=" + id));
        employee.setId(id);
        return employeeRepository.save(employee);
    }

    @Override
    public void deleteEmployee(Long id) {
        log.info("deleteEmployee id={}", id);
        if (!employeeRepository.existsById(id)) {
            log.error("Employee not found with id={}", id);
            throw new IllegalArgumentException("Employee not found with id=" + id);
        }
        employeeRepository.deleteById(id);
    }

    @Override
    public List<Employee> getEmployeesByPosition(Long positionId) {
        log.info("getEmployeesByPosition positionId={}", positionId);
        return employeeRepository.findAllByPosition(positionId);
    }

    @Override
    public List<Employee> searchEmployees(String firstName, String lastName, List<Long> positionIds, String email, Sort sort) {
        log.info("searchEmployees firstName={} lastName={} positionIds={} email={}", firstName, lastName, positionIds, email);
        Pageable pageable = PageRequest.of(0, Integer.MAX_VALUE, sort);
        Page<Employee> page = employeeRepository.findByFiltersAndSort(firstName, lastName, positionIds, email, pageable);
        return page.getContent();
    }

    @Override
    public Optional<Employee> findByFirstNameAndLastName(String firstName, String lastName) {
        return employeeRepository.findByFirstNameAndLastName(firstName, lastName);
    }

    @Override
    public Optional<Employee> findByEmail(String email) {
        return employeeRepository.findByEmail(email);
    }

    @Override
    public Long getNextId() {
        return employeeRepository.getNextId();
    }
}
