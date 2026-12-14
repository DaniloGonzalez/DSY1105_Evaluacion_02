package cl.duoc.mastermartini.api.repository;

import cl.duoc.mastermartini.api.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
