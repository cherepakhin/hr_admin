package ru.perm.v.hradmin.controller;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import ru.perm.v.hradmin.model.Position;
import ru.perm.v.hradmin.service.PositionService;
import ru.perm.v.hradmin.exception.PositionAlreadyExistsException;
import ru.perm.v.hradmin.exception.PositionNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Set;

@Validated
@Controller
@RequestMapping("/positions")
public class PositionController {

    private static final Logger log = LoggerFactory.getLogger(PositionController.class);

    private static final String ERROR_DUPLICATE_POSITION = "Должность с таким названием уже существует.";

    private final PositionService positionService;
    private final Validator validator;

    public PositionController(PositionService positionService) {
        this.positionService = positionService;
        this.validator = buildDefaultValidatorFactory().getValidator();
    }

    private static ValidatorFactory buildDefaultValidatorFactory() {
        return jakarta.validation.Validation.buildDefaultValidatorFactory();
    }

    @RequestMapping("/")
    public String listPositions(Model model,
                                @RequestParam(defaultValue = "name")
                                @Pattern(regexp = "^(id|name)$", message = "Направление должно быть 'id' или 'name'")
                                String sortField,

                                @RequestParam(defaultValue = "asc")
                                @Pattern(regexp = "^(asc|desc)$", message = "Направление должно быть 'asc' или 'desc'")
                                String direction) {
        log.info("get all positions");
        log.info("sortField {}", sortField);
        log.info("direction {}", direction);
        Sort sort = SortUtils.by(direction, sortField);

        List<Position> positions = positionService.getAllPositions(sort);

        model.addAttribute("positions", positions);
        model.addAttribute("sortField", sortField);
        model.addAttribute("direction", direction);
        return "show_positions";
    }

    @RequestMapping("/new")
    public String showCreateForm(Model model) {
        Position position = new Position();
        position.setName("");
        model.addAttribute("position", position);
        model.addAttribute("positions", positionService.getAllPositions(Sort.by("id")));
        return NamesView.CREATE_POSITION;
    }

    @PostMapping("/")
    public String createPosition(@ModelAttribute("position") Position position,
                                 Model model) {
        log.info("Create position: {}", position);
        if (!addValidationErrors(position, model)) {
            return NamesView.CREATE_POSITION;
        }
        try {
            positionService.createPosition(position);
        } catch (PositionAlreadyExistsException e) {
            model.addAttribute("name", position.getName());
            model.addAttribute("error_for_name", ERROR_DUPLICATE_POSITION);
            return NamesView.CREATE_POSITION;
        }
        return "redirect:/positions/";
    }

    @RequestMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            Position position = positionService.getPositionById(id);
            model.addAttribute("position", position);
        } catch (PositionNotFoundException e) {
            return "redirect:/positions/";
        }
        return NamesView.EDIT_POSITION;
    }

    @PostMapping("/update/{id}")
    public String updatePosition(@PathVariable Long id,
                                 @ModelAttribute Position position,
                                 Model model) {
        log.info("Update position: {}", position);
        if (!addValidationErrors(position, model)) {
            position.setId(id);
            return NamesView.EDIT_POSITION;
        }
        try {
            positionService.updatePosition(id, position);
        } catch (PositionAlreadyExistsException e) {
            model.addAttribute("name", position.getName());
            model.addAttribute("error_for_name", ERROR_DUPLICATE_POSITION);
            position.setId(id);
            return NamesView.EDIT_POSITION;
        }
        return "redirect:/" + NamesView.POSITIONS + "/";
    }

    private boolean addValidationErrors(Position position, Model model) {
        Set<ConstraintViolation<Position>> violations = validator.validate(position);
        if (!violations.isEmpty()) {
            model.addAttribute("name", position.getName());
            violations.forEach(v -> model.addAttribute("error_for_" + v.getPropertyPath().toString(), v.getMessage()));
            return false;
        }
        return true;
    }

    @RequestMapping(value = "/delete/{id}", method = org.springframework.web.bind.annotation.RequestMethod.GET)
    public String deletePosition(@PathVariable Long id) {
        log.info("deletePosition id={}", id);
        try {
            positionService.deletePosition(id);
        } catch (IllegalStateException e) {
            return "redirect:/positions/";
        }
        return "redirect:/positions/";
    }
}