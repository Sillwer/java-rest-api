package edu.school21.storeapi.models.entity;

import javax.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private Long categoryId;
    private BigDecimal price;
    private Integer availableStock; // число закупленных экземпляров товара
    private ZonedDateTime lastUpdateDate; // число последней закупки
    private Long supplierId;
    private UUID imageId;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id) && Objects.equals(name, product.name)
                && Objects.equals(categoryId, product.categoryId)
                && (price == null ? product.price == null : price.compareTo(product.price) == 0)
                && Objects.equals(availableStock, product.availableStock)
                && Objects.equals(lastUpdateDate, product.lastUpdateDate)
                && Objects.equals(supplierId, product.supplierId) && Objects.equals(imageId, product.imageId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, categoryId, price, availableStock, lastUpdateDate, supplierId, imageId);
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category_id=" + categoryId +
                ", price=" + price +
                ", available_stock=" + availableStock +
                ", last_update_date=" + lastUpdateDate +
                ", supplier_id=" + supplierId +
                ", image_id=" + imageId +
                '}';
    }
}
