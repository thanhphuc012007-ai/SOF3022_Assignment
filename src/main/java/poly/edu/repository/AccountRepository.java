package poly.edu.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import poly.edu.entity.Account;
import poly.edu.entity.Role;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, String> {

    Optional<Account> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<Account> findByRoleOrderByUsernameAsc(Role role);

    long countByRole(Role role);

    long countByActiveTrue();

    @Query("""
            select a from Account a
            where (:keyword is null or lower(a.username) like lower(concat('%', :keyword, '%'))
                   or lower(a.fullName) like lower(concat('%', :keyword, '%'))
                   or lower(a.email) like lower(concat('%', :keyword, '%')))
              and (:role is null or a.role = :role)
            """)
    Page<Account> search(@Param("keyword") String keyword,
                         @Param("role") Role role,
                         Pageable pageable);

    @Query("""
            select a from Account a
            where (:keyword is null or lower(a.username) like lower(concat('%', :keyword, '%'))
                   or lower(a.fullName) like lower(concat('%', :keyword, '%'))
                   or lower(a.email) like lower(concat('%', :keyword, '%')))
              and (:role is null or a.role = :role)
            order by a.username asc
            """)
    List<Account> searchList(@Param("keyword") String keyword, @Param("role") Role role);
}
