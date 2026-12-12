package poly.edu.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import poly.edu.entity.ConsultationPackage;

import java.util.List;

@Repository
public interface ConsultationPackageRepository extends JpaRepository<ConsultationPackage, Integer> {

    List<ConsultationPackage> findByActiveTrueOrderByIdAsc();

    List<ConsultationPackage> findByCategoryIdOrderByNameAsc(String categoryId);

    List<ConsultationPackage> findByPriceBetweenOrderByPriceAsc(double minPrice, double maxPrice);

    List<ConsultationPackage> findByNameContainingIgnoreCaseOrderByNameAsc(String keyword);

    List<ConsultationPackage> findTop6ByActiveTrueOrderByCreatedAtDesc();

    List<ConsultationPackage> findTop3ByActiveTrueOrderByIdAsc();

    List<ConsultationPackage> findTop4ByCategoryIdAndIdNotAndActiveTrue(String categoryId, Integer id);

    Page<ConsultationPackage> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<ConsultationPackage> findByCategoryId(String categoryId, Pageable pageable);

    Page<ConsultationPackage> findByActiveTrue(Pageable pageable);

    long countByActiveTrue();

    long countByCategoryId(String categoryId);

    long countByConsultantId(Integer consultantId);

    /**
     * Tìm kiếm nâng cao bằng JPQL: keyword, category, khoảng giá, trạng thái active.
     */
    @Query("""
            select p from ConsultationPackage p
            where (:keyword is null or lower(p.name) like lower(concat('%', :keyword, '%')))
              and (:categoryId is null or p.category.id = :categoryId)
              and (:minPrice is null or p.price >= :minPrice)
              and (:maxPrice is null or p.price <= :maxPrice)
              and (:active is null or p.active = :active)
            """)
    Page<ConsultationPackage> search(@Param("keyword") String keyword,
                                     @Param("categoryId") String categoryId,
                                     @Param("minPrice") Double minPrice,
                                     @Param("maxPrice") Double maxPrice,
                                     @Param("active") Boolean active,
                                     Pageable pageable);

    @Query("""
            select p from ConsultationPackage p
            where (:keyword is null or lower(p.name) like lower(concat('%', :keyword, '%')))
              and (:categoryId is null or p.category.id = :categoryId)
              and (:minPrice is null or p.price >= :minPrice)
              and (:maxPrice is null or p.price <= :maxPrice)
              and (:active is null or p.active = :active)
            order by p.name asc
            """)
    List<ConsultationPackage> searchList(@Param("keyword") String keyword,
                                         @Param("categoryId") String categoryId,
                                         @Param("minPrice") Double minPrice,
                                         @Param("maxPrice") Double maxPrice,
                                         @Param("active") Boolean active);

    /**
     * Sử dụng @NamedQuery khai báo trên entity (yêu cầu Native SQL hoặc @NamedQuery).
     */
    @Query(name = "ConsultationPackage.findMostBooked")
    List<ConsultationPackage> findMostBooked();

    List<ConsultationPackage> findByConsultantId(Integer consultantId);
}
