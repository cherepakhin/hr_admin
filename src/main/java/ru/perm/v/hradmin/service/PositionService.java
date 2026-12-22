package ru.perm.v.hradmin.service;

import ru.perm.v.hradmin.model.Position;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;

import java.util.List;

public interface PositionService {
    @Cacheable("positions")
    List<Position> getAllPositions(Sort sort);

    @Cacheable(value = "positions", key = "#id")
    Position getPositionById(Long id);

    @CacheEvict("positions")
    Position createPosition(Position position);

    @CacheEvict(value = "positions", key = "#id")
    Position updatePosition(Long id, Position position);

    @CacheEvict(value = "positions", key = "#id")
    void deletePosition(Long id);

    boolean canDeletePosition(Long id);
}
