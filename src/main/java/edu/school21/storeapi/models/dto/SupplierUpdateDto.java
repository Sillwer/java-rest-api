package edu.school21.storeapi.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Objects;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class SupplierUpdateDto {

    public interface put {
    }

    @NotBlank(groups = put.class)
    private String name;

    @NotNull(groups = put.class)
    @Valid
    private AddressNewDto address;

    @JsonProperty("phone_number")
    @NotBlank(groups = put.class)
    private String phoneNumber;

    @Override
    public String toString() {
        return "SupplierNewDto{" +
                "name='" + name + '\'' +
                ", address=" + address +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SupplierUpdateDto that = (SupplierUpdateDto) o;
        return Objects.equals(name, that.name) && Objects.equals(address, that.address) && Objects.equals(phoneNumber, that.phoneNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, address, phoneNumber);
    }
}
