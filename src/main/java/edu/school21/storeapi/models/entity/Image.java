package edu.school21.storeapi.models.entity;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "images")
public class Image {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    private UUID id;
    
    @Lob
    @Type(type = "org.hibernate.type.BinaryType")
    private byte[] image;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Image image = (Image) o;
        return Objects.equals(id, image.id) && Objects.deepEquals(this.image, image.image);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, Arrays.hashCode(image));
    }

    @Override
    public String toString() {
        return "Images{" +
                "id=" + id +
                ", image=" + image.toString().substring(0, 10) +
                '}';
    }
}
