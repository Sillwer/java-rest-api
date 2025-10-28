package edu.school21.storeapi.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto {
    private Long id;
    private String name;

    @JsonProperty("product_category")
    private ProductCategoryDto productCategory;

    private BigDecimal price;

    @JsonProperty("available_stock")
    private Integer availableStock;

    @JsonProperty("last_update_date")
    private ZonedDateTime lastUpdateDate;

    @JsonProperty("supplier_id")
    private Long supplierId;

    private SupplierDto supplier;

    @Override
    public String toString() {
        return "ProductDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", productCategory=" + productCategory +
                ", price=" + price +
                ", availableStock=" + availableStock +
                ", lastUpdateDate=" + lastUpdateDate +
                ", supplierId=" + supplierId +
                ", supplier=" + supplier +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ProductDto that = (ProductDto) o;
        return Objects.equals(id, that.id) && Objects.equals(name, that.name) && Objects.equals(productCategory, that.productCategory)
                && (price == null ? that.price == null : price.compareTo(that.price) == 0) && Objects.equals(availableStock, that.availableStock)
                && (lastUpdateDate == null ? that.lastUpdateDate == null : lastUpdateDate.compareTo(that.lastUpdateDate) == 0) && Objects.equals(supplierId, that.supplierId) && Objects.equals(supplier, that.supplier);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, productCategory, price, availableStock, lastUpdateDate, supplierId, supplier);
    }
}
