package ru.perm.v.hradmin.repository;

import ru.perm.v.hradmin.model.Position;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PositionRepositoryFindByNameTest {

    @Autowired
    private PositionRepository positionRepository;

    @Test
    void findPositionByNameWhenExistsReturnsPosition() {
        Position pos = new Position();
        pos.setName("Developer");
        positionRepository.save(pos);

        List<Position> result = positionRepository.findPositionByName("Developer");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Developer");
    }

    @Test
    void findPositionByNameWhenNotFoundReturnsEmpty() {
        positionRepository.save(new Position("Developer"));

        List<Position> result = positionRepository.findPositionByName("Designer");

        assertThat(result).isEmpty();
    }

    @Test
    void findPositionByNameWhenNullReturnsEmpty() {
        List<Position> result = positionRepository.findPositionByName(null);

        assertThat(result).isEmpty();
    }

    @Test
    void findPositionByNameWhenEmptyReturnsEmpty() {
        List<Position> result = positionRepository.findPositionByName("");

        assertThat(result).isEmpty();
    }

    @Test
    void findPositionByNameIsCaseSensitive() {
        positionRepository.save(new Position("Developer"));

        List<Position> result = positionRepository.findPositionByName("developer");

        assertThat(result).isEmpty();
    }

    @Test
    void findPositionByNameContainsIgnoreCaseWhenExistsReturnsPosition() {
        positionRepository.save(new Position("Директор"));

        List<Position> result = positionRepository.findPositionByNameContainsIgnoreCase("директор");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Директор");
    }

    @Test
    void findPositionByNameContainsIgnoreCaseWhenNotFoundReturnsEmpty() {
        positionRepository.save(new Position("Developer"));

        List<Position> result = positionRepository.findPositionByNameContainsIgnoreCase("Manager");

        assertThat(result).isEmpty();
    }
}
