package poly.edu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import poly.edu.entity.ConsultationCategory;

import java.util.Optional;

@Repository
public interface ConsultationCategoryRepository extends JpaRepository<ConsultationCategory, String> {

    Optional<ConsultationCategory> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, String id);
}
