package poly.edu.model;

import java.time.LocalDate;

/**
 * Projection cho báo cáo top khách hàng đặt lịch nhiều nhất.
 */
public interface CustomerReportView {

    String getUsername();

    String getFullName();

    Long getBookingCount();

    Double getTotalSpent();

    LocalDate getFirstBooking();

    LocalDate getLastBooking();
}
