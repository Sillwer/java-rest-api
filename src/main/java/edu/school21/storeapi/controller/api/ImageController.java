package edu.school21.storeapi.controller.api;

import edu.school21.storeapi.service.ImageService;

import java.net.URI;
import java.util.UUID;

import javax.validation.Valid;

import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
public class ImageController {
    final private ImageService imageService;

    @GetMapping(value = "/api/v1/images/{uuid}", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public byte[] getByImageUUID(@PathVariable UUID uuid) {
        return imageService.findByUUID(uuid);
    }

    @PutMapping(value = "/api/v1/images/{uuid}",
            consumes = {MediaType.APPLICATION_OCTET_STREAM_VALUE, MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_GIF_VALUE, MediaType.IMAGE_JPEG_VALUE})
    public ResponseEntity<Void> putImage(@PathVariable UUID uuid, @RequestBody byte[] imgByteArray) {
        imageService.putImage(uuid, imgByteArray);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/api/v1/images/{uuid}")
    public ResponseEntity<Valid> deleteImage(@PathVariable UUID uuid) {
        imageService.deleteImage(uuid);
        return ResponseEntity.noContent().build();
    }
}
