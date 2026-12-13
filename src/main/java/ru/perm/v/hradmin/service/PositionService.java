package ru.perm.v.hradmin.service;

import ru.perm.v.hradmin.model.Position;
import org.springframework.data.domain.Sort;

import java.util.List;

public interface PositionService {
    List<Position> getAllPositions(Sort sort);
    Position getPositionById(Long id);
    Position createPosition(Position position);
    Position updatePosition(Long id, Position position);
    void deletePosition(Long id);
    boolean canDeletePosition(Long id);
}
