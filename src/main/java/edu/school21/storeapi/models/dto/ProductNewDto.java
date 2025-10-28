package edu.school21.storeapi.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductNewDto {
    @NotBlank
    private String name;

    @JsonProperty("category_id")
    private Long categoryId;

    @NotNull
    @Min(0)
    private BigDecimal price;

    @NotNull
    @JsonProperty("available_stock")
    private Integer availableStock;

    @JsonProperty("supplier_id")
    private Long supplierId;

    @Override
    public String toString() {
        return "ProductNewDto{" +
                "name='" + name + '\'' +
                ", categoryId=" + categoryId +
                ", price=" + price +
                ", availableStock=" + availableStock +
                ", supplierId=" + supplierId +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ProductNewDto that = (ProductNewDto) o;
        return Objects.equals(name, that.name) && Objects.equals(categoryId, that.categoryId)
                && (price == null ? that.price == null : price.compareTo(that.price) == 0)
                && Objects.equals(availableStock, that.availableStock) && Objects.equals(supplierId, that.supplierId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, categoryId, price, availableStock, supplierId);
    }
}
