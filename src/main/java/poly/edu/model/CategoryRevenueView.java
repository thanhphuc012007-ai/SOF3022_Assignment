package poly.edu.model;

/**
 * Projection cho báo cáo doanh thu theo loại tư vấn.
 */
public interface CategoryRevenueView {

    String getCategoryName();

    Double getRevenue();

    Long getBookingCount();

    Double getMaxPrice();

    Double getMinPrice();

    Double getAvgPrice();
}
