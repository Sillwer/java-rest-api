package edu.school21.storeapi.controller.api;

import edu.school21.storeapi.models.dto.AddressDto;
import edu.school21.storeapi.models.dto.AddressNewDto;
import edu.school21.storeapi.models.dto.AddressUpdateDto;
import edu.school21.storeapi.service.AddressService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.net.URI;

@RestController
@RequestMapping(value = "/api/v1/addresses", produces = "application/json")
@AllArgsConstructor
@Validated
public class AddressController {
    final private AddressService addressService;

    @GetMapping
    public Page<AddressDto> findAll(
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) Integer limit,
            @RequestParam(defaultValue = "0") @Min(0) Integer offset,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String city) {
        AddressDto addressDto = new AddressDto();
        addressDto.setCountry(country);
        addressDto.setCity(city);
        return addressService.findAll(addressDto, offset, limit);
    }

    @GetMapping(value = "/{id}")
    public AddressDto findById(@PathVariable Long id) {
        return addressService.findById(id);
    }

    @PostMapping(consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Void> addAddress(@RequestBody @Valid AddressNewDto addressNewDto) {
        Long id = addressService.save(addressNewDto);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();

        return ResponseEntity.created(uri).build();
    }

    @PutMapping(value = "/{id}", consumes = "application/json")
    public AddressDto putAddress(@PathVariable Long id, @RequestBody @Validated(AddressUpdateDto.put.class) AddressUpdateDto addressUpdateDto) {
        return addressService.put(id, addressUpdateDto);
    }

    @PatchMapping(value = "/{id}", consumes = "application/json")
    public AddressDto patchAddress(@PathVariable Long id, @RequestBody @Valid AddressUpdateDto addressUpdateDto) {
        return addressService.patch(id, addressUpdateDto);
    }

    @DeleteMapping(value = "/{id}")
    public AddressDto deleteAddress(@PathVariable Long id) {
        return addressService.delete(id);
    }
}
