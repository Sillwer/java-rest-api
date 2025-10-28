package edu.school21.storeapi.models.mapper;

import edu.school21.storeapi.models.dto.ProductCategoryDto;
import edu.school21.storeapi.models.dto.ProductDto;
import edu.school21.storeapi.models.dto.ProductNewDto;
import edu.school21.storeapi.models.dto.SupplierDto;
import edu.school21.storeapi.models.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProductMapper {
    @Mapping(target = "id", source = "product.id")
    @Mapping(target = "name", source = "product.name")
    ProductDto toProductDto(Product product, ProductCategoryDto productCategory, SupplierDto supplier);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "lastUpdateDate", ignore = true)
    @Mapping(target = "imageId", ignore = true)
    Product toProduct(ProductNewDto productNewDto);

    ProductNewDto toProductNewDto(Product product);
}
