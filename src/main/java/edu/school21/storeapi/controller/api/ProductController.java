package edu.school21.storeapi.controller.api;

import edu.school21.storeapi.models.dto.ProductDto;
import edu.school21.storeapi.models.dto.ProductNewDto;
import edu.school21.storeapi.models.entity.Product;
import edu.school21.storeapi.service.ImageService;
import edu.school21.storeapi.service.ProductService;
import lombok.AllArgsConstructor;
import org.apache.coyote.BadRequestException;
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
public class ProductController {
    private final ProductService productService;
    private final ImageService imageService;

    @GetMapping(path = "/api/v1/products/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ProductDto getProductImage(@PathVariable Long id, @RequestParam(defaultValue = "false") Boolean expand) {
        return productService.getProductById(id, expand);
    }

    @GetMapping(path = "/api/v1/products", produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<ProductDto> getProductsFiltered(
            @RequestParam(name = "limit", defaultValue = "20") @Min(1) @Max(50) Integer limit,
            @RequestParam(name = "offset", defaultValue = "0") @Min(0) Integer offset,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "category_id", required = false) Long categoryId,
            @RequestParam(name = "supplier_id", required = false) Long supplierId,
            @RequestParam(name = "expand", defaultValue = "false") Boolean expand
    ) {
        Product product = new Product();
        product.setName(name);
        product.setCategoryId(categoryId);
        product.setSupplierId(supplierId);
        return productService.getAllFiltered(product, limit, offset, expand);
    }

    @GetMapping(path = "/api/v1/products/{id}/image", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public byte[] getByProductId(@PathVariable Long id) {
        return imageService.findByProductId(id);
    }

    @PostMapping(path = "/api/v1/products", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> postProduct(@RequestBody @Valid ProductNewDto productNewDto) throws BadRequestException {
        Long id = productService.saveNewProduct(productNewDto);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(uri).build();
    }

    @PatchMapping(path = "/api/v1/products/{id}/image",
            consumes = {MediaType.APPLICATION_OCTET_STREAM_VALUE, MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_GIF_VALUE, MediaType.IMAGE_JPEG_VALUE})
    public ResponseEntity<Void> postProductImage(@PathVariable Long id, @RequestBody byte[] imbByteArray) {
        imageService.saveForProduct(id, imbByteArray);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(path = "/api/v1/products/{id}/decrease")
    public ResponseEntity<Integer> decreaseAvailableStock(@PathVariable Long id, @RequestParam(required = true) @Min(1) Integer value) {
        Integer newValue = productService.decreaseAvailableStock(id, value);
        return ResponseEntity.ok(newValue);
    }

    @DeleteMapping("/api/v1/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProductById(id);
        return ResponseEntity.noContent().build();
    }
}
