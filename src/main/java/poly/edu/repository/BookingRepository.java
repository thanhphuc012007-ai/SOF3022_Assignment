package poly.edu.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import poly.edu.entity.Booking;
import poly.edu.entity.BookingStatus;
import poly.edu.model.StatusCountView;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findAllByOrderByCreatedAtDesc();

    List<Booking> findByAccountUsernameOrderByCreatedAtDesc(String username);

    Page<Booking> findByAccountUsernameOrderByCreatedAtDesc(String username, Pageable pageable);

    long countByStatus(BookingStatus status);

    long countByAccountUsername(String username);

    @Query("""
            select distinct b from Booking b
            join b.details d
            where d.consultant.accountUsername = :username
            order by b.createdAt desc
            """)
    List<Booking> findByConsultantUsername(@Param("username") String username);

    @Query("""
            select b from Booking b
            where (:status is null or b.status = :status)
              and (:fromDate is null or b.bookingDate >= :fromDate)
              and (:toDate is null or b.bookingDate <= :toDate)
              and (:keyword is null or lower(b.account.username) like lower(concat('%', :keyword, '%'))
                   or lower(b.fullName) like lower(concat('%', :keyword, '%')))
              and (:consultantId is null or exists (
                    select 1 from BookingDetail d where d.booking = b and d.consultant.id = :consultantId))
            """)
    Page<Booking> search(@Param("status") BookingStatus status,
                         @Param("fromDate") LocalDate fromDate,
                         @Param("toDate") LocalDate toDate,
                         @Param("keyword") String keyword,
                         @Param("consultantId") Integer consultantId,
                         Pageable pageable);

    @Query("""
            select coalesce(sum(d.price), 0) from BookingDetail d
            where d.booking.status <> :cancelled
            """)
    Double totalRevenue(@Param("cancelled") BookingStatus cancelled);

    @Query("""
            select distinct b from Booking b
            where b.account.username = :username and b.status <> :cancelled
            order by b.createdAt desc
            """)
    List<Booking> findActiveByUsername(@Param("username") String username,
                                       @Param("cancelled") BookingStatus cancelled);

    /**
     * Thống kê số lượng booking theo trạng thái bằng Native SQL (yêu cầu truy vấn nâng cao).
     * Câu lệnh dùng được cho cả H2 (MODE=MSSQLServer) và SQL Server.
     */
    @Query(value = """
            select b.status as status, count(*) as total
            from bookings b
            group by b.status
            order by count(*) desc
            """, nativeQuery = true)
    List<StatusCountView> countByStatusNative();
}
