package edu.school21.storeapi.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import edu.school21.storeapi.models.entity.Gender;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientNewDto {

    @NotBlank
    @JsonProperty("client_name")
    private String clientName;

    @NotBlank
    @JsonProperty("client_surname")
    private String clientSurname;

    @NotNull
    private LocalDate birthday;

    @NotNull
    private Gender gender;

    @NotNull
    @JsonProperty("registration_date")
    private LocalDateTime registrationDate;

    @NotNull
    @Valid
    private AddressNewDto address;

    @Override
    public String toString() {
        return "ClientNewDto{" +
                "clientName='" + clientName + '\'' +
                ", clientSurname='" + clientSurname + '\'' +
                ", birthday=" + birthday +
                ", gender=" + gender +
                ", registrationDate=" + registrationDate +
                ", address=" + address +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ClientNewDto that = (ClientNewDto) o;
        return Objects.equals(clientName, that.clientName) && Objects.equals(clientSurname, that.clientSurname) && Objects.equals(birthday, that.birthday) && gender == that.gender && Objects.equals(registrationDate, that.registrationDate) && Objects.equals(address, that.address);
    }

    @Override
    public int hashCode() {
        return Objects.hash(clientName, clientSurname, birthday, gender, registrationDate, address);
    }
}
