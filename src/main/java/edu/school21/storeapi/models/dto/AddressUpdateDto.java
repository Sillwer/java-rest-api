package edu.school21.storeapi.models.dto;

import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddressUpdateDto {

    public interface put {
    }
    
    @NotBlank(groups = {put.class})
    private String country;
    @NotBlank(groups = {put.class})
    private String city;
    @NotBlank(groups = {put.class})
    private String street;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        AddressUpdateDto that = (AddressUpdateDto) o;
        return Objects.equals(country, that.country) && Objects.equals(city, that.city)
                && Objects.equals(street, that.street);
    }

    @Override
    public int hashCode() {
        return Objects.hash(country, city, street);
    }

    @Override
    public String toString() {
        return "Address{" +
                ", country='" + country + '\'' +
                ", city='" + city + '\'' +
                ", street='" + street + '\'' +
                '}';
    }
}
