package poly.edu.model;

/**
 * Projection cho báo cáo chuyên viên được đặt nhiều nhất.
 */
public interface ConsultantReportView {

    Integer getConsultantId();

    String getFullName();

    String getSpecialty();

    Long getBookingCount();

    Double getRevenue();
}
