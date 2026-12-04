package ru.perm.v.hradmin.service;

import ru.perm.v.hradmin.model.Position;
import ru.perm.v.hradmin.repository.PositionRepository;
import ru.perm.v.hradmin.repository.EmployeeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@Transactional
public class PositionServiceImpl implements PositionService {

    private static final Logger log = LoggerFactory.getLogger(PositionServiceImpl.class);

    private final PositionRepository positionRepository;
    private final EmployeeRepository employeeRepository;

    public PositionServiceImpl(PositionRepository positionRepository, EmployeeRepository employeeRepository) {
        this.positionRepository = positionRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public List<Position> getAll() {
        log.info("getAll");
        List<Position> positions = positionRepository.findAllAndSort(Sort.by(Sort.Direction.ASC, "id"));
        if (positions == null || positions.isEmpty()) {
            positions = List.of();
        }
        return positions;
    }

    @Override
    public List<Position> getAllPositions(Sort sort) {
        log.info("getAllPositions");
        List<Position> positions = positionRepository.findAllAndSort(sort);
        if (positions == null || positions.isEmpty()) {
            positions = List.of();
        }
        return positions;
    }

    @Override
    public Position getPositionById(Long id) {
        log.info("getPositionById id={}", id);
        return positionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid position ID: " + id));
    }

    @Override
    public Position createPosition(Position position) {
        log.info("createPosition position={}", position);
        position.setId(getNextId());
        return positionRepository.save(position);
    }

    @Override
    public Position updatePosition(Long id, Position position) {
        log.info("updatePosition id={} position={}", id, position);
        Position existing = positionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid position ID: " + id));
        if (positionRepository.existsByNameAndIdNot(position.getName(), id)) {
            log.error("Position with name {} already exists", position.getName());
            throw new IllegalArgumentException("Position with name " + position.getName() + " already exists");
        }
        position.setId(id);
        return positionRepository.save(position);
    }

    @Override
    public void deletePosition(Long id) {
        log.info("deletePosition id={}", id);
        if (!canDeletePosition(id)) {
            log.error("Cannot delete position {}: employees assigned", id);
            throw new IllegalStateException("Cannot delete position: employees are assigned to this position");
        }
        positionRepository.sqlDeleteById(id);
    }

    @Override
    public boolean canDeletePosition(Long id) {
        log.info("canDeletePosition id={}", id);
        return employeeRepository.findAllByPosition(id).isEmpty();
    }

    @Override
    public boolean existsByName(String name) {
        return positionRepository.existsByName(name);
    }

    @Override
    public boolean existsByNameAndIdNot(String name, Long id) {
        return positionRepository.existsByNameAndIdNot(name, id);
    }

    @Override
    public Long getNextId() {
        return positionRepository.getNextId();
    }

    @Override
    public List<Position> searchByName(String name) {
        log.info("searchByName name={}", name);
        return positionRepository.findPositionByName(name);
    }

    @Override
    public List<Position> searchByNameContainsIgnoreCase(String name) {
        log.info("searchByNameContainsIgnoreCase name={}", name);
        return positionRepository.findPositionByNameContainsIgnoreCase(name);
    }
}
