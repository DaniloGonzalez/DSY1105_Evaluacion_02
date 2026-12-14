package cl.duoc.mastermartini.api.service;

import cl.duoc.mastermartini.api.dto.ProductRequest;
import cl.duoc.mastermartini.api.model.Product;
import cl.duoc.mastermartini.api.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return requireProduct(id);
    }

    public Product create(ProductRequest request) {
        Product product = new Product(
                request.name().trim(),
                request.category().trim(),
                normalizeDescription(request.description()),
                request.price(),
                request.stock()
        );
        return productRepository.save(product);
    }

    public Product update(Long id, ProductRequest request) {
        Product product = requireProduct(id);
        product.setName(request.name().trim());
        product.setCategory(request.category().trim());
        product.setDescription(normalizeDescription(request.description()));
        product.setPrice(request.price());
        product.setStock(request.stock());
        return productRepository.save(product);
    }

    public void delete(Long id) {
        Product product = requireProduct(id);
        productRepository.delete(product);
    }

    private Product requireProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe un producto con id " + id
                ));
    }

    private String normalizeDescription(String description) {
        return description == null || description.isBlank() ? null : description.trim();
    }
}
