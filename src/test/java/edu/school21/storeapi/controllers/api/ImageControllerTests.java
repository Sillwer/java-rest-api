package edu.school21.storeapi.controllers.api;

import edu.school21.storeapi.TestContextConfiguration;
import edu.school21.storeapi.models.entity.Address;
import edu.school21.storeapi.models.entity.Image;
import edu.school21.storeapi.models.entity.Product;
import edu.school21.storeapi.models.entity.Supplier;
import edu.school21.storeapi.repository.AddressRepository;
import edu.school21.storeapi.repository.ImageRepository;
import edu.school21.storeapi.repository.ProductRepository;
import edu.school21.storeapi.repository.SupplierRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static io.restassured.RestAssured.given;

@Import(TestContextConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ImageControllerTests {
    @LocalServerPort
    private Integer port;

    @Autowired
    private ImageRepository imageRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private SupplierRepository supplierRepository;
    @Autowired
    private AddressRepository addressRepository;

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        PostgreSQLContainer<?> postgreSQLContainer = TestContextConfiguration.POSTGRESQL_CONTAINER;
        registry.add("spring.datasource.url", postgreSQLContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgreSQLContainer::getUsername);
        registry.add("spring.datasource.password", postgreSQLContainer::getPassword);
    }

    private static final String NOT_EXISTS_UUID = "00000000-0000-0000-0000-000000000000";
    private Product productRed;
    private Product productYellow;
    private static byte[] imgRedByteArray;
    private static byte[] imgYellowByteArray;
    private Image imageRed;
    private Image imageYellow;


    @BeforeAll
    static void beforeAll() throws IOException {
        RestAssured.basePath = "/api/v1/images";
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        imgRedByteArray = new ClassPathResource("img/red2x2.bmp").getInputStream().readAllBytes();
        imgYellowByteArray = new ClassPathResource("img/yellow2x2.bmp").getInputStream().readAllBytes();
    }

    @BeforeEach
    void beforeEach() {
        RestAssured.port = port;

        Address address = addressRepository.save(new Address(null, "China", "Gonkong", "Dj chan street"));
        Supplier supplier = supplierRepository.save(new Supplier(null, "China & Co", address.getId(), "8 888 888 88 88"));

        imageRed = imageRepository.save(new Image(null, imgRedByteArray));
        imageYellow = imageRepository.save(new Image(null, imgYellowByteArray));
        productRed = productRepository.save(new Product(null, "ASUS Vivobook", null, new BigDecimal(999), 50, ZonedDateTime.now().truncatedTo(ChronoUnit.SECONDS), supplier.getId(), imageRed.getId()));
        productYellow = productRepository.save(new Product(null, "Lenovo notebook", null, new BigDecimal(888), 20, ZonedDateTime.now().truncatedTo(ChronoUnit.SECONDS), supplier.getId(), imageYellow.getId()));
    }

    @AfterEach
    void afterEach() {
        productRepository.deleteAllInBatch();
        supplierRepository.deleteAllInBatch();
        imageRepository.deleteAllInBatch();
        addressRepository.deleteAllInBatch();
    }

    @Nested
    class GetTests {
        @Test
        void getByUUIDOk() {
            byte[] img = given()
                    .pathParam("uuid", imageRed.getId())
                    .when()
                    .get("/{uuid}")
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.BINARY)
                    .extract().asByteArray();

            Assertions.assertArrayEquals(img, imageRed.getImage());
        }

        @Test
        void getByUUID404() {
            given()
                    .pathParam("uuid", NOT_EXISTS_UUID)
                    .when()
                    .get("/{uuid}")
                    .then()
                    .statusCode(404);
        }

        @Test
        void getByProductIdOk() {
            byte[] foundImgByteArray = given()
                    .basePath("")
                    .pathParam("productId", productYellow.getId())
                    .when()
                    .get("/api/v1/products/{productId}/image")
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.BINARY)
                    .extract().asByteArray();

            Assertions.assertArrayEquals(foundImgByteArray, imageYellow.getImage());
        }

        @Test
        void getByProductId404() {
            given()
                    .pathParam("productId", 999)
                    .when()
                    .get("/api/v1/products/{productId}/image")
                    .then()
                    .statusCode(404);
        }
    }

    @Test
    void putForProductOk() {
        productRed.setImageId(null);
        Product product = productRepository.save(productRed);

        given()
                .basePath("")
                .contentType(ContentType.BINARY)
                .body(imgRedByteArray)
                .pathParam("productId", product.getId())
                .when()
                .patch("/api/v1/products/{productId}/image")
                .then()
                .statusCode(204)
                .extract().header("Location");

        product = productRepository.findById(product.getId()).orElseThrow();
        Image imageSaved = imageRepository.findById(product.getImageId()).orElseThrow();
        Assertions.assertArrayEquals(imgRedByteArray, imageSaved.getImage());
    }

    @Test
    void putOk() {
        given()
                .body(imgRedByteArray)
                .pathParam("uuid", imageYellow.getId())
                .when()
                .put("/{uuid}")
                .then()
                .statusCode(204);
        Image updatedYellowImage = imageRepository.findById(imageYellow.getId()).orElseThrow();
        Assertions.assertArrayEquals(updatedYellowImage.getImage(), imgRedByteArray);
    }

    @Test
    void deleteOk() {
        given()
                .pathParam("uuid", imageRed.getId())
                .when()
                .delete("/{uuid}")
                .then()
                .statusCode(204);
        Assertions.assertTrue(
                imageRepository.findById(imageRed.getId()).isEmpty()
        );
    }
}
