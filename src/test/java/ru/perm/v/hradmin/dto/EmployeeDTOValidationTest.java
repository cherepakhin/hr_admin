package ru.perm.v.hradmin.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeDTOValidationTest {

    private static Validator validator;
    private static ValidatorFactory factory;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        if (factory != null) {
            factory.close();
        }
    }

    private EmployeeDTO validDTO() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setEmail("john@example.com");
        dto.setPositionId(1L);
        return dto;
    }

    @Test
    void validDTONoViolations() {
        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(validDTO());
        assertTrue(violations.isEmpty());
    }

    @Test
    void firstNameWhenBlankHasViolation() {
        EmployeeDTO dto = validDTO();
        dto.setFirstName("");

        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(dto);
        assertTrue(violations.stream().anyMatch(v -> "firstName".equals(v.getPropertyPath().toString())));
    }

    @Test
    void firstNameWhenTooShortHasViolation() {
        EmployeeDTO dto = validDTO();
        dto.setFirstName("Jo");

        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(dto);
        assertTrue(violations.stream().anyMatch(v -> "firstName".equals(v.getPropertyPath().toString())));
    }

    @Test
    void firstNameWhenTooLongHasViolation() {
        EmployeeDTO dto = validDTO();
        dto.setFirstName("0123456789_0123456789_0123456789");

        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(dto);
        assertTrue(violations.stream().anyMatch(v -> "firstName".equals(v.getPropertyPath().toString())));
    }

    @Test
    void firstNameWhenValidNoViolation() {
        EmployeeDTO dto = validDTO();
        dto.setFirstName("Alex");

        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(dto);
        assertTrue(violations.stream().noneMatch(v -> "firstName".equals(v.getPropertyPath().toString())));
    }

    @Test
    void lastNameWhenBlankHasViolation() {
        EmployeeDTO dto = validDTO();
        dto.setLastName("");

        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(dto);
        assertTrue(violations.stream().anyMatch(v -> "lastName".equals(v.getPropertyPath().toString())));
    }

    @Test
    void lastNameWhenTooShortHasViolation() {
        EmployeeDTO dto = validDTO();
        dto.setLastName("Jo");

        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(dto);
        assertTrue(violations.stream().anyMatch(v -> "lastName".equals(v.getPropertyPath().toString())));
    }

    @Test
    void lastNameWhenTooLongHasViolation() {
        EmployeeDTO dto = validDTO();
        dto.setLastName("0123456789_0123456789_0123456789_0123456789");

        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(dto);
        assertTrue(violations.stream().anyMatch(v -> "lastName".equals(v.getPropertyPath().toString())));
    }

    @Test
    void emailWhenBlankHasViolation() {
        EmployeeDTO dto = validDTO();
        dto.setEmail("");

        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(dto);
        assertTrue(violations.stream().anyMatch(v -> "email".equals(v.getPropertyPath().toString())));
    }

    @Test
    void emailWhenInvalidFormatHasViolation() {
        EmployeeDTO dto = validDTO();
        dto.setEmail("notanemail");

        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(dto);
        assertTrue(violations.stream().anyMatch(v -> "email".equals(v.getPropertyPath().toString())));
    }

    @Test
    void emailWhenValidNoViolation() {
        EmployeeDTO dto = validDTO();
        dto.setEmail("user@sub.domain.com");

        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(dto);
        assertTrue(violations.stream().noneMatch(v -> "email".equals(v.getPropertyPath().toString())));
    }

    @Test
    void positionIdWhenNullHasViolation() {
        EmployeeDTO dto = validDTO();
        dto.setPositionId(null);

        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(dto);
        assertTrue(violations.stream().anyMatch(v -> "positionId".equals(v.getPropertyPath().toString())));
    }

    @Test
    void positionIdWhenNotNullNoViolation() {
        EmployeeDTO dto = validDTO();
        dto.setPositionId(42L);

        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(dto);
        assertTrue(violations.stream().noneMatch(v -> "positionId".equals(v.getPropertyPath().toString())));
    }

    @Test
    void allFieldsInvalid_ReturnsMultipleViolations() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setFirstName("");
        dto.setLastName("");
        dto.setEmail("invalid");
        dto.setPositionId(null);

        Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(dto);
        assertEquals(6, violations.size());
    }
}
