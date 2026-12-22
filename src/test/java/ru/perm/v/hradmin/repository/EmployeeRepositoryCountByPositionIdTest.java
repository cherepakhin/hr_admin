package ru.perm.v.hradmin.repository;

import ru.perm.v.hradmin.model.Employee;
import ru.perm.v.hradmin.model.Position;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.annotation.DirtiesContext;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class EmployeeRepositoryCountByPositionIdTest {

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
    void countByPositionIdWhenNoEmployeesReturnsZero() {
        Position dev = savePosition("Developer");

        long count = employeeRepository.countByPositionId(dev.getId());

        assertThat(count).isZero();
    }

    @Test
    void countByPositionIdWhenOneEmployeeReturnsOne() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "john@example.com", dev);

        long count = employeeRepository.countByPositionId(dev.getId());

        assertThat(count).isEqualTo(1);
    }

    @Test
    void countByPositionIdWhenMultipleEmployeesReturnsCorrectCount() {
        Position dev = savePosition("Developer");
        saveEmployee("John", "Doe", "john@example.com", dev);
        saveEmployee("Jane", "Smith", "jane@example.com", dev);
        saveEmployee("Bob", "Jones", "bob@example.com", dev);

        long count = employeeRepository.countByPositionId(dev.getId());

        assertThat(count).isEqualTo(3);
    }

    @Test
    void countByPositionIdForDifferentPositionReturnsZero() {
        Position dev = savePosition("Developer");
        Position mgr = savePosition("Manager");
        saveEmployee("John", "Doe", "john@example.com", dev);

        long count = employeeRepository.countByPositionId(mgr.getId());

        assertThat(count).isZero();
    }

    @Test
    void countByPositionIdAfterDeleteEmployeeDecrements() {
        Position dev = savePosition("Developer");
        Employee emp1 = saveEmployee("John", "Doe", "john@example.com", dev);
        Employee emp2 = saveEmployee("Jane", "Smith", "jane@example.com", dev);

        assertThat(employeeRepository.countByPositionId(dev.getId())).isEqualTo(2);

        employeeRepository.delete(emp1);

        assertThat(employeeRepository.countByPositionId(dev.getId())).isEqualTo(1);
    }
}
