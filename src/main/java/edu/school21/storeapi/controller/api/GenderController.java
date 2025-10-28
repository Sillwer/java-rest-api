package edu.school21.storeapi.controller.api;

import edu.school21.storeapi.models.entity.Gender;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GenderController {
    @GetMapping(path = "/api/v1/genders")
    public Gender[] getGenders() {
        return Gender.values();
    }
}
