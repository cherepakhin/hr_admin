package ru.perm.v.hradmin.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.perm.v.hradmin.exception.PositionAlreadyExistsException;
import ru.perm.v.hradmin.exception.PositionNotFoundException;
import ru.perm.v.hradmin.model.Position;
import ru.perm.v.hradmin.repository.EmployeeRepository;
import ru.perm.v.hradmin.repository.PositionRepository;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PositionServiceImplTest {

    @Mock
    private PositionRepository positionRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private PositionServiceImpl positionService;

    private Position position() {
        return new Position(1L, "Developer");
    }

    // --- getAllPositions ---

    @Test
    void getAllPositionsWhenCalledReturnsSortedList() {
        List<Position> list = List.of(position());
        Sort sort = Sort.by("id");
        when(positionRepository.findAll(sort)).thenReturn(list);

        List<Position> result = positionService.getAllPositions(sort);

        assertEquals(1, result.size());
        verify(positionRepository).findAll(sort);
    }

    // --- getPositionById ---

    @Test
    void getPositionByIdWhenExistsReturnsPosition() {
        when(positionRepository.findById(1L)).thenReturn(Optional.of(position()));

        Position result = positionService.getPositionById(1L);

        assertEquals("Developer", result.getName());
    }

    @Test
    void getPositionByIdWhenNotFoundThrows() {
        when(positionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PositionNotFoundException.class, () -> positionService.getPositionById(99L));
    }

    // --- createPosition ---

    @Test
    void createPositionWhenNameFreeSavesAndReturns() {
        Position newPos = new Position("Designer");
        when(positionRepository.existsByName("Designer")).thenReturn(false);
        when(positionRepository.save(newPos)).thenReturn(new Position(2L, "Designer"));

        Position result = positionService.createPosition(newPos);

        assertEquals(2L, result.getId());
        verify(positionRepository).save(newPos);
    }

    @Test
    void createPositionWhenNameExistsThrows() {
        Position newPos = new Position("Developer");
        when(positionRepository.existsByName("Developer")).thenReturn(true);

        assertThrows(PositionAlreadyExistsException.class, () -> positionService.createPosition(newPos));

        verify(positionRepository, never()).save(any());
    }

    // --- updatePosition ---

    @Test
    void updatePositionWhenIdNotFoundThrows() {
        when(positionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PositionNotFoundException.class, () -> positionService.updatePosition(99L, new Position("X")));
    }

    @Test
    void updatePositionWhenNameTakenByOtherThrows() {
        Position existing = new Position(1L, "Developer");
        when(positionRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(positionRepository.existsByNameAndIdNot("Designer", 1L)).thenReturn(true);

        assertThrows(PositionAlreadyExistsException.class, () -> positionService.updatePosition(1L, new Position("Designer")));

        verify(positionRepository, never()).save(any());
    }

    @Test
    void updatePositionWhenNameFreeSaves() {
        Position existing = new Position(1L, "Developer");
        when(positionRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(positionRepository.existsByNameAndIdNot("Developer", 1L)).thenReturn(false);
        when(positionRepository.save(any(Position.class))).thenReturn(existing);

        Position result = positionService.updatePosition(1L, new Position("Developer"));

        assertEquals(1L, result.getId());
        verify(positionRepository).save(any(Position.class));
    }

    // --- deletePosition ---

    @Test
    void deletePositionWhenNoEmployeesSucceeds() {
        when(employeeRepository.countByPositionId(1L)).thenReturn(0L);

        assertDoesNotThrow(() -> positionService.deletePosition(1L));

        verify(positionRepository).deleteById(1L);
    }

    @Test
    void deletePositionWhenEmployeesExistThrows() {
        when(employeeRepository.countByPositionId(1L)).thenReturn(1L);

        assertThrows(IllegalStateException.class, () -> positionService.deletePosition(1L));

        verify(positionRepository, never()).deleteById(any());
    }

    // --- canDeletePosition ---

    @Test
    void canDeletePositionWhenCountZeroReturnsTrue() {
        when(employeeRepository.countByPositionId(1L)).thenReturn(0L);

        assertTrue(positionService.canDeletePosition(1L));
    }

    @Test
    void canDeletePositionWhenCountGreaterThanZeroReturnsFalse() {
        when(employeeRepository.countByPositionId(1L)).thenReturn(5L);

        assertFalse(positionService.canDeletePosition(1L));
    }
}
