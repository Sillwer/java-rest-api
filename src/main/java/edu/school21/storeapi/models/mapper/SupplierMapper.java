package edu.school21.storeapi.models.mapper;

import edu.school21.storeapi.models.dto.SupplierDto;
import edu.school21.storeapi.models.dto.SupplierNewDto;
import edu.school21.storeapi.models.dto.SupplierUpdateDto;
import edu.school21.storeapi.models.entity.Supplier;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SupplierMapper {
    @Mapping(target = "address", ignore = true)
    SupplierDto toSupplierDto(Supplier supplier);

    Supplier toSupplier(SupplierDto supplierDto);

    @Mapping(target = "address", ignore = true)
    SupplierNewDto toSupplierNewDto(Supplier supplier);

    @Mapping(target = "address", ignore = true)
    SupplierUpdateDto toSupplierUpdateDto(Supplier supplier);
}
