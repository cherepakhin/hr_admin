package ru.perm.v.hradmin.controller;

import ru.perm.v.hradmin.service.PositionService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PositionRestControllerTest {

	@Test
	void canNotDeletePosition() {
		PositionService mockPositionService = mock(PositionService.class);
		Long POSITION_ID = 20L;

		Mockito.when(mockPositionService.canDeletePosition(POSITION_ID)).thenReturn(false);

		PositionRestController positionRestController = new PositionRestController(mockPositionService);
		Map<String, Boolean> answerCanDelete = positionRestController.canDeletePosition(POSITION_ID);

		assertEquals(Map.of("deleteable", false), answerCanDelete);
	}

	@Test
	void canDeletePosition() {
		PositionService mockPositionService = mock(PositionService.class);
		Long POSITION_ID = 20L;

		Mockito.when(mockPositionService.canDeletePosition(POSITION_ID)).thenReturn(true);

		PositionRestController positionRestController = new PositionRestController(mockPositionService);
		Map<String, Boolean> answerCanDelete = positionRestController.canDeletePosition(POSITION_ID);

		assertEquals(Map.of("deleteable", true), answerCanDelete);
	}
}
