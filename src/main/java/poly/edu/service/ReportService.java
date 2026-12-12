package poly.edu.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import poly.edu.entity.BookingStatus;
import poly.edu.model.CategoryRevenueView;
import poly.edu.model.ConsultantReportView;
import poly.edu.model.CustomerReportView;
import poly.edu.repository.BookingDetailRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final BookingDetailRepository bookingDetailRepository;

    public ReportService(BookingDetailRepository bookingDetailRepository) {
        this.bookingDetailRepository = bookingDetailRepository;
    }

    public List<CategoryRevenueView> revenueByCategory() {
        return bookingDetailRepository.findCategoryRevenue(BookingStatus.CANCELLED);
    }

    public List<CustomerReportView> topCustomers(int limit) {
        return bookingDetailRepository.findTopCustomers(BookingStatus.CANCELLED, PageRequest.of(0, limit));
    }

    public List<ConsultantReportView> topConsultants(int limit) {
        return bookingDetailRepository.findTopConsultants(BookingStatus.CANCELLED, PageRequest.of(0, limit));
    }
}
