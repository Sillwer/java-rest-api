package edu.school21.storeapi.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import edu.school21.storeapi.models.entity.Gender;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientDto {

    private Long id;

    @JsonProperty("client_name")
    private String clientName;

    @JsonProperty("client_surname")
    private String clientSurname;

    private LocalDate birthday;
    private Gender gender;

    @JsonProperty("registration_date")
    private LocalDateTime registrationDate;

    @JsonProperty("address_id")
    private Long addressId;
    
    private AddressDto address;

    @Override
    public String toString() {
        return "ClientDto{" +
                "id=" + id +
                ", clientName='" + clientName + '\'' +
                ", clientSurname='" + clientSurname + '\'' +
                ", birthday=" + birthday +
                ", gender=" + gender +
                ", registrationDate=" + registrationDate +
                ", addressId=" + addressId +
                ", address=" + address +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ClientDto clientDto = (ClientDto) o;
        return Objects.equals(id, clientDto.id) && Objects.equals(clientName, clientDto.clientName) && Objects.equals(clientSurname, clientDto.clientSurname) && Objects.equals(birthday, clientDto.birthday) && gender == clientDto.gender && Objects.equals(registrationDate, clientDto.registrationDate) && Objects.equals(addressId, clientDto.addressId) && Objects.equals(address, clientDto.address);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, clientName, clientSurname, birthday, gender, registrationDate, addressId, address);
    }
}
