package ru.perm.v.hradmin.controller;

import ru.perm.v.hradmin.model.Position;
import ru.perm.v.hradmin.service.PositionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PositionController.class)
public class PositionControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private PositionService positionService;

	@Test
	public void listPositions() throws Exception {
		Position dev = new Position(1L, "Developer");
		given(positionService.getAllPositions(any(Sort.class))).willReturn(Collections.singletonList(dev));

		mockMvc.perform(get("/positions/"))
				.andExpect(status().isOk())
				.andExpect(view().name("show_positions"))
				.andExpect(model().attributeExists("positions"))
				.andExpect(model().attribute("positions", org.hamcrest.Matchers.hasSize(1)))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Developer")));
	}

	@Test
	public void showCreateForm() throws Exception {
		mockMvc.perform(get("/positions/new"))
				.andExpect(status().isOk())
				.andExpect(view().name("create_position"))
				.andExpect(model().attributeExists("position"));
	}

	@Test
	public void createPositionAndRedirect() throws Exception {
		String NAME_POSITION = "Manager";
		given(positionService.existsByName(NAME_POSITION)).willReturn(false);

		mockMvc.perform(post("/positions/")
						.param("name", NAME_POSITION))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/positions/"));

		verify(positionService).createPosition(argThat(p -> NAME_POSITION.equals(p.getName())));
	}

	@Test
	public void notCreateDuplicatePosition() throws Exception {
		String NAME_POSITION = "Developer";
		doThrow(new IllegalArgumentException("Position with name " + NAME_POSITION + " already exists"))
				.when(positionService).createPosition(any(Position.class));

		mockMvc.perform(post("/positions/")
						.param("name", NAME_POSITION))
				.andExpect(status().isOk())
				.andExpect(view().name("create_position"))
				.andExpect(model().attribute("error_for_name", "Должность с таким названием уже существует."));
	}

	@Test
	public void showEditFormForExistingPosition() throws Exception {
		Position position = new Position(1L, "Developer");
		given(positionService.getPositionById(1L)).willReturn(position);

		mockMvc.perform(get("/positions/edit/1"))
				.andExpect(status().isOk())
				.andExpect(view().name("edit_position"))
				.andExpect(model().attributeExists("position"))
				.andExpect(model().attribute("position", position));
	}

	@Test
	public void return404WhenPositionNotFoundForEdit() {
		Long POSITION_ID = 999L;
		given(positionService.getPositionById(POSITION_ID))
				.willThrow(new IllegalArgumentException("Invalid position ID: " + POSITION_ID));

		Exception exception = null;
		try {
			mockMvc.perform(get("/positions/edit/" + POSITION_ID));
		} catch (Exception e) {
			exception = e;
		}

		assertNotNull(exception);
		assertThat(exception.getMessage()).isEqualTo("Request processing failed: java.lang.IllegalArgumentException: Invalid position ID: " + POSITION_ID);
	}

	@Test
	public void shouldUpdate() throws Exception {
		String NAME_POSITION = "Developer";
		Long ID_POSITION = 1L;
		// Service throws IllegalArgumentException for duplicate name
		given(positionService.getPositionById(ID_POSITION)).willReturn(new Position(ID_POSITION, NAME_POSITION));
		given(positionService.updatePosition(eq(ID_POSITION), any(Position.class)))
				.willThrow(new IllegalArgumentException("Position with name " + NAME_POSITION + " already exists"));

		mockMvc.perform(post("/positions/update/" + ID_POSITION)
						.param("name", NAME_POSITION))
				.andExpect(status().isOk())
				.andExpect(view().name("edit_position"));
	}

	@Test
	public void deletePositionAndRedirect() throws Exception {
		given(positionService.canDeletePosition(1L)).willReturn(true);

		mockMvc.perform(get("/positions/delete/1"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/positions/"));

		verify(positionService).deletePosition(1L);
	}

	@Test
	public void updateForShortName() throws Exception {
		Long ID_POSITION = 1L;
		String SHORT_NAME_POSITION = "E";

		// validator triggers @Size(min=3) validation, returns form with error
		mockMvc.perform(post("/positions/update/" + ID_POSITION)
						.param("name", SHORT_NAME_POSITION))
						.andExpect(status().isOk())
						.andExpect(view().name("edit_position"))
						.andExpect(model().attribute("name", SHORT_NAME_POSITION))
						.andExpect(model().attributeExists("error_for_name"));
	}

	@Test
	public void createForShortName() throws Exception {
		// validator triggers @Size(min=3) validation, returns form with error
		mockMvc.perform(post("/positions/")
					.param("name", "E"))
					.andExpect(status().isOk())
					.andExpect(view().name("create_position"))
					.andExpect(model().attribute("name", "E"))
					.andExpect(model().attributeExists("error_for_name"));
	}

	@Test
	public void shouldReturnBadRequestWhenDirectionIsInvalid() {
		given(positionService.getAllPositions(any(Sort.class)))
				.willReturn(List.of(new Position(1L, "Developer")));

		Exception exception = null;
		try {
			mockMvc.perform(get("/positions/")
							.param("direction", "invalid_direction"))
					.andExpect(status().isBadRequest());
		} catch (Exception e) {
			exception = e;
		}

		assertNotNull(exception);
		assertEquals("Request processing failed: jakarta.validation.ConstraintViolationException: listPositions.direction: Направление должно быть 'asc' или 'desc'", exception.getMessage());
	}

	@Test
	public void shouldReturnBadRequestWhenSrtFieldEqNameIsInvalid() {
		given(positionService.getAllPositions(any(Sort.class)))
				.willReturn(List.of(new Position(1L, "Developer")));

		Exception exception = null;
		try {
			mockMvc.perform(get("/positions/")
							.param("sortField", "invalid_name")
							.param("direction", "asc"))
					.andExpect(status().isBadRequest());
		} catch (Exception e) {
			exception = e;
		}

		assertNotNull(exception);
		assertEquals("Request processing failed: jakarta.validation.ConstraintViolationException: listPositions.sortField: Направление должно быть 'id' или 'name'", exception.getMessage());
	}
}
