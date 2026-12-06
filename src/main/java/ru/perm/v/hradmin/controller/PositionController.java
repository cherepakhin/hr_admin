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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Validated
@Controller
@RequestMapping("/positions")
public class PositionController {

    private static final Logger log = LoggerFactory.getLogger(PositionController.class);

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
        Sort sort;
        if(direction.equals("desc")) {
            sort = Sort.by(sortField).descending();
        } else {
            sort = Sort.by(sortField).ascending();
        }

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
        return NamesView.CREATE_POSITION;
    }

    @PostMapping("/")
    public String createPosition(@ModelAttribute("position") Position position,
                                 BindingResult bindingResult,  Model model) {
        log.info("Create position: {}", position);
        // Validate @Size annotations
        Set<ConstraintViolation<Position>> violations = validator.validate(position);
        if (!violations.isEmpty()) {
            String errors = violations.stream().map(ConstraintViolation::getMessage).collect(Collectors.joining(", "));
            model.addAttribute("name", position.getName());
            model.addAttribute("error_for_name", errors);
            return NamesView.CREATE_POSITION;
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("name", position.getName());
            model.addAttribute("error_for_name", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return NamesView.CREATE_POSITION;
        }
        if (positionService.existsByName(position.getName())) {
            log.error("Должность с названием '{}' уже существует.", position.getName());
            model.addAttribute("name", position.getName());
            model.addAttribute("error_for_name", "Должность с таким названием уже существует.");
            return NamesView.CREATE_POSITION;
        }
        positionService.createPosition(position);
        return "redirect:/positions/";
    }

    @RequestMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Position position = positionService.getPositionById(id);
        model.addAttribute("position", position);
        return NamesView.EDIT_POSITION;
    }

    @PostMapping("/update/{id}")
    public String updatePosition(@PathVariable Long id,
                                 @ModelAttribute Position position,
                                 BindingResult bindingResult,
                                 Model model) {
        log.info("Update position: {}", position);
        // Validate @Size annotations
        Set<ConstraintViolation<Position>> violations = validator.validate(position);
        if (!violations.isEmpty()) {
            String errors = violations.stream().map(ConstraintViolation::getMessage).collect(Collectors.joining(", "));
            model.addAttribute("name", position.getName());
            model.addAttribute("error_for_name", errors);
            position.setId(id);
            return NamesView.EDIT_POSITION;
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("name", position.getName());
            model.addAttribute("error_for_name", bindingResult.getAllErrors().get(0).getDefaultMessage());
            position.setId(id);
            return NamesView.EDIT_POSITION;
        }
        try {
            positionService.updatePosition(id, position);
        } catch (IllegalArgumentException e) {
            model.addAttribute("name", position.getName());
            model.addAttribute("error_for_name", "Должность с таким названием уже существует.");
            position.setId(id);
            return NamesView.EDIT_POSITION;
        }
        return "redirect:/" + NamesView.POSITIONS + "/";
    }

    @RequestMapping(value = "/delete/{id}", method = org.springframework.web.bind.annotation.RequestMethod.GET)
    public String deletePosition(@PathVariable Long id) {
        positionService.deletePosition(id);
        log.info("deletePosition id={}", id);
        return "redirect:/positions/";
    }
}