package edu.school21.storeapi.controllers.api;

import edu.school21.storeapi.TestContextConfiguration;
import edu.school21.storeapi.models.dto.*;
import edu.school21.storeapi.models.entity.Address;
import edu.school21.storeapi.models.entity.Client;
import edu.school21.storeapi.models.entity.Gender;
import edu.school21.storeapi.models.mapper.AddressMapper;
import edu.school21.storeapi.models.mapper.ClientMapper;
import edu.school21.storeapi.repository.AddressRepository;
import edu.school21.storeapi.repository.ClientRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;

@Import(TestContextConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ClientControllerTests {
    @LocalServerPort
    private Integer port;

    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private AddressRepository addressRepository;
    @Autowired
    private ClientMapper clientMapper;
    @Autowired
    private AddressMapper addressMapper;

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        PostgreSQLContainer<?> postgreSQLContainer = TestContextConfiguration.POSTGRESQL_CONTAINER;
        registry.add("spring.datasource.url", postgreSQLContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgreSQLContainer::getUsername);
        registry.add("spring.datasource.password", postgreSQLContainer::getPassword);
    }

    private final long NOT_EXISTS_ID = 999999L;
    private final List<Client> clientList = new ArrayList<>();
    private Address address;

    @BeforeAll
    static void beforeAll() {
        RestAssured.basePath = "/api/v1/clients";
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @BeforeEach
    void beforeEach() {
        RestAssured.port = port;

        address = addressRepository.save(new Address(null, "_", "_", "_"));
        clientList.clear();
        clientList.add(clientRepository.save(new Client(null, "Viktor", "Topal",
                LocalDate.parse("2012-01-22"), Gender.male, LocalDateTime.parse("2025-09-18T06:30:00"), address.getId()))
        );


    }

    private void addMoreClients() {
        clientList.addAll(List.of(
                clientRepository.save(new Client(null, "Anna", "Ivanova",
                        LocalDate.parse("2010-05-10"), Gender.female, LocalDateTime.parse("2024-09-01T09:00:00"), address.getId())),
                clientRepository.save(new Client(null, "Viktor", "Ivanov",
                        LocalDate.parse("2012-01-22"), Gender.male, LocalDateTime.parse("2025-10-01T08:15:00"), address.getId())),
                clientRepository.save(new Client(null, "Alex", "Smirnov",
                        LocalDate.parse("2005-03-15"), Gender.male, LocalDateTime.parse("2023-11-11T11:11:11"), address.getId()))
        ));
    }

    @AfterEach
    void afterEach() {
        clientRepository.deleteAllInBatch();
        addressRepository.deleteAllInBatch();
    }

    @Nested
    class GetTests {
        @Test
        void getByIdOk() {
            Client client = clientList.get(0);

            ClientDto foundClientDto = given()
                    .pathParam("id", client.getId())
                    .when()
                    .get("/{id}")
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .extract().as(ClientDto.class);

            Assertions.assertEquals(clientMapper.toClientDto(client), foundClientDto);
        }

        @Test
        void getByIdExpandedOk() {
            Client client = clientList.get(0);

            ClientDto foundClientDto = given()
                    .pathParam("id", client.getId())
                    .queryParam("expand_address", "true")
                    .when()
                    .get("/{id}")
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .extract().as(ClientDto.class);

            Address address = addressRepository.findById(client.getAddressId()).orElseThrow();
            Assertions.assertEquals(
                    addressMapper.toAddressDto(address),
                    foundClientDto.getAddress()
            );
            Assertions.assertEquals(
                    client,
                    clientMapper.toClient(foundClientDto)
            );
        }

        @Test
        void getById404() {
            given()
                    .pathParam("id", NOT_EXISTS_ID)
                    .when()
                    .get("/{id}")
                    .then()
                    .statusCode(404);
        }

        @Test
        void getFilteredByNameOk() {
            addMoreClients();
            String name = clientList.get(0).getClientName();

            List<ClientDto> expected = clientList.stream()
                    .filter(c -> c.getClientName().equals(name))
                    .map(clientMapper::toClientDto)
                    .toList();

            List<ClientDto> actual = given()
                    .queryParam("name", name)
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .extract()
                    .jsonPath()
                    .getList("content", ClientDto.class);

            Assertions.assertEquals(expected, actual);
        }

        @Test
        void getFilteredBySurnameOk() {
            addMoreClients();
            String surname = clientList.get(0).getClientSurname();

            List<ClientDto> expected = clientList.stream()
                    .filter(c -> c.getClientSurname().equals(surname))
                    .map(clientMapper::toClientDto)
                    .toList();

            List<ClientDto> actual = given()
                    .queryParam("surname", surname)
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .extract()
                    .jsonPath()
                    .getList("content", ClientDto.class);

            Assertions.assertEquals(expected, actual);
        }

        @Test
        void getFilteredByGenderOk() {
            addMoreClients();
            String gender = clientList.get(0).getGender().name();

            List<ClientDto> expected = clientList.stream()
                    .filter(c -> c.getGender().name().equals(gender))
                    .map(clientMapper::toClientDto)
                    .toList();

            List<ClientDto> actual = given()
                    .queryParam("gender", gender)
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .extract()
                    .jsonPath()
                    .getList("content", ClientDto.class);

            Assertions.assertEquals(expected, actual);
        }

        @Test
        void getFilteredByBirthdayOk() {
            addMoreClients();
            LocalDate birthday = clientList.get(0).getBirthday();

            List<ClientDto> expected = clientList.stream()
                    .filter(c -> c.getBirthday().equals(birthday))
                    .map(clientMapper::toClientDto)
                    .toList();

            List<ClientDto> actual = given()
                    .queryParam("birthday", birthday.toString())
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .extract()
                    .jsonPath()
                    .getList("content", ClientDto.class);

            Assertions.assertEquals(expected, actual);
        }

        @Test
        void getFilteredByNameExpandOk() {
            addMoreClients();
            String name = clientList.get(0).getClientName();

            List<ClientDto> expected = clientList.stream()
                    .filter(c -> c.getClientName().equals(name))
                    .map(c -> {
                        ClientDto dto = clientMapper.toClientDto(c);
                        Address address = addressRepository.findById(c.getAddressId()).orElseThrow();
                        dto.setAddress(addressMapper.toAddressDto(address));
                        return dto;
                    })
                    .toList();

            List<ClientDto> actual = given()
                    .queryParam("name", name)
                    .queryParam("expand_address", "true")
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .extract()
                    .jsonPath()
                    .getList("content", ClientDto.class);

            Assertions.assertEquals(expected, actual);
        }
    }

    @Nested
    class PostTests {
        @Test
        void postOk() {
            ClientNewDto clientNewDto = new ClientNewDto(
                    "Games", "Bond", LocalDate.parse("2000-01-20"),
                    Gender.male, LocalDateTime.parse("2000-01-20T00:00:00"),
                    new AddressNewDto("USA", "Mayumi", "007 street")
            );
            String location = given()
                    .contentType(ContentType.JSON)
                    .body(clientNewDto)
                    .when()
                    .post()
                    .then()
                    .statusCode(201)
                    .extract().header("Location");

            String idStr = Path.of(location).getFileName().toString();
            Client actualClient = clientRepository.findById(Long.parseLong(idStr)).orElseThrow();
            Address actualAddress = addressRepository.findById(actualClient.getAddressId()).orElseThrow();
            Assertions.assertEquals(
                    addressMapper.toAddressNewDto(actualAddress),
                    clientNewDto.getAddress()
            );

            clientNewDto.setAddress(null);
            actualClient.setAddressId(null);
            Assertions.assertEquals(
                    clientMapper.toClientNewDto(actualClient),
                    clientNewDto
            );
        }

        @Test
        void post400() {
            ClientNewDto clientNewDto = new ClientNewDto(
                    "", "Bond", LocalDate.parse("2000-01-20"),
                    Gender.male, LocalDateTime.parse("2000-01-20T00:00:00"),
                    new AddressNewDto("USA", "Mayumi", "007 street")
            );
            given()
                    .contentType(ContentType.JSON)
                    .body(clientNewDto)
                    .when()
                    .post()
                    .then()
                    .statusCode(400);


            clientNewDto = new ClientNewDto(
                    "James", "Bond", LocalDate.parse("2000-01-20"),
                    Gender.male, LocalDateTime.parse("2000-01-20T00:00:00"),
                    new AddressNewDto("", null, "007 street")
            );
            given()
                    .contentType(ContentType.JSON)
                    .body(clientNewDto)
                    .when()
                    .post()
                    .then()
                    .statusCode(400);


            clientNewDto = new ClientNewDto(
                    "James", "Bond", null,
                    Gender.male, LocalDateTime.parse("2000-01-20T00:00:00"),
                    new AddressNewDto("USA", "Mayumi", "007 street")
            );
            given()
                    .contentType(ContentType.JSON)
                    .body(clientNewDto)
                    .when()
                    .post()
                    .then()
                    .statusCode(400);
        }
    }

    @Nested
    class PutTests {
        @Test
        void putOk() {
            Client client = clientList.get(0);
            AddressUpdateDto addressUpdateDto = new AddressUpdateDto("Country for put", "City for put", "Street gor put");
            given()
                    .pathParam("id", client.getId())
                    .contentType(ContentType.JSON)
                    .body(addressUpdateDto)
                    .when()
                    .put("/{id}/address")
                    .then()
                    .statusCode(204);

            client = clientRepository.findById(client.getId()).orElseThrow();
            Address actualAddress = addressRepository.findById(client.getAddressId()).orElseThrow();
            Assertions.assertEquals(
                    addressMapper.toAddressUpdateDto(actualAddress),
                    addressUpdateDto
            );
        }

        @Test
        void put400() {
            Client client = clientList.get(0);
            AddressUpdateDto addressUpdateDto = new AddressUpdateDto(null, "", "Street gor put");
            given()
                    .pathParam("id", client.getId())
                    .contentType(ContentType.JSON)
                    .body(addressUpdateDto)
                    .when()
                    .put("/{id}/address")
                    .then()
                    .statusCode(400);
        }

        @Test
        void put404() {
            AddressUpdateDto addressUpdateDto = new AddressUpdateDto("_", "_", "_");
            given()
                    .pathParam("id", NOT_EXISTS_ID)
                    .contentType(ContentType.JSON)
                    .body(addressUpdateDto)
                    .when()
                    .put("/{id}/address")
                    .then()
                    .statusCode(404);
        }
    }

    @Nested
    class DeleteTests {
        @Test
        void deleteOk() {
            Client client = clientList.get(0);
            given()
                    .pathParam("id", client.getId())
                    .when()
                    .delete("/{id}")
                    .then()
                    .statusCode(204);

            Assertions.assertTrue(
                    clientRepository
                            .findById(client.getId())
                            .isEmpty()
            );
        }

        @Test
        void delete404() {
            given()
                    .pathParam("id", NOT_EXISTS_ID)
                    .when()
                    .delete("/{id}")
                    .then()
                    .statusCode(404);
        }
    }
}
