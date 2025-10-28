package edu.school21.storeapi.controller.api;

import edu.school21.storeapi.models.dto.*;
import edu.school21.storeapi.models.entity.Supplier;
import edu.school21.storeapi.service.SupplierService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.net.URI;

@RestController
@AllArgsConstructor
@Validated
public class SupplierController {
    private final SupplierService supplierService;

    @GetMapping(path = "/api/v1/suppliers/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public SupplierDto getSupplierById(@PathVariable Long id, @RequestParam(name = "expand_address", defaultValue = "false") Boolean expandAddress) {
        return supplierService.findSupplierById(id, expandAddress);
    }

    @GetMapping(path = "/api/v1/suppliers", produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<SupplierDto> getSuppliers(
            @RequestParam(name = "limit", defaultValue = "20") @Min(0) @Max(50) Integer limit,
            @RequestParam(name = "offset", defaultValue = "0") @Min(0) Integer offset,
            @RequestParam(name = "expand_address", defaultValue = "false") Boolean expandAddress,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "address_id", required = false) Long addressId,
            @RequestParam(name = "phone_number", required = false) String phoneNumber
    ) {
        Supplier supplier = new Supplier(null, name, addressId, phoneNumber);
        return supplierService.findSuppliersByExample(supplier, expandAddress, limit, offset);
    }

    @PostMapping(path = "/api/v1/suppliers", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> postNewSupplier(@RequestBody @Valid SupplierNewDto supplierNewDto) {
        Long id = supplierService.saveNewSupplier(supplierNewDto);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();

        return ResponseEntity.created(uri).build();
    }

    @PutMapping(path = "/api/v1/suppliers/{id}/address", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> putAddress(@PathVariable Long id, @RequestBody @Validated(AddressUpdateDto.put.class) AddressUpdateDto addressUpdateDto) {
        supplierService.putAddress(id, addressUpdateDto);
        return ResponseEntity.noContent().build();
    }


//    @PutMapping(path = "/api/v1/suppliers/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<Void> putSupplier(@RequestBody @Validated(SupplierUpdateDto.put.class) SupplierUpdateDto supplierupdateDto, @PathVariable Long id) {
//        supplierService.updateSupplier(id, supplierupdateDto);
//        return ResponseEntity.noContent().build();
//    }
//
//    @PatchMapping(path = "/api/v1/suppliers/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<Void> patchSupplier(@RequestBody @Valid SupplierUpdateDto supplierUpdateDto, @PathVariable Long id) {
//        supplierService.patchSupplier(id, supplierUpdateDto);
//        return ResponseEntity.noContent().build();
//    }

    @DeleteMapping(path = "/api/v1/suppliers/{id}")
    public ResponseEntity<Void> deleteSupplier(@PathVariable Long id) {
        supplierService.deleteSupplier(id);
        return ResponseEntity.noContent().build();
    }
}
