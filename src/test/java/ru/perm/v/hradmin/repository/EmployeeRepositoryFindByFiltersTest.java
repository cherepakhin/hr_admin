package ru.perm.v.hradmin.repository;

import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class EmployeeRepositoryFindByFiltersTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Position savePosition(String name) {
        Position p = new Position();
        p.setName(name);
        return positionRepository.save(p);
    }

    private Employee saveEmployee(String firstName, String lastName, String email, Position position) {
        Employee e = new Employee(firstName, lastName, email, position);
        entityManager.persistAndFlush(e);
        return e;
    }

    @Test
    void findByFiltersAndSortWhenAllFiltersNullReturnsAll() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "john@example.com", dev);
        saveEmployee("Jane", "Smith", "jane@example.com", dev);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort(null, null, null, null, pageable);

        assertThat(result).hasSize(2);
    }

    @Test
    void findByFiltersAndSortWhenFirstNameMatches() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "john@example.com", dev);
        saveEmployee("Jane", "Smith", "jane@example.com", dev);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort("John", null, null, null, pageable);

        assertThat(result).hasSize(1);
        assertThat(result.getContent().get(0).getFirstName()).isEqualTo("John");
    }

    @Test
    void findByFiltersAndSortWhenLastNameMatches() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "john@example.com", dev);
        saveEmployee("Jane", "Smith", "jane@example.com", dev);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort(null, "Doe", null, null, pageable);

        assertThat(result).hasSize(1);
        assertThat(result.getContent().get(0).getLastName()).isEqualTo("Doe");
    }

    @Test
    void findByFiltersAndSortWhenEmailMatches() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "john@example.com", dev);
        saveEmployee("Jane", "Smith", "jane@example.com", dev);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort(null, null, null, "john@example.com", pageable);

        assertThat(result).hasSize(1);
        assertThat(result.getContent().get(0).getEmail()).isEqualTo("john@example.com");
    }

    @Test
    void findByFiltersAndSortWhenPositionIdMatches() {
        Position dev = savePosition("Developer");
        Position mgr = savePosition("Manager");
        saveEmployee("John", "Doe", "john@example.com", dev);
        saveEmployee("Jane", "Smith", "jane@example.com", mgr);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort(null, null, List.of(dev.getId()), null, pageable);

        assertThat(result).hasSize(1);
        assertThat(result.getContent().get(0).getPosition().getId()).isEqualTo(dev.getId());
    }

    @Test
    void findByFiltersAndSortWhenFirstNameAndLastNameMatch() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "john@example.com", dev);
        saveEmployee("John", "Smith", "john2@example.com", dev);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort("John", "Doe", null, null, pageable);

        assertThat(result).hasSize(1);
        assertThat(result.getContent().get(0).getEmail()).isEqualTo("john@example.com");
    }

    @Test
    void findByFiltersAndSortWhenFirstNameAndEmailMatch() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "john@example.com", dev);
        saveEmployee("John", "Smith", "john2@example.com", dev);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort("John", null, null, "john@example.com", pageable);

        assertThat(result).hasSize(1);
        assertThat(result.getContent().get(0).getLastName()).isEqualTo("Doe");
    }

    @Test
    void findByFiltersAndSortWhenNoFiltersMatchReturnsEmpty() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "john@example.com", dev);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort("Unknown", null, null, null, pageable);

        assertThat(result).isEmpty();
    }

    @Test
    void findByFiltersAndSortWhenEmailPartialMatch() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "john@example.com", dev);
        saveEmployee("Jane", "Smith", "jane@example.com", dev);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort(null, null, null, "example", pageable);

        assertThat(result).hasSize(2);
    }

    @Test
    void findByFiltersAndSortWhenFirstNamePartialMatch() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "john@example.com", dev);
        saveEmployee("Johnny", "Smith", "johnny@example.com", dev);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort("John", null, null, null, pageable);

        assertThat(result).hasSize(2);
    }

    @Test
    void findByFiltersAndSortWithPositionIdsFilter() {
        Position dev = savePosition("Developer");
        Position mgr = savePosition("Manager");
        Position acc = savePosition("Accountant");
        saveEmployee("John", "Doe", "john@example.com", dev);
        saveEmployee("Jane", "Smith", "jane@example.com", mgr);
        saveEmployee("Bob", "Jones", "bob@example.com", acc);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort(null, null, List.of(dev.getId(), mgr.getId()), null, pageable);

        assertThat(result).hasSize(2);
    }

    @Test
    void findByFiltersAndSortWithEmptyPositionIdsReturnsEmpty() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "john@example.com", dev);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort(null, null, List.of(), null, pageable);

        assertThat(result).isEmpty();
    }

    @Test
    void findByFiltersAndSortWhenAllFiltersCombined() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "john@example.com", dev);
        saveEmployee("John", "Smith", "john2@example.com", dev);
        saveEmployee("Jane", "Doe", "jane@example.com", dev);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort("John", "Doe", List.of(dev.getId()), null, pageable);

        assertThat(result).hasSize(1);
        assertThat(result.getContent().get(0).getEmail()).isEqualTo("john@example.com");
    }

    @Test
    void findByFiltersAndSortCaseInsensitiveFirstName() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "john@example.com", dev);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort("john", null, null, null, pageable);

        assertThat(result).hasSize(1);
    }

    @Test
    void findByFiltersAndSortCaseInsensitiveEmail() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "John@example.com", dev);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> result = employeeRepository.findByFiltersAndSort(null, null, null, "john@example.com", pageable);

        assertThat(result).hasSize(1);
    }
}
