package edu.school21.storeapi.models.entity;

import javax.persistence.*;

import com.vladmihalcea.hibernate.type.basic.PostgreSQLEnumType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "clients")
@TypeDef(name = "pgsql_enum", typeClass = PostgreSQLEnumType.class)
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String clientName;
    private String clientSurname;
    private LocalDate birthday;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "gender")
    @Type(type = "pgsql_enum")
    private Gender gender;

    private LocalDateTime registrationDate;
    private Long addressId;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Client client = (Client) o;
        return Objects.equals(id, client.id) && Objects.equals(clientName, client.clientName)
                && Objects.equals(clientSurname, client.clientSurname) && Objects.equals(birthday, client.birthday)
                && Objects.equals(gender, client.gender) && Objects.equals(registrationDate, client.registrationDate)
                && Objects.equals(addressId, client.addressId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, clientName, clientSurname, birthday, gender, registrationDate, addressId);
    }

    @Override
    public String toString() {
        return "Client{" +
                "id=" + id +
                ", client_name='" + clientName + '\'' +
                ", client_surname='" + clientSurname + '\'' +
                ", birthday=" + birthday +
                ", gender=" + gender +
                ", registration_date=" + registrationDate +
                ", address_id=" + addressId +
                '}';
    }
}
