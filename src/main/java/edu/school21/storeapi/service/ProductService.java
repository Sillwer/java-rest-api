package edu.school21.storeapi.service;

import edu.school21.storeapi.models.dto.ProductCategoryDto;
import edu.school21.storeapi.models.dto.ProductDto;
import edu.school21.storeapi.models.dto.ProductNewDto;
import edu.school21.storeapi.models.dto.SupplierDto;
import edu.school21.storeapi.models.entity.Product;
import edu.school21.storeapi.models.mapper.ProductCategoryMapper;
import edu.school21.storeapi.models.mapper.ProductMapper;
import edu.school21.storeapi.models.mapper.SupplierMapper;
import edu.school21.storeapi.repository.ProductCategoryRepository;
import edu.school21.storeapi.repository.ProductRepository;
import edu.school21.storeapi.repository.SupplierRepository;
import lombok.AllArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProductMapper productMapper;
    private final ProductCategoryMapper productCategoryMapper;
    private final SupplierMapper supplierMapper;

    public ProductDto getProductById(Long productId, Boolean expand) {
        Product product = productRepository
                .findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Not found product with id = " + productId + "."));

        ProductCategoryDto productCategoryDto = null;
        if (product.getCategoryId() != null) {
            productCategoryDto = productCategoryRepository
                    .findById(product.getCategoryId())
                    .map(productCategoryMapper::toProductCategoryDto)
                    .orElse(null);
        }

        SupplierDto supplierDto = null;
        if (expand && product.getSupplierId() != null) {
            supplierDto = supplierRepository
                    .findById(product.getSupplierId())
                    .map(supplierMapper::toSupplierDto)
                    .orElse(null);

        }

        return productMapper.toProductDto(product, productCategoryDto, supplierDto);
    }

    public Page<ProductDto> getAllFiltered(Product product, int limit, int offset, boolean expand) {
        return productRepository
                .findAll(Example.of(product), PageRequest.of(offset, limit))
                .map(prod -> {
                    ProductCategoryDto productCategoryDto = null;
                    if (prod.getCategoryId() != null) {
                        productCategoryDto = productCategoryRepository
                                .findById(prod.getCategoryId())
                                .map(productCategoryMapper::toProductCategoryDto)
                                .orElse(null);
                    }

                    SupplierDto supplierDto = null;
                    if (expand && prod.getSupplierId() != null) {
                        supplierDto = supplierRepository
                                .findById(prod.getSupplierId())
                                .map(supplierMapper::toSupplierDto)
                                .orElse(null);
                    }

                    return productMapper.toProductDto(prod, productCategoryDto, supplierDto);
                });
    }

    public Long saveNewProduct(ProductNewDto productNewDto) throws BadRequestException {
        Product product = productMapper.toProduct(productNewDto);

        List<String> errors = new ArrayList<>();
        if (product.getCategoryId() != null && !productCategoryRepository.existsById(product.getCategoryId())) {
            errors.add("Not found product category with id = " + product.getCategoryId() + ".");
        }
        if (product.getSupplierId() != null && !supplierRepository.existsById(product.getSupplierId())) {
            errors.add("Not found supplier with id = " + product.getSupplierId() + ".");
        }
        if (!errors.isEmpty()) {
            throw new BadRequestException(errors.toString());
        }

        product.setLastUpdateDate(ZonedDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        product = productRepository.save(product);
        return product.getId();
    }

    @Transactional
    public int decreaseAvailableStock(Long productId, Integer value) {
        Product product = productRepository
                .findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Not found product with id = " + productId + "."));

        int newValue = product.getAvailableStock() - value;
        product.setAvailableStock(newValue);
        return newValue;
    }

    public void deleteProductById(Long id) {
        if (!productRepository.existsById(id)) {
            throw new EntityNotFoundException("Not found product with id = " + id + ".");
        } else {
            productRepository.deleteById(id);
        }
    }
}
