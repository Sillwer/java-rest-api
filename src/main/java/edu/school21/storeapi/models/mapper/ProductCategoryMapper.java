package edu.school21.storeapi.models.mapper;

import edu.school21.storeapi.models.dto.ProductCategoryDto;
import edu.school21.storeapi.models.entity.ProductCategory;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProductCategoryMapper {
    ProductCategoryDto toProductCategoryDto(ProductCategory productCategory);
}
