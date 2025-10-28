package edu.school21.storeapi.controllers.api;

import edu.school21.storeapi.TestContextConfiguration;
import edu.school21.storeapi.models.dto.AddressNewDto;
import edu.school21.storeapi.models.dto.AddressUpdateDto;
import edu.school21.storeapi.models.entity.Address;
import edu.school21.storeapi.repository.AddressRepository;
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
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.Matchers.emptyOrNullString;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestContextConfiguration.class)
class AddressControllerTests {
    @LocalServerPort
    private Integer port;

    @Autowired
    private AddressRepository addressRepository;

    private static final long NOT_EXISTS_ID = 999999L;
    private List<Address> addressList = new ArrayList<>();

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        PostgreSQLContainer<?> postgreSQLContainer = TestContextConfiguration.POSTGRESQL_CONTAINER;
        registry.add("spring.datasource.url", postgreSQLContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgreSQLContainer::getUsername);
        registry.add("spring.datasource.password", postgreSQLContainer::getPassword);
    }

    @BeforeAll
    static void beforeAll() {
        RestAssured.basePath = "/api/v1/addresses";
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
//        RestAssured.filters(new RequestLoggingFilter(), new ResponseLoggingFilter());
    }


    @BeforeEach
    void beforeEach() {
        RestAssured.port = port;
        addressRepository.deleteAllInBatch();
        addressList.clear();
        addressList.add(addressRepository.save(new Address(null, "Россия", "Москва", "Тверская ул.")));
    }

    private void insertMoreAddresses() {
        addressList.addAll(List.of(
                addressRepository.save(new Address(null, "Россия", "Москва", "Ленинградский пр-т")),
                addressRepository.save(new Address(null, "Россия", "Санкт-Петербург", "Невский пр-т")),
                addressRepository.save(new Address(null, "Казахстан", "Астана", "пр-т Республики"))
        ));
    }

    @AfterEach
    void afterEach() {
        addressRepository.deleteAllInBatch();
    }

    @Nested
    class GetTests {
        @Test
        void getAllAddressesOk() {
            insertMoreAddresses();
            given()
                    .queryParam("limit", addressList.size() + 1)
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("content.size()", is(addressList.size()));
        }

        @Test
        void getFilteredByCountryOk() {
            insertMoreAddresses();
            String countryName = addressList.get(0).getCountry();
            int russiaAddressesCount = (int) addressList.stream().filter(address -> address.getCountry().equals(countryName)).count();
            given()
                    .queryParam("country", countryName)
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("content.size()", equalTo(russiaAddressesCount));
        }

        @Test
        void getFilteredByCountryAndCityOk() {
            insertMoreAddresses();
            String countryName = addressList.get(0).getCountry();
            String cityName = addressList.get(0).getCity();
            int addressesCount = (int) addressList.stream()
                    .filter(address -> address.getCountry().equals(countryName) && address.getCity().equals(cityName)).count();

            given()
                    .queryParam("country", countryName)
                    .queryParam("city", cityName)
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("content.size()", equalTo(addressesCount));
        }

        @Test
        void getByWrongCityOk() {
            insertMoreAddresses();
            given()
                    .queryParam("city", "xyz")
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("content.size()", is(0));
        }

        @Test
        void getByIdOk() {
            Address address = addressList.get(0);

            given()
                    .pathParam("id", address.getId())
                    .when()
                    .get("/{id}")
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("country", equalTo(address.getCountry()))
                    .body("city", equalTo(address.getCity()))
                    .body("street", equalTo(address.getStreet()));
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
    }

    @Nested
    class PostTests {
        @Test
        void postOk() {
            AddressNewDto addressNewDto = new AddressNewDto("Россия", "Москва", "Хромова, 10");

            String location = given()
                    .contentType(ContentType.JSON)
                    .body(addressNewDto)
                    .when()
                    .post()
                    .then()
                    .statusCode(201)
                    .header("Location", not(emptyOrNullString()))
                    .extract().header("Location");

            given()
                    .basePath("")
                    .when()
                    .get(location)
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("country", equalTo(addressNewDto.getCountry()))
                    .body("city", equalTo(addressNewDto.getCity()))
                    .body("street", equalTo(addressNewDto.getStreet()));
        }


        @Test
        void post400() {
            given()
                    .contentType(ContentType.JSON)
                    .body(new AddressNewDto(null, "", ""))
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
            Address address = addressList.get(0);
            AddressUpdateDto addressUpdateDto = new AddressUpdateDto("xxx", "yyy", "zzz");

            given()
                    .contentType(ContentType.JSON)
                    .body(addressUpdateDto)
                    .pathParam("id", address.getId())
                    .when()
                    .put("/{id}")
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("country", equalTo(addressUpdateDto.getCountry()))
                    .body("city", equalTo(addressUpdateDto.getCity()))
                    .body("street", equalTo(addressUpdateDto.getStreet()));

        }

        @Test
        void put404() {
            given()
                    .contentType(ContentType.JSON)
                    .body(new AddressUpdateDto("_", "_", "_"))
                    .pathParam("id", NOT_EXISTS_ID)
                    .when()
                    .put("/{id}")
                    .then()
                    .statusCode(404);
        }

        @Test
        void put400() {
            Address address = addressList.get(0);
            given()
                    .contentType(ContentType.JSON)
                    .body(new AddressUpdateDto("city", "", null))
                    .pathParam("id", address.getId())
                    .when()
                    .put("/{id}")
                    .then()
                    .statusCode(400);
        }
    }

    @Nested
    class DeleteTests {
        @Test
        void deleteOk() {
            Address address = addressList.get(0);
            given()
                    .pathParam("id", address.getId())
                    .when()
                    .delete("/{id}")
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON);

            given()
                    .pathParam("id", address.getId())
                    .when()
                    .get("/{id}")
                    .then()
                    .statusCode(404);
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
