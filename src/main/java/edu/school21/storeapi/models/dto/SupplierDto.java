package edu.school21.storeapi.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SupplierDto {
    private Long id;
    private String name;
    @JsonProperty("address_id")
    private Long addressId;
    private AddressDto address;
    @JsonProperty("phone_number")
    private String phoneNumber;

    @Override
    public String toString() {
        return "SupplierDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", addressId=" + addressId +
                ", address=" + address +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SupplierDto that = (SupplierDto) o;
        return Objects.equals(id, that.id) && Objects.equals(name, that.name) && Objects.equals(addressId, that.addressId) && Objects.equals(address, that.address) && Objects.equals(phoneNumber, that.phoneNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, addressId, address, phoneNumber);
    }
}
