package edu.school21.storeapi.models.mapper;

import edu.school21.storeapi.models.dto.AddressDto;
import edu.school21.storeapi.models.dto.AddressNewDto;
import edu.school21.storeapi.models.dto.AddressUpdateDto;
import edu.school21.storeapi.models.entity.Address;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

// @Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AddressMapper {
    AddressDto toAddressDto(Address address);

    Address toAddress(AddressDto addressDto);

    @Mapping(target = "id", ignore = true)
    Address toAddress(AddressNewDto addressNewDto);

    @Mapping(target = "id", ignore = true)
    Address toAddress(AddressUpdateDto addressUpdateDto);

    AddressNewDto toAddressNewDto(Address address);

    AddressUpdateDto toAddressUpdateDto(Address address);
}
