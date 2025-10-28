package edu.school21.storeapi.controllers.api;

import edu.school21.storeapi.TestContextConfiguration;
import edu.school21.storeapi.models.dto.*;
import edu.school21.storeapi.models.entity.Address;
import edu.school21.storeapi.models.entity.Supplier;
import edu.school21.storeapi.models.mapper.AddressMapper;
import edu.school21.storeapi.models.mapper.SupplierMapper;
import edu.school21.storeapi.repository.AddressRepository;
import edu.school21.storeapi.repository.SupplierRepository;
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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static io.restassured.RestAssured.given;

@Import(TestContextConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SupplierControllerTests {
    @LocalServerPort
    private Integer port;

    @Autowired
    private SupplierRepository supplierRepository;
    @Autowired
    private AddressRepository addressRepository;
    @Autowired
    private AddressMapper addressMapper;
    @Autowired
    private SupplierMapper supplierMapper;

    private static final long NOT_EXISTS_SUPPLIER_ID = 999999L;
    private final List<Address> addressList = new ArrayList<>();
    private final List<Supplier> supplierList = new ArrayList<>();

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        PostgreSQLContainer<?> postgreSQLContainer = TestContextConfiguration.POSTGRESQL_CONTAINER;
        registry.add("spring.datasource.url", postgreSQLContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgreSQLContainer::getUsername);
        registry.add("spring.datasource.password", postgreSQLContainer::getPassword);
    }

    @BeforeAll
    static void beforeAll() {
        RestAssured.basePath = "/api/v1/suppliers";
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @BeforeEach
    void beforeEach() {
        RestAssured.port = port;

        addressList.clear();
        addressList.add(addressRepository.save(new Address(null, "USA", "Cupertino", "One Apple Park Way")));
        supplierList.clear();
        supplierList.add(supplierRepository.save(new Supplier(null, "Apple Inc.", addressList.get(0).getId(), "+1 800-275-2273")));
    }

    private void addMoreEntities() {
        addressList.add(addressRepository.save(new Address(null, "Japan", "Tokyo", "Minato")));
        supplierList.addAll(List.of(
                supplierRepository.save(new Supplier(null, "Apple Inc.", addressList.get(0).getId(), "+1 800-275-1111")),
                supplierRepository.save(new Supplier(null, "Apple Inc.", addressList.get(0).getId(), "phone_number")),
                supplierRepository.save(new Supplier(null, "Sony Corporation", addressList.get(1).getId(), "+81 3 6748 2111")),
                supplierRepository.save(new Supplier(null, "Sony Corporation", addressList.get(1).getId(), "+81 3 6748 2111"))
        ));
    }

    @AfterEach
    void afterEach() {
        supplierRepository.deleteAllInBatch();
        addressRepository.deleteAllInBatch();
    }

    @Nested
    class GetTests {
        @Test
        void getByIdOk() {
            addMoreEntities();
            Supplier supplier = supplierList.get(0);
            SupplierDto supplierDtoFound = given()
                    .pathParam("id", supplier.getId())
                    .when()
                    .get("/{id}")
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .extract().as(SupplierDto.class);

            Assertions.assertEquals(supplierMapper.toSupplierDto(supplier), supplierDtoFound);
        }

        @Test
        void getByIdExpandOk() {
            addMoreEntities();
            Supplier supplier = supplierList.get(0);
            SupplierDto supplierDtoFound = given()
                    .pathParam("id", supplier.getId())
                    .queryParam("expand_address", "true")
                    .when()
                    .get("/{id}")
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .extract().as(SupplierDto.class);

            Address address = addressRepository.findById(supplierDtoFound.getAddressId()).orElseThrow();
            Assertions.assertEquals(
                    address,
                    addressMapper.toAddress(supplierDtoFound.getAddress())
            );
            Assertions.assertEquals(supplierMapper.toSupplier(supplierDtoFound), supplier);
        }

        @Test
        void getById404() {
            addMoreEntities();
            given()
                    .pathParam("id", NOT_EXISTS_SUPPLIER_ID)
                    .when()
                    .get("/{id}")
                    .then()
                    .statusCode(404);
        }

        @Test
        void getFilteredByNameOk() {
            addMoreEntities();
            String name = supplierList.get(0).getName();
            List<SupplierDto> suppliersListByName = supplierList.stream()
                    .filter(supplier -> supplier.getName().equals(name))
                    .map(supplierMapper::toSupplierDto)
                    .sorted(Comparator.comparing(SupplierDto::getName))
                    .toList();

            List<SupplierDto> suppliersFoundList = given()
                    .queryParam("name", name)
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .extract()
                    .jsonPath()
                    .getList("content", SupplierDto.class)
                    .stream().sorted(Comparator.comparing(SupplierDto::getName)).toList();

            Assertions.assertArrayEquals(suppliersListByName.toArray(), suppliersFoundList.toArray());
        }

        @Test
        void getFilteredByNameExpandOk() {
            addMoreEntities();
            String name = supplierList.get(0).getName();
            List<SupplierDto> suppliersListByName = supplierList.stream()
                    .filter(supplier -> supplier.getName().equals(name))
                    .map(supplier -> {
                        SupplierDto supplierDto = supplierMapper.toSupplierDto(supplier);
                        if (supplierDto.getAddressId() != null) {
                            addressRepository
                                    .findById(supplierDto.getAddressId())
                                    .ifPresent(address -> supplierDto.setAddress(addressMapper.toAddressDto(address)));
                        }
                        return supplierDto;
                    })
                    .toList();

            List<SupplierDto> suppliersFoundList = given()
                    .queryParam("name", name)
                    .queryParam("expand_address", "true")
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .extract()
                    .jsonPath()
                    .getList("content", SupplierDto.class);

            Assertions.assertArrayEquals(suppliersListByName.toArray(), suppliersFoundList.toArray());
        }
    }

    @Nested
    class PostTests {
        @Test
        void postOk() {
            SupplierNewDto supplierNewDtoRequestBody = new SupplierNewDto(
                    "ASUSTeK Computer Inc.",
                    new AddressNewDto("Republic of China", "Taiwan", "Taipei"),
                    "+7 777 777 77 77"
            );

            String location = given()
                    .contentType(ContentType.JSON)
                    .body(supplierNewDtoRequestBody)
                    .when()
                    .post()
                    .then()
                    .statusCode(201)
                    .extract().header("Location");

            Long id = Long.parseLong(
                    location.substring(location.lastIndexOf("/") + 1)
            );
            Supplier supplierSaved = supplierRepository.findById(id).orElseThrow();
            Address addressSaved = addressRepository.findById(supplierSaved.getAddressId()).orElseThrow();
            Assertions.assertEquals(
                    addressMapper.toAddressNewDto(addressSaved),
                    supplierNewDtoRequestBody.getAddress());

            Assertions.assertEquals(supplierSaved.getName(), supplierNewDtoRequestBody.getName());
            Assertions.assertEquals(supplierSaved.getPhoneNumber(), supplierNewDtoRequestBody.getPhoneNumber());
        }

        @Test
        void post400() {
            SupplierNewDto supplierNewDtoRequestBody = new SupplierNewDto(
                    "",
                    new AddressNewDto("Republic of China", "Taiwan", "Taipei"),
                    "+7 777 777 77 77"
            );
            given()
                    .contentType(ContentType.JSON)
                    .body(supplierNewDtoRequestBody)
                    .when()
                    .post()
                    .then()
                    .statusCode(400);

            supplierNewDtoRequestBody = new SupplierNewDto(null,
                    new AddressNewDto("Republic of China", "Taiwan", "Taipei"),
                    "+7 777 777 77 77"
            );
            given()
                    .contentType(ContentType.JSON)
                    .body(supplierNewDtoRequestBody)
                    .when()
                    .post()
                    .then()
                    .statusCode(400);

            supplierNewDtoRequestBody = new SupplierNewDto(
                    "ASUSTeK Computer Inc.",
                    new AddressNewDto("Republic of China", null, "Taipei"),
                    "+7 777 777 77 77"
            );
            given()
                    .contentType(ContentType.JSON)
                    .body(supplierNewDtoRequestBody)
                    .when()
                    .post()
                    .then()
                    .statusCode(400);
        }
    }

    @Nested
    class PutTests {
        @Test
        void putAddressOk() {
            Supplier supplier = supplierList.get(0);
            Address actualAddress = addressRepository.findById(supplier.getAddressId()).orElseThrow();

            AddressUpdateDto addressUpdateDto = new AddressUpdateDto();
            addressUpdateDto.setCountry(actualAddress.getCountry() + "_");
            addressUpdateDto.setCity(actualAddress.getCity() + "_");
            addressUpdateDto.setStreet(actualAddress.getStreet() + "_");

            given()
                    .pathParam("id", supplier.getId())
                    .contentType(ContentType.JSON)
                    .body(addressUpdateDto)
                    .put("/{id}/address")
                    .then()
                    .statusCode(204);

            supplier = supplierRepository.findById(supplier.getId()).orElseThrow();
            actualAddress = addressRepository.findById(supplier.getAddressId()).orElseThrow();
            Assertions.assertEquals(
                    addressMapper.toAddressUpdateDto(actualAddress),
                    addressUpdateDto
            );
        }

        @Test
        void putAddress400() {
            Supplier supplier = supplierList.get(0);
            AddressUpdateDto addressUpdateDto = new AddressUpdateDto(null, "", "");

            given()
                    .pathParam("id", supplier.getId())
                    .contentType(ContentType.JSON)
                    .body(addressUpdateDto)
                    .when()
                    .put("/{id}/address")
                    .then()
                    .statusCode(400);
        }

        @Test
        void putAddress404() {
            AddressUpdateDto addressUpdateDto = new AddressUpdateDto("_", "_", "_");

            given()
                    .pathParam("id", NOT_EXISTS_SUPPLIER_ID)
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
            Supplier supplier = supplierList.get(0);

            given()
                    .pathParam("id", supplier.getId())
                    .when()
                    .delete("/{id}")
                    .then()
                    .statusCode(204);

            Assertions.assertTrue(supplierRepository.findById(supplier.getId()).isEmpty());
        }

        @Test
        void delete404() {
            given()
                    .pathParam("id", NOT_EXISTS_SUPPLIER_ID)
                    .when()
                    .delete("/{id}")
                    .then()
                    .statusCode(404);
        }
    }

//    @Nested
//    class PutTests {
//        @Test
//        void putOk() {
//            Supplier supplier = supplierList.get(0);
//            Address oldAddress = addressRepository.findById(supplier.getAddressId()).orElseThrow();
//
//            SupplierUpdateDto updateSupplierDto = supplierMapper.toSupplierUpdateDto(supplier);
//            AddressNewDto newAddressDto = new AddressNewDto("Russia", "Moscow", "Mu 4");
//            Assertions.assertNotEquals(addressMapper.toAddressNewDto(oldAddress), newAddressDto);
//            updateSupplierDto.setAddress(newAddressDto);
//
//            given()
//                    .pathParam("id", supplier.getId())
//                    .contentType(ContentType.JSON)
//                    .body(updateSupplierDto)
//                    .when()
//                    .put("/{id}")
//                    .then()
//                    .statusCode(204);
//
//            Long newAddressId = supplierRepository.findById(supplier.getId()).orElseThrow().getAddressId();
//            Address actualAddress = addressRepository.findById(newAddressId).orElseThrow();
//            Assertions.assertEquals(addressMapper.toAddressNewDto(actualAddress), newAddressDto);
//        }
//
//        @Test
//        void put400() {
//            Supplier supplier = supplierList.get(0);
//            SupplierUpdateDto updateSupplierDto = supplierMapper.toSupplierUpdateDto(supplier);
//            AddressNewDto newAddressDto = new AddressNewDto(null, null, null);
//            updateSupplierDto.setAddress(newAddressDto);
//
//            given()
//                    .pathParam("id", supplier.getId())
//                    .contentType(ContentType.JSON)
//                    .body(updateSupplierDto)
//                    .when()
//                    .put("/{id}")
//                    .then()
//                    .statusCode(400);
//        }
//    }

//    @Nested
//    class PatchTests {
//        @Test
//        void patchOk() {
//            Supplier supplier = supplierList.get(0);
//            Address address = addressRepository.findById(supplier.getAddressId()).orElseThrow();
//
//            String newName = "Sony Corporation666";
//            Assertions.assertNotEquals(newName, supplier.getName());
//            String newPhoneNumber = "+81 3 6748 2111666";
//            Assertions.assertNotEquals(newPhoneNumber, supplier.getPhoneNumber());
//            given()
//                    .pathParam("id", supplier.getId())
//                    .contentType(ContentType.JSON)
//                    .body(new SupplierNewDto(newName, null, newPhoneNumber))
//                    .when()
//                    .patch("/{id}")
//                    .then()
//                    .statusCode(204);
//            supplier = supplierRepository.findById(supplier.getId()).orElseThrow();
//            Assertions.assertEquals(newName, supplier.getName());
//            Assertions.assertEquals(newPhoneNumber, supplier.getPhoneNumber());
//
//            AddressNewDto addressNewDto = new AddressNewDto("Japan666", "Tokyo", "Minato-ku, Konan 1-7-1");
//            Assertions.assertNotEquals(addressNewDto, addressMapper.toAddressNewDto(address));
//            given()
//                    .pathParam("id", supplier.getId())
//                    .contentType(ContentType.JSON)
//                    .body(new SupplierNewDto(null, addressNewDto, null))
//                    .when()
//                    .patch("/{id}")
//                    .then()
//                    .statusCode(204);
//            supplier = supplierRepository.findById(supplier.getId()).orElseThrow();
//            address = addressRepository.findById(supplier.getAddressId()).orElseThrow();
//            Assertions.assertEquals(addressMapper.toAddressNewDto(address), addressNewDto);
//        }
//
//        @Test
//        void patch400() {
//            long supplierId = supplierList.get(0).getId();
//            given()
//                    .pathParam("id", supplierId)
//                    .contentType(ContentType.JSON)
//                    .body(new SupplierNewDto(null, new AddressNewDto("China", null, ""), null))
//                    .when()
//                    .patch("/{id}")
//                    .then()
//                    .statusCode(400);
//        }
//
//        @Test
//        void patch404() {
//            given()
//                    .pathParam("id", NOT_EXISTS_SUPPLIER_ID)
//                    .contentType(ContentType.JSON)
//                    .body(new SupplierNewDto())
//                    .when()
//                    .patch("/{id}")
//                    .then()
//                    .statusCode(404);
//        }
//    }
}
