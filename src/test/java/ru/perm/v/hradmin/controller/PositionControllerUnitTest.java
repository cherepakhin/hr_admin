package ru.perm.v.hradmin.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.Model;
import ru.perm.v.hradmin.service.PositionService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PositionControllerUnitTest {

    @Mock
    private PositionService positionService;

    @Mock
    private Model model;

    @org.mockito.InjectMocks
    private PositionController controller;

    @Test
    void deletePositionWhenInUseThrowsIllegalStateException_redirects() {
        doThrow(new IllegalStateException("Cannot delete position: employees are assigned to this position"))
                .when(positionService).deletePosition(1L);

        String view = controller.deletePosition(1L);

        assertEquals("redirect:/positions/", view);
    }

    @Test
    void deletePositionWhenNotInUse_redirects() {
        doNothing().when(positionService).deletePosition(1L);

        String view = controller.deletePosition(1L);

        assertEquals("redirect:/positions/", view);
    }
}
