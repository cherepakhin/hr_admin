package ru.perm.v.hradmin.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.perm.v.hradmin.exception.PositionNotFoundException;
import ru.perm.v.hradmin.service.PositionService;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({GlobalExceptionHandler.class, ru.perm.v.hradmin.controller.PositionRestController.class})
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PositionService positionService;

    @Test
    void handlePositionNotFoundWhenPositionNotFoundReturns404() throws Exception {
        when(positionService.canDeletePosition(999L)).thenThrow(new PositionNotFoundException("Invalid position ID: 999"));

        mockMvc.perform(get("/rest/positions/can_delete/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void handleGenericExceptionWhenUnexpectedErrorReturns500() throws Exception {
        when(positionService.canDeletePosition(1L)).thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/rest/positions/can_delete/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Internal server error"));
    }
}
