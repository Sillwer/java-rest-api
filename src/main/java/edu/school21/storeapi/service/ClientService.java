package edu.school21.storeapi.service;

import edu.school21.storeapi.models.dto.AddressUpdateDto;
import edu.school21.storeapi.models.dto.ClientDto;
import edu.school21.storeapi.models.dto.ClientNewDto;
import edu.school21.storeapi.models.entity.Address;
import edu.school21.storeapi.models.entity.Client;
import edu.school21.storeapi.models.mapper.AddressMapper;
import edu.school21.storeapi.models.mapper.ClientMapper;
import edu.school21.storeapi.repository.AddressRepository;
import edu.school21.storeapi.repository.ClientRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;

@Service
@AllArgsConstructor
public class ClientService {
    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final AddressRepository addressRepository;
    private final AddressMapper addressMapper;

    public ClientDto findById(Long id, Boolean expandAddress) {
        Client client = clientRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not fount client with id = " + id + "."));

        ClientDto clientDto = clientMapper.toClientDto(client);
        if (expandAddress && clientDto.getAddressId() != null) {
            addressRepository
                    .findById(clientDto.getAddressId())
                    .ifPresent(address -> clientDto.setAddress(addressMapper.toAddressDto(address)));
        }

        return clientDto;
    }

    public Page<ClientDto> getAllByFiler(Client client, int limit, int offset, Boolean expandAddress) {
        Page<ClientDto> clientsPage = clientRepository
                .findAll(Example.of(client), PageRequest.of(offset, limit))
                .map(clientMapper::toClientDto);

        if (expandAddress) {
            clientsPage.forEach(clientDto -> {
                if (clientDto.getAddressId() != null) {
                    addressRepository
                            .findById(clientDto.getAddressId())
                            .ifPresent(a -> clientDto.setAddress(addressMapper.toAddressDto(a)));
                }
            });
        }

        return clientsPage;
    }

    @Transactional
    public Long saveNewClient(ClientNewDto clientNewDto) {
        Address address = addressRepository.save(addressMapper.toAddress(clientNewDto.getAddress()));
        Client client = clientMapper.toClient(clientNewDto);
        client.setAddressId(address.getId());
        client = clientRepository.save(client);
        return client.getId();
    }

    @Transactional
    public void putClientAddress(Long id, AddressUpdateDto addressUpdateDto) {
        Client client = clientRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not fount client with id = " + id + "."));

        if (client.getAddressId() != null) {
            Address address = addressMapper.toAddress(addressUpdateDto);
            address.setId(client.getAddressId());
            addressRepository.save(address);
        } else {
            Address address = addressRepository.save(addressMapper.toAddress(addressUpdateDto));
            client.setAddressId(address.getId());
            clientRepository.save(client);
        }
    }

    @Transactional
    public void deleteClientById(Long id) {
        Client client = clientRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not fount client with id = " + id + "."));
        
        clientRepository.deleteById(id);
        if (client.getAddressId() != null) {
            addressRepository.deleteById(client.getAddressId());
        }
    }
}
