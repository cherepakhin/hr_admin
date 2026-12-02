package ru.perm.v.hradmin.controller;

import ru.perm.v.hradmin.service.PositionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rest/positions/")
public class PositionRestController {
    private static final Logger log = LoggerFactory.getLogger(PositionRestController.class);

    private final PositionService positionService;

    @Autowired
    public PositionRestController(PositionService positionService) {
        this.positionService = positionService;
    }

    @GetMapping("/can_delete/{id}")
    public String canDeletePosition(@PathVariable Long id) {
        log.info("Verify delete position id: {}", id);
        boolean deleteable = positionService.canDeletePosition(id);
        if(deleteable) {
            return "{\"deleteable\": true}";
        } else {
            return "{\"deleteable\": false}";
        }
    }
}
