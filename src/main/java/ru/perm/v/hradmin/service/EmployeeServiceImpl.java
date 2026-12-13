package ru.perm.v.hradmin.service;

import ru.perm.v.hradmin.dto.EmployeeUpdateDTO;
import ru.perm.v.hradmin.mapper.EmployeeMapper;
import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;
import ru.perm.v.hradmin.repository.EmployeeRepository;
import ru.perm.v.hradmin.exception.EmployeeNotFoundException;
import ru.perm.v.hradmin.exception.EmployeeEmailAlreadyExistsException;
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
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with id=" + id));
    }

    @Override
    public Employee createEmployee(Employee employee) {
        log.info("createEmployee id={}", employee.getId());
        if (employee.getEmail() != null && employeeRepository.existsByEmail(employee.getEmail())) {
            log.warn("Employee with email '{}' already exists", employee.getEmail());
            throw new EmployeeEmailAlreadyExistsException("Employee with email " + employee.getEmail() + " already exists");
        }
        return employeeRepository.save(employee);
    }

    @Override
    public Employee updateEmployee(Long id, EmployeeUpdateDTO dto, Position position) {
        log.info("updateEmployee id={}", id);
        Employee existing = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with id=" + id));
        if (dto.getEmail() != null
                && !dto.getEmail().equals(existing.getEmail())
                && employeeRepository.existsByEmail(dto.getEmail())) {
            log.warn("Employee with email '{}' already exists", dto.getEmail());
            throw new EmployeeEmailAlreadyExistsException(
                    "Employee with email " + dto.getEmail() + " already exists");
        }
        EmployeeMapper.updateFromDTO(dto, existing, position);
        return employeeRepository.save(existing);
    }

    @Override
    public void deleteEmployee(Long id) {
        log.info("deleteEmployee id={}", id);
        employeeRepository.deleteById(id);
    }

    @Override
    public List<Employee> getEmployeesByPosition(Long positionId) {
        log.info("getEmployeesByPosition positionId={}", positionId);
        return employeeRepository.findAllByPositionId(positionId);
    }

    @Override
    public Page<Employee> searchEmployees(String firstName, String lastName, List<Long> positionIds, String email, Pageable pageable) {
        log.info("searchEmployees firstName={} lastName={} positionIds={} page={}", firstName, lastName, positionIds, pageable);
        return employeeRepository.findByFiltersAndSort(firstName, lastName, positionIds, email, pageable);
    }

    @Override
    public Optional<Employee> findByFirstNameAndLastName(String firstName, String lastName) {
        return employeeRepository.findByFirstNameAndLastName(firstName, lastName);
    }

    @Override
    public Optional<Employee> findByEmail(String email) {
        return employeeRepository.findByEmail(email);
    }
}
