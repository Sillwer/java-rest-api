package edu.school21.storeapi.controllers.api;

import edu.school21.storeapi.TestContextConfiguration;
import edu.school21.storeapi.models.dto.*;
import edu.school21.storeapi.models.entity.Address;
import edu.school21.storeapi.models.entity.Product;
import edu.school21.storeapi.models.entity.ProductCategory;
import edu.school21.storeapi.models.entity.Supplier;
import edu.school21.storeapi.models.mapper.ProductCategoryMapper;
import edu.school21.storeapi.models.mapper.ProductMapper;
import edu.school21.storeapi.models.mapper.SupplierMapper;
import edu.school21.storeapi.repository.AddressRepository;
import edu.school21.storeapi.repository.ProductCategoryRepository;
import edu.school21.storeapi.repository.ProductRepository;
import edu.school21.storeapi.repository.SupplierRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.assertj.core.util.Files;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@Import(TestContextConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ProductControllerTests {
    @LocalServerPort
    private Integer port;

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ProductCategoryRepository productCategoryRepository;
    @Autowired
    private SupplierRepository supplierRepository;
    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private SupplierMapper supplierMapper;

    private final long NOT_EXISTS_ID = 9999999L;
    private final List<Product> productList = new ArrayList<>();
    private ProductCategory productCategory;
    private Address address;
    private Supplier supplier;
    @Autowired
    private ProductCategoryMapper productCategoryMapper;

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        PostgreSQLContainer<?> postgreSQLContainer = TestContextConfiguration.POSTGRESQL_CONTAINER;
        registry.add("spring.datasource.url", postgreSQLContainer::getJdbcUrl);
        registry.add("spring.datasource.user", postgreSQLContainer::getUsername);
        registry.add("spring.datasource.password", postgreSQLContainer::getPassword);

    }

    @BeforeAll
    static void beforeAll() {
        RestAssured.basePath = "/api/v1/products";
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @BeforeEach
    void beforeEach() {
        RestAssured.port = port;
        productCategory = productCategoryRepository.save(new ProductCategory(null, "laptop"));
        address = addressRepository.save(new Address(null, "USA", "Cupertino", "One Apple Park Way"));
        supplier = supplierRepository.save(new Supplier(null, "Apple Inc.", address.getId(), "+1 800-275-2273"));
        productList.clear();
        productList.add(productRepository.save(new Product(null, "Iphone GGG", productCategory.getId(), BigDecimal.valueOf(888888L),
                13, ZonedDateTime.now().withZoneSameLocal(ZoneId.of("UTC")).truncatedTo(ChronoUnit.SECONDS), supplier.getId(), null
        )));
    }

    private void insertMoreProducts() {
        productList.addAll(List.of(
                productRepository.save(new Product(null, "Iphone GGG", null, BigDecimal.valueOf(888888L),
                        13, ZonedDateTime.now().withZoneSameLocal(ZoneId.of("UTC")).truncatedTo(ChronoUnit.SECONDS), supplier.getId(), null)),
                productRepository.save(new Product(null, "Iphone R", productCategory.getId(), BigDecimal.valueOf(888888L),
                        13, ZonedDateTime.now().withZoneSameLocal(ZoneId.of("UTC")).truncatedTo(ChronoUnit.SECONDS), null, null)),
                productRepository.save(new Product(null, "Iphone R", productCategory.getId(), BigDecimal.valueOf(888888L),
                        13, ZonedDateTime.now().withZoneSameLocal(ZoneId.of("UTC")).truncatedTo(ChronoUnit.SECONDS), null, null)),
                productRepository.save(new Product(null, "Iphone GGG", null, BigDecimal.valueOf(888888L),
                        13, ZonedDateTime.now().withZoneSameLocal(ZoneId.of("UTC")).truncatedTo(ChronoUnit.SECONDS), null, null))
        ));
    }

    @AfterEach
    void afterEach() {
        productRepository.deleteAllInBatch();
        supplierRepository.deleteAllInBatch();
        productCategoryRepository.deleteAllInBatch();
        addressRepository.deleteAllInBatch();
    }

    @Nested
    class GetTests {
        @Test
        void getById() {
            Product product = productList.get(0);
            ProductDto productDto = given()
                    .pathParam("id", product.getId())
                    .when()
                    .get("/{id}")
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .extract().as(ProductDto.class);

            ProductDto expectedProductDto = productMapper.toProductDto(
                    product,
                    productCategoryMapper.toProductCategoryDto(productCategory),
                    null
            );

            Assertions.assertEquals(expectedProductDto, productDto);
        }

        @Test
        void getByIdExpandOk() {
            Product product = productList.get(0);
            ProductDto productDto = given()
                    .pathParam("id", product.getId())
                    .queryParam("expand", "true")
                    .when()
                    .get("/{id}")
                    .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .extract().as(ProductDto.class);

            ProductDto expectedproductDto = productMapper.toProductDto(
                    product,
                    productCategoryMapper.toProductCategoryDto(productCategory),
                    supplierMapper.toSupplierDto(supplier)
            );

            Assertions.assertEquals(expectedproductDto, productDto);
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
            insertMoreProducts();
            String name = productList.get(0).getName();
            List<ProductDto> productListFiltered = productList
                    .stream()
                    .filter(prod -> prod.getName().equals(name))
                    .map(prod -> {
                        ProductCategoryDto category = null;
                        if (prod.getCategoryId() != null) {
                            category = productCategoryRepository
                                    .findById(prod.getCategoryId())
                                    .map(productCategoryMapper::toProductCategoryDto)
                                    .orElse(null);
                        }
                        return productMapper.toProductDto(prod, category, null);
                    })
                    .toList();

            List<ProductDto> productDtoList = given()
                    .queryParam("name", name)
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath()
                    .getList("content", ProductDto.class);

            Assertions.assertArrayEquals(
                    productListFiltered.toArray(),
                    productDtoList.toArray()
            );
        }

        @Test
        void getFilteredByCategoryOk() {
            insertMoreProducts();
            Long categoryId = productList.get(0).getCategoryId();
            Assertions.assertNotNull(categoryId);
            ProductCategoryDto category = productCategoryRepository
                    .findById(categoryId)
                    .map(productCategoryMapper::toProductCategoryDto).orElseThrow();

            List<ProductDto> productListFiltered = productList
                    .stream()
                    .filter(prod -> categoryId.equals(prod.getCategoryId()))
                    .map(prod ->
                            productMapper.toProductDto(prod, category, null))
                    .toList();

            List<ProductDto> productDtoList = given()
                    .queryParam("category_id", categoryId)
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath()
                    .getList("content", ProductDto.class);

            Assertions.assertArrayEquals(
                    productListFiltered.toArray(),
                    productDtoList.toArray()
            );
        }

        @Test
        void getBySupplierOk() {
            insertMoreProducts();
            Long supplierId = productList.get(0).getSupplierId();
            Assertions.assertNotNull(supplierId);

            List<ProductDto> productListFiltered = productList
                    .stream()
                    .filter(prod -> supplierId.equals(prod.getSupplierId()))
                    .map(prod -> {
                        ProductCategoryDto category = null;
                        if (prod.getCategoryId() != null) {
                            category = productCategoryRepository
                                    .findById(prod.getCategoryId())
                                    .map(productCategoryMapper::toProductCategoryDto)
                                    .orElse(null);
                        }
                        return productMapper.toProductDto(prod, category, null);
                    })
                    .toList();

            List<ProductDto> productDtoList = given()
                    .queryParam("supplier_id", supplierId)
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath()
                    .getList("content", ProductDto.class);

            Assertions.assertArrayEquals(
                    productListFiltered.toArray(),
                    productDtoList.toArray()
            );
        }

        @Test
        void fetLimitedExpandOk() {
            int limit = 3;
            List<ProductDto> productListFiltered = productList
                    .stream()
                    .limit(limit)
                    .map(prod -> {
                        ProductCategoryDto category = null;
                        if (prod.getCategoryId() != null) {
                            category = productCategoryRepository
                                    .findById(prod.getCategoryId())
                                    .map(productCategoryMapper::toProductCategoryDto)
                                    .orElse(null);
                        }

                        SupplierDto supplierDto = null;
                        if (prod.getSupplierId() != null) {
                            supplierDto = supplierRepository
                                    .findById(prod.getSupplierId())
                                    .map(supplierMapper::toSupplierDto)
                                    .orElse(null);
                        }

                        return productMapper.toProductDto(prod, category, supplierDto);
                    }).toList();

            List<ProductDto> productDtoList = given()
                    .queryParam("limit", limit)
                    .queryParam("expand", "true")
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath()
                    .getList("content", ProductDto.class);

            Assertions.assertArrayEquals(
                    productListFiltered.toArray(),
                    productDtoList.toArray()
            );
        }

        @Test
        void getOffsetTooMuch() {
            List<ProductDto> productDtoList = given()
                    .queryParam("limit", 50)
                    .queryParam("offset", 99999)
                    .when()
                    .get()
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath()
                    .getList("content", ProductDto.class);
            Assertions.assertEquals(0, productDtoList.size());
        }
    }

    @Nested
    class PostTests {
        @Test
        void postOk() {
            ProductNewDto productNewDto = new ProductNewDto("Asus Vivobook", null, BigDecimal.valueOf(54321), 10, null);
            String location = given()
                    .contentType(ContentType.JSON)
                    .body(productNewDto)
                    .when()
                    .post()
                    .then()
                    .statusCode(201)
                    .extract()
                    .header("Location");

            String idStr = Path.of(location).getFileName().toString();
            ProductNewDto savedProduct = productRepository
                    .findById(Long.valueOf(idStr))
                    .map(productMapper::toProductNewDto).orElseThrow();
            Assertions.assertEquals(productNewDto, savedProduct);
        }

        @Test
        void post400() {
            ProductNewDto productNewDto = new ProductNewDto("", 1L, null, null, 1L);
            given()
                    .contentType(ContentType.JSON)
                    .body(productNewDto)
                    .when()
                    .post()
                    .then()
                    .statusCode(400);
        }
    }

    @Nested
    class PatchTest {
        @Test
        void patchAvailableStockOk() {
            Product product = productList.get(0);
            Integer oldValue = product.getAvailableStock();
            int decreaseValue = 3;
            Integer newValues = given()
                    .pathParam("id", product.getId())
                    .queryParam("value", decreaseValue)
                    .when()
                    .patch("/{id}/decrease")
                    .then()
                    .statusCode(200)
                    .extract().as(Integer.class);

            product = productRepository.findById(product.getId()).orElseThrow();
            Assertions.assertNotEquals(product.getAvailableStock(), oldValue);
            Assertions.assertEquals(product.getAvailableStock(), newValues);
        }

        @Test
        void patchAvailableStock400() {
            Product product = productList.get(0);
            int decreaseValue = -1;
            given()
                    .pathParam("id", product.getId())
                    .queryParam("value", decreaseValue)
                    .when()
                    .patch("/{id}/decrease")
                    .then()
                    .statusCode(400);
        }

        @Test
        void patchAvailableStock404() {
            given()
                    .pathParam("id", NOT_EXISTS_ID)
                    .queryParam("value", 1)
                    .when()
                    .patch("/{id}/decrease")
                    .then()
                    .statusCode(404);
        }
    }

    @Nested
    class DeleteTests {
        @Test
        void deleteOk() {
            Product product = productList.get(0);
            given()
                    .pathParam("id", product.getId())
                    .when()
                    .delete("/{id}")
                    .then()
                    .statusCode(204);
            Assertions.assertFalse(productRepository.existsById(product.getId()));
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
