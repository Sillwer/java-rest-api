package edu.school21.storeapi.controller.api;

import edu.school21.storeapi.models.dto.ProductCategoryDto;
import edu.school21.storeapi.service.ProductCategoryService;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@AllArgsConstructor
public class ProductCategoryController {
    private final ProductCategoryService categoryService;

    @GetMapping(path = "/api/v1/categories", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ProductCategoryDto> getProductCategories() {
        return categoryService.getProductCategories();
    }
}
