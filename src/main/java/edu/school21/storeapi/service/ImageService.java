package edu.school21.storeapi.service;

import edu.school21.storeapi.models.entity.Image;
import edu.school21.storeapi.models.entity.Product;
import edu.school21.storeapi.repository.ImageRepository;
import edu.school21.storeapi.repository.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import java.util.UUID;

@Service
@AllArgsConstructor
public class ImageService {
    final private ImageRepository imageRepository;
    final private ProductRepository productRepository;

    public byte[] findByUUID(UUID uuid) {
        Image image = imageRepository.findById(uuid).orElseThrow(() -> new EntityNotFoundException("Not found image with uuid = " + uuid + "."));
        return image.getImage();
    }

    public byte[] findByProductId(Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new EntityNotFoundException("Not found product with id = " + productId + "."));
        if (product.getImageId() == null) {
            throw new EntityNotFoundException("Product with id = " + productId + " has no images.");
        }
        Image image = imageRepository
                .findById(product.getImageId())
                .orElseThrow(() -> new EntityNotFoundException("Not found image with id = " + product + " (image Image associated with the product id = " + productId + ")."));
        return image.getImage();
    }

    @Transactional
    public void saveForProduct(Long productId, byte[] imgByteArray) {
        Product product = productRepository
                .findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Not found product with id = " + productId + "."));

        UUID prevImageUUID = product.getImageId();
        Image image = imageRepository.save(new Image(null, imgByteArray));
        product.setImageId(image.getId());
        productRepository.save(product);
        if (prevImageUUID != null) {
            imageRepository.deleteById(prevImageUUID);
        }
    }

    public void putImage(UUID uuid, byte[] imgByteArray) {
        imageRepository.save(new Image(uuid, imgByteArray));
    }

    @Transactional
    public void deleteImage(UUID uuid) {
        productRepository
                .findOneByImageId(uuid)
                .ifPresent(product -> {
                    product.setImageId(null);
                    productRepository.save(product);
                });
        imageRepository.deleteById(uuid);
    }
}
