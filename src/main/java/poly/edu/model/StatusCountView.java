package poly.edu.model;

/**
 * Projection cho truy vấn Native SQL thống kê số lượng booking theo trạng thái.
 */
public interface StatusCountView {

    String getStatus();

    long getTotal();
}
