package poly.edu.service;

import org.springframework.stereotype.Service;
import poly.edu.model.Booking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Service
public class BookingService {

    private final List<Booking> bookings = new ArrayList<>();
    private long nextId = 1;

    public BookingService() {
        bookings.add(new Booking(nextId++, "Nguyễn Minh Anh", "minhanh@student.edu.vn", "0912345678",
                "Định hướng nghề nghiệp 1-1", "Nguyễn Văn An",
                dateFromNow(3), "09:00", "Muốn được tư vấn về ngành công nghệ thông tin.", null,
                "CONFIRMED", dateFromNow(-2)));
        bookings.add(new Booking(nextId++, "Trần Quốc Bảo", "quocbao@student.edu.vn", "0987654321",
                "Luyện phỏng vấn thử", "Trần Thị Bình",
                dateFromNow(5), "14:30", "Cần chuẩn bị gấp cho kỳ thực tập.", "cv.pdf",
                "NEW", dateFromNow(-1)));
        bookings.add(new Booking(nextId++, "Lê Thu Hà", "thuha@student.edu.vn", "0905123456",
                "Kỹ năng thuyết trình", "Phạm Thu Dung",
                dateFromNow(-5), "10:00", null, null,
                "DONE", dateFromNow(-7)));
    }

    public void save(Booking booking) {
        booking.setId(nextId++);
        booking.setStatus("NEW");
        booking.setCreatedAt(new Date());
        bookings.add(booking);
    }

    public List<Booking> findAll() {
        List<Booking> result = new ArrayList<>(bookings);
        Collections.reverse(result);
        return result;
    }

    public int count() {
        return bookings.size();
    }

    private static Date dateFromNow(int days) {
        long millis = days * 24L * 60L * 60L * 1000L;
        return new Date(System.currentTimeMillis() + millis);
    }
}
