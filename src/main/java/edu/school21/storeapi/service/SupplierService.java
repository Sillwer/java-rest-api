package edu.school21.storeapi.service;

import edu.school21.storeapi.models.dto.AddressUpdateDto;
import edu.school21.storeapi.models.dto.SupplierDto;
import edu.school21.storeapi.models.dto.SupplierNewDto;
import edu.school21.storeapi.models.dto.SupplierUpdateDto;
import edu.school21.storeapi.models.entity.Address;
import edu.school21.storeapi.models.entity.Supplier;
import edu.school21.storeapi.models.mapper.AddressMapper;
import edu.school21.storeapi.models.mapper.SupplierMapper;
import edu.school21.storeapi.repository.AddressRepository;
import edu.school21.storeapi.repository.SupplierRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.util.concurrent.atomic.AtomicReference;

@Service
@AllArgsConstructor
public class SupplierService {
    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;
    private final AddressRepository addressRepository;
    private final AddressMapper addressMapper;

    public SupplierDto findSupplierById(Long id, Boolean expandAddress) {
        Supplier supplier = supplierRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found supplier with id = " + id + "."));

        SupplierDto supplierDto = supplierMapper.toSupplierDto(supplier);

        if (expandAddress && supplierDto.getAddressId() != null) {
            addressRepository
                    .findById(supplierDto.getAddressId())
                    .ifPresent(address -> supplierDto.setAddress(addressMapper.toAddressDto(address)));
        }

        return supplierDto;
    }

    public Page<SupplierDto> findSuppliersByExample(Supplier supplier, Boolean expandAddress, Integer limit, Integer offset) {
        Page<SupplierDto> SupplierDtoPage = supplierRepository
                .findAll(Example.of(supplier), PageRequest.of(offset, limit))
                .map(supplierMapper::toSupplierDto);

        if (expandAddress) {
            SupplierDtoPage.forEach(supplierDto -> {
                if (supplierDto.getAddressId() != null) {
                    addressRepository
                            .findById(supplierDto.getAddressId())
                            .ifPresent(address -> supplierDto.setAddress(addressMapper.toAddressDto(address)));
                }
            });
        }

        return SupplierDtoPage;
    }

    @Transactional
    public Long saveNewSupplier(SupplierNewDto supplierNewDto) {
        Address address = addressRepository.save(addressMapper.toAddress(supplierNewDto.getAddress()));

        Supplier supplier = supplierRepository.save(new Supplier(
                null,
                supplierNewDto.getName(),
                address.getId(),
                supplierNewDto.getPhoneNumber())
        );

        return supplier.getId();
    }

    @Transactional
    public void putAddress(Long supplierId, AddressUpdateDto addressUpdateDto) {
        Supplier supplier = supplierRepository
                .findById(supplierId)
                .orElseThrow(() -> new EntityNotFoundException("Not found supplier with id = " + supplierId + "."));
        Long prevAddressId = supplier.getAddressId();

        Address address = addressRepository.save(addressMapper.toAddress(addressUpdateDto));
        supplier.setAddressId(address.getId());
        if (prevAddressId != null) {
            addressRepository.deleteById(prevAddressId);
        }
    }

    public void deleteSupplier(Long id) {
        if (!supplierRepository.existsById(id)) {
            throw new EntityNotFoundException("Not found supplier with id = " + id + ".");
        }
        supplierRepository.deleteById(id);
    }

//    @Transactional
//    public void updateSupplier(Long supplierId, SupplierUpdateDto supplierUpdateDto) {
//        Supplier prevSupplier = supplierRepository.findById(supplierId).orElse(null);
//        Long prevAddressId = prevSupplier != null ? prevSupplier.getAddressId() : null;
//
//        Address address = addressRepository.save(addressMapper.toAddress(supplierUpdateDto.getAddress()));
//
//        supplierRepository.save(new Supplier(
//                supplierId,
//                supplierUpdateDto.getName(),
//                address.getId(),
//                supplierUpdateDto.getPhoneNumber())
//        );
//        if (prevAddressId != null) {
//            addressRepository.deleteById(prevAddressId);
//        }
//    }
//
//    @Transactional
//    public void patchSupplier(Long id, SupplierUpdateDto supplierUpdateDto) {
//        Supplier supplier = supplierRepository
//                .findById(id)
//                .orElseThrow(() -> new EntityNotFoundException("Not found supplier with id = " + id + "."));
//
//        if (supplierUpdateDto.getName() != null) {
//            supplier.setName(supplierUpdateDto.getName());
//        }
//        if (supplierUpdateDto.getPhoneNumber() != null) {
//            supplier.setPhoneNumber(supplierUpdateDto.getPhoneNumber());
//        }
//        Long prevAddressId = null;
//        boolean addressUpdated = false;
//        if (supplierUpdateDto.getAddress() != null) {
//            if (supplier.getAddressId() != null) {
//                prevAddressId = supplier.getAddressId();
//            }
//            Address address = addressRepository.save(addressMapper.toAddress(supplierUpdateDto.getAddress()));
//            supplier.setAddressId(address.getId());
//            addressUpdated = true;
//        }
//
//        supplierRepository.save(supplier);
//        if (addressUpdated && prevAddressId != null) {
//            addressRepository.deleteById(prevAddressId);
//        }
//    }
}
