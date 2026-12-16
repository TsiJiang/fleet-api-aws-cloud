package net.skillspire.fleet;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data creates the class that implements this interface at startup and makes it a bean.
// JpaRepository<VehicleEntity, String>: the entity it stores, and the type of its @Id.
// It brings save(), findById(), findAll(), count() and more.
public interface VehicleRepository extends JpaRepository<VehicleEntity, String> {

    // TODO 5a done (if ahead). A method-name query, as in the Week 8 JPA lesson:
    // Spring Data reads "findByBrand" and runs SELECT ... WHERE brand = ?
    List<VehicleEntity> findByBrand(String brand);
}
