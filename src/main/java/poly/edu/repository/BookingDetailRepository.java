package poly.edu.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import poly.edu.entity.BookingDetail;
import poly.edu.entity.BookingStatus;
import poly.edu.entity.ConsultationPackage;
import poly.edu.model.CategoryRevenueView;
import poly.edu.model.ConsultantReportView;
import poly.edu.model.CustomerReportView;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingDetailRepository extends JpaRepository<BookingDetail, Long> {

    List<BookingDetail> findByBookingIdOrderByPreferredDateAscPreferredTimeAsc(Long bookingId);

    List<BookingDetail> findByConsultantIdOrderByPreferredDateAscPreferredTimeAsc(Integer consultantId);

    List<BookingDetail> findByPkgId(Integer packageId);

    List<BookingDetail> findByPaid(boolean paid);

    List<BookingDetail> findByPreferredDate(LocalDate preferredDate);

    long countByPkgId(Integer packageId);

    long countByConsultantId(Integer consultantId);

    long countByPaidTrue();

    @Query("""
            select d from BookingDetail d
            where d.consultant.accountUsername = :username
            order by d.preferredDate asc, d.preferredTime asc
            """)
    List<BookingDetail> findScheduleForConsultant(@Param("username") String username);

    @Query("""
            select distinct d.pkg from BookingDetail d
            where d.booking.account.username = :username and d.booking.status <> :cancelled
            order by d.pkg.name asc
            """)
    List<ConsultationPackage> findMyPackages(@Param("username") String username,
                                             @Param("cancelled") BookingStatus cancelled);

    /**
     * Báo cáo doanh thu theo loại tư vấn: GROUP BY + COUNT/SUM/AVG/MAX/MIN.
     */
    @Query("""
            select c.name as categoryName,
                   coalesce(sum(d.price), 0) as revenue,
                   count(d.id) as bookingCount,
                   max(d.price) as maxPrice,
                   min(d.price) as minPrice,
                   avg(d.price) as avgPrice
            from BookingDetail d
            join d.pkg p
            join p.category c
            where d.booking.status <> :cancelled
            group by c.id, c.name
            order by sum(d.price) desc
            """)
    List<CategoryRevenueView> findCategoryRevenue(@Param("cancelled") BookingStatus cancelled);

    /**
     * Top khách hàng đặt lịch nhiều nhất.
     */
    @Query("""
            select a.username as username,
                   a.fullName as fullName,
                   count(distinct b.id) as bookingCount,
                   coalesce(sum(d.price), 0) as totalSpent,
                   min(b.bookingDate) as firstBooking,
                   max(b.bookingDate) as lastBooking
            from Booking b
            join b.account a
            join b.details d
            where b.status <> :cancelled
            group by a.username, a.fullName
            order by count(distinct b.id) desc, sum(d.price) desc
            """)
    List<CustomerReportView> findTopCustomers(@Param("cancelled") BookingStatus cancelled, Pageable pageable);

    /**
     * Chuyên viên được đặt nhiều nhất.
     */
    @Query("""
            select c.id as consultantId,
                   c.fullName as fullName,
                   c.specialty as specialty,
                   count(d.id) as bookingCount,
                   coalesce(sum(d.price), 0) as revenue
            from BookingDetail d
            join d.consultant c
            where d.booking.status <> :cancelled
            group by c.id, c.fullName, c.specialty
            order by count(d.id) desc, sum(d.price) desc
            """)
    List<ConsultantReportView> findTopConsultants(@Param("cancelled") BookingStatus cancelled, Pageable pageable);

    @Query("""
            select count(d) from BookingDetail d
            where d.booking.status <> :cancelled
            """)
    long countActiveDetails(@Param("cancelled") BookingStatus cancelled);
}
