package edu.school21.storeapi.models.mapper;

import edu.school21.storeapi.models.dto.ClientDto;
import edu.school21.storeapi.models.dto.ClientNewDto;
import edu.school21.storeapi.models.entity.Client;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ClientMapper {
    Client toClient(ClientDto clientDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "addressId", ignore = true)
    Client toClient(ClientNewDto clientNewDto);

    @Mapping(target = "address", ignore = true)
    ClientNewDto toClientNewDto(Client client);

    @Mapping(target = "address", ignore = true)
    ClientDto toClientDto(Client client);
}
