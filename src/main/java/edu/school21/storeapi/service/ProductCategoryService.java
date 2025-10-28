package edu.school21.storeapi.service;

import edu.school21.storeapi.models.dto.ProductCategoryDto;
import edu.school21.storeapi.models.mapper.ProductCategoryMapper;
import edu.school21.storeapi.repository.ProductCategoryRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ProductCategoryService {
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductCategoryMapper productCategoryMapper;

    public List<ProductCategoryDto> getProductCategories() {
        return productCategoryRepository
                .findAll()
                .stream()
                .map(productCategoryMapper::toProductCategoryDto)
                .toList();
    }
}
