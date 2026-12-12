package poly.edu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import poly.edu.entity.Consultant;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConsultantRepository extends JpaRepository<Consultant, Integer> {

    List<Consultant> findByActiveTrueOrderByFullNameAsc();

    List<Consultant> findBySpecialtyContainingIgnoreCaseOrderByFullNameAsc(String specialty);

    Optional<Consultant> findByAccountUsernameIgnoreCase(String accountUsername);

    Optional<Consultant> findByEmailIgnoreCase(String email);

    long countByActiveTrue();
}
