package edu.school21.storeapi.controller.api;

import edu.school21.storeapi.models.dto.AddressUpdateDto;
import edu.school21.storeapi.models.dto.ClientDto;
import edu.school21.storeapi.models.dto.ClientNewDto;
import edu.school21.storeapi.models.entity.Client;
import edu.school21.storeapi.models.entity.Gender;
import edu.school21.storeapi.service.ClientService;
import io.swagger.v3.oas.annotations.Parameter;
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
import java.time.LocalDate;

@RestController
@AllArgsConstructor
@Validated
public class ClientController {
    private final ClientService clientService;

    @GetMapping(path = "/api/v1/clients/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ClientDto getById(@PathVariable Long id, @RequestParam(name = "expand_address", defaultValue = "false") Boolean expandAddress) {
        return clientService.findById(id, expandAddress);
    }

    @GetMapping(path = "/api/v1/clients", produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<ClientDto> getAllByFilter(
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) Integer limit,
            @RequestParam(defaultValue = "0") @Min(0) Integer offset,
            @RequestParam(name = "expand_address", defaultValue = "false") Boolean expandAddress,
            @RequestParam(name = "name", required = false) String clientName,
            @RequestParam(name = "surname", required = false) String clientSurname,
            @Parameter(description = "use format 'yyyy-mm-dd'")
            @RequestParam(name = "birthday", required = false) String birthday,
            @Parameter(description = "use 'male/female'. Or check actual on /api/v1/genders")
            @RequestParam(name = "gender", required = false) String gender
    ) {
        Client client = new Client();
        client.setClientName(clientName);
        client.setClientSurname(clientSurname);
        if (birthday != null) {
            client.setBirthday(LocalDate.parse(birthday));
        }
        if (gender != null) {
            client.setGender(Gender.valueOf(gender));
        }
        return clientService.getAllByFiler(client, limit, offset, expandAddress);
    }

    @PostMapping(path = "/api/v1/clients", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> postNewClient(@RequestBody @Valid ClientNewDto clientNewDto) {
        Long id = clientService.saveNewClient(clientNewDto);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(uri).build();
    }

    @PutMapping(path = "/api/v1/clients/{id}/address", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Valid> putClientAddress(@PathVariable Long id, @RequestBody @Validated(AddressUpdateDto.put.class) AddressUpdateDto addressUpdateDto) {
        clientService.putClientAddress(id, addressUpdateDto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(path = "/api/v1/clients/{id}")
    public ResponseEntity<Valid> deleteClient(@PathVariable Long id) {
        clientService.deleteClientById(id);
        return ResponseEntity.noContent().build();
    }
}
