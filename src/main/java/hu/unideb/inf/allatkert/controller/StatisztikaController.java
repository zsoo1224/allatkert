package hu.unideb.inf.allatkert.controller;

import hu.unideb.inf.allatkert.service.StatisztikaService;
import hu.unideb.inf.allatkert.service.dto.StatisztikaDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatisztikaController {

    private final StatisztikaService statisztikaService;

    public StatisztikaController(StatisztikaService statisztikaService) {
        this.statisztikaService = statisztikaService;
    }

    @GetMapping("/api/statisztika")
    public StatisztikaDto attekintes() {
        return statisztikaService.attekintes();
    }
}
