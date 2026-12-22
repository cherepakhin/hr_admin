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
import ru.perm.v.hradmin.exception.PositionAlreadyExistsException;
import ru.perm.v.hradmin.exception.PositionNotFoundException;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PositionController.class)
public class PositionControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private PositionService positionService;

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

	public void showCreateForm() throws Exception {
		mockMvc.perform(get("/positions/new"))
				.andExpect(status().isOk())
				.andExpect(view().name("create_position"))
				.andExpect(model().attributeExists("position"));
	}

	public void createPositionAndRedirect() throws Exception {
		String NAME_POSITION = "Manager";

		mockMvc.perform(post("/positions/")
						.param("name", NAME_POSITION))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/positions/"));

		verify(positionService).createPosition(argThat(p -> NAME_POSITION.equals(p.getName())));
	}

	public void notCreateDuplicatePosition() throws Exception {
		String NAME_POSITION = "Developer";
		doThrow(new PositionAlreadyExistsException("Position with name " + NAME_POSITION + " already exists"))
				.when(positionService).createPosition(any(Position.class));

		mockMvc.perform(post("/positions/")
						.param("name", NAME_POSITION))
				.andExpect(status().isOk())
				.andExpect(view().name("create_position"))
				.andExpect(model().attribute("error_for_name", "Должность с таким названием уже существует."));
	}

	public void showEditFormForExistingPosition() throws Exception {
		Position position = new Position(1L, "Developer");
		given(positionService.getPositionById(1L)).willReturn(position);

		mockMvc.perform(get("/positions/edit/1"))
				.andExpect(status().isOk())
				.andExpect(view().name("edit_position"))
				.andExpect(model().attributeExists("position"))
				.andExpect(model().attribute("position", position));
	}

	public void return404WhenPositionNotFoundForEdit() throws Exception {
		Long POSITION_ID = 999L;
		given(positionService.getPositionById(POSITION_ID))
				.willThrow(new PositionNotFoundException("Invalid position ID: " + POSITION_ID));

		// When & Then — controller catches and redirects, no exception should propagate
		mockMvc.perform(get("/positions/edit/" + POSITION_ID))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/positions/"));
	}

	public void shouldUpdate() throws Exception {
		String NAME_POSITION = "Developer";
		Long ID_POSITION = 1L;
		// Service throws PositionAlreadyExistsException for duplicate name
		given(positionService.getPositionById(ID_POSITION)).willReturn(new Position(ID_POSITION, NAME_POSITION));
		given(positionService.updatePosition(eq(ID_POSITION), any(Position.class)))
				.willThrow(new PositionAlreadyExistsException("Position with name " + NAME_POSITION + " already exists"));

		mockMvc.perform(post("/positions/update/" + ID_POSITION)
						.param("name", NAME_POSITION))
				.andExpect(status().isOk())
				.andExpect(view().name("edit_position"));
	}

	public void deletePositionAndRedirect() throws Exception {
		given(positionService.canDeletePosition(1L)).willReturn(true);

		mockMvc.perform(get("/positions/delete/1"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/positions/"));

		verify(positionService).deletePosition(1L);
	}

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

	public void createForShortName() throws Exception {
		// validator triggers @Size(min=3) validation, returns form with error
		mockMvc.perform(post("/positions/")
					.param("name", "E"))
					.andExpect(status().isOk())
					.andExpect(view().name("create_position"))
					.andExpect(model().attribute("name", "E"))
					.andExpect(model().attributeExists("error_for_name"));
	}

}
