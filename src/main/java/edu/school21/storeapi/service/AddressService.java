package edu.school21.storeapi.service;

import edu.school21.storeapi.models.dto.AddressDto;
import edu.school21.storeapi.models.dto.AddressNewDto;
import edu.school21.storeapi.models.dto.AddressUpdateDto;
import edu.school21.storeapi.models.entity.Address;
import edu.school21.storeapi.models.mapper.AddressMapper;
import edu.school21.storeapi.repository.AddressRepository;

import lombok.AllArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;

@Service
@AllArgsConstructor
public class AddressService {
    final private AddressRepository addressRepository;
    final private AddressMapper addressMapper;

    public AddressDto findById(Long id) {
        Address address = addressRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("address with id " + id + " not found"));
        return addressMapper.toAddressDto(address);
    }

    public Page<AddressDto> findAll(AddressDto addressDtoExample, int offset, int limit) {
        Address addressExample = addressMapper.toAddress(addressDtoExample);

        return addressRepository
                .findAll(Example.of(addressExample), PageRequest.of(offset, limit))
                .map(addressMapper::toAddressDto);
    }

    public Long save(AddressNewDto addressNewDto) {
        Address newAddress = addressRepository.save(addressMapper.toAddress(addressNewDto));
        return newAddress.getId();
    }

    public AddressDto put(Long id, AddressUpdateDto addressUpdateDto) {
        if (!addressRepository.existsById(id)) {
            throw new EntityNotFoundException("Not found address entity with id = " + id + ".");
        }

        Address address = addressMapper.toAddress(addressUpdateDto);
        address.setId(id);
        addressRepository.save(address);
        return addressMapper.toAddressDto(address);
    }

    public AddressDto patch(Long id, AddressUpdateDto addressUpdateDto) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found address entity with id = " + id + "."));

        if (Strings.isNotBlank(addressUpdateDto.getCountry())) {
            address.setCountry(addressUpdateDto.getCountry());
        }

        if (Strings.isNotBlank(addressUpdateDto.getCity())) {
            address.setCity(addressUpdateDto.getCity());
        }

        if (Strings.isNotBlank(addressUpdateDto.getStreet())) {
            address.setStreet(addressUpdateDto.getStreet());
        }

        return addressMapper.toAddressDto(addressRepository.save(address));
    }

    public AddressDto delete(Long id) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not fount address entity with id = " + id + "."));
        addressRepository.deleteById(id);
        return addressMapper.toAddressDto(address);
    }
}
