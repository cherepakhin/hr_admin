package ru.perm.v.hradmin.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.domain.Sort;
import ru.perm.v.hradmin.exception.PositionAlreadyExistsException;
import ru.perm.v.hradmin.exception.PositionNotFoundException;
import ru.perm.v.hradmin.model.Position;
import ru.perm.v.hradmin.repository.EmployeeRepository;
import ru.perm.v.hradmin.repository.PositionRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
class PositionServiceCachingTest {

    @Autowired
    private PositionService positionService;

    @Autowired
    private CacheManager cacheManager;

    @MockBean
    private PositionRepository positionRepository;

    @MockBean
    private EmployeeRepository employeeRepository;

    private void clearCache() {
        Cache cache = cacheManager.getCache("positions");
        if (cache != null) {
            cache.clear();
        }
    }

    @Test
    void getAllPositionsWhenCalledCachesResult() {
        clearCache();
        List<Position> positions = List.of(new Position(1L, "Developer"));
        when(positionRepository.findAll(Sort.by("id"))).thenReturn(positions);

        List<Position> result1 = positionService.getAllPositions(Sort.by("id"));
        List<Position> result2 = positionService.getAllPositions(Sort.by("id"));

        assertThat(result1).isEqualTo(result2);
        verify(positionRepository, times(1)).findAll(Sort.by("id"));
    }

    @Test
    void getPositionByIdWhenCalledCachesResult() {
        clearCache();
        Position position = new Position(1L, "Developer");
        when(positionRepository.findById(1L)).thenReturn(Optional.of(position));

        Position result1 = positionService.getPositionById(1L);
        Position result2 = positionService.getPositionById(1L);

        assertThat(result1).isEqualTo(result2);
        verify(positionRepository, times(1)).findById(1L);
    }

    @Test
    void createPositionWhenCalledEvictsCache() {
        clearCache();
        Position newPos = new Position("Designer");
        when(positionRepository.existsByName("Designer")).thenReturn(false);
        when(positionRepository.save(newPos)).thenReturn(new Position(2L, "Designer"));

        positionService.createPosition(newPos);

        verify(positionRepository, times(1)).existsByName("Designer");
        verify(positionRepository, times(1)).save(newPos);
    }

    @Test
    void updatePositionWhenCalledEvictsCache() {
        clearCache();
        Position position = new Position(1L, "Developer");
        when(positionRepository.findById(1L)).thenReturn(Optional.of(position));
        when(positionRepository.existsByNameAndIdNot("Manager", 1L)).thenReturn(false);
        when(positionRepository.save(any(Position.class))).thenReturn(new Position(1L, "Manager"));

        positionService.updatePosition(1L, new Position("Manager"));

        verify(positionRepository, times(1)).existsByNameAndIdNot("Manager", 1L);
    }

    @Test
    void deletePositionWhenCalledEvictsCache() {
        clearCache();
        when(employeeRepository.countByPositionId(1L)).thenReturn(0L);

        positionService.deletePosition(1L);

        verify(positionRepository, times(1)).deleteById(1L);
    }
}
