package poly.edu.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import poly.edu.entity.Consultant;
import poly.edu.entity.ConsultationPackage;
import poly.edu.model.CartItem;
import poly.edu.model.CartLine;
import poly.edu.repository.ConsultantRepository;
import poly.edu.repository.ConsultationPackageRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    public static final String SESSION_CART = "cart";

    private final ConsultationPackageRepository packageRepository;
    private final ConsultantRepository consultantRepository;

    public CartService(ConsultationPackageRepository packageRepository,
                       ConsultantRepository consultantRepository) {
        this.packageRepository = packageRepository;
        this.consultantRepository = consultantRepository;
    }

    @SuppressWarnings("unchecked")
    public List<CartItem> getItems(HttpSession session) {
        Object value = session.getAttribute(SESSION_CART);
        if (value instanceof List<?> list) {
            return (List<CartItem>) list;
        }
        List<CartItem> items = new ArrayList<>();
        session.setAttribute(SESSION_CART, items);
        return items;
    }

    public void add(HttpSession session, Integer packageId, Integer consultantId,
                    LocalDate preferredDate, String preferredTime) {
        ConsultationPackage pkg = packageRepository.findById(packageId).orElse(null);
        if (pkg == null || !pkg.isActive()) {
            throw new IllegalArgumentException("cart.package.invalid");
        }
        Consultant consultant = consultantId == null
                ? pkg.getConsultant()
                : consultantRepository.findById(consultantId).orElse(pkg.getConsultant());
        if (consultant == null) {
            throw new IllegalArgumentException("cart.consultant.invalid");
        }

        List<CartItem> items = getItems(session);
        CartItem existing = items.stream()
                .filter(item -> pkg.getId().equals(item.getPackageId()))
                .findFirst()
                .orElse(null);
        if (existing == null) {
            existing = new CartItem();
            existing.setPackageId(pkg.getId());
            items.add(existing);
        }
        existing.setConsultantId(consultant.getId());
        existing.setPreferredDate(preferredDate == null ? LocalDate.now().plusDays(1) : preferredDate);
        existing.setPreferredTime(preferredTime == null || preferredTime.isBlank() ? "09:00" : preferredTime);
    }

    public void update(HttpSession session, Integer packageId, Integer consultantId,
                       LocalDate preferredDate, String preferredTime) {
        getItems(session).stream()
                .filter(item -> item.getPackageId().equals(packageId))
                .findFirst()
                .ifPresent(item -> {
                    item.setConsultantId(consultantId);
                    item.setPreferredDate(preferredDate);
                    item.setPreferredTime(preferredTime);
                });
    }

    public void remove(HttpSession session, Integer packageId) {
        getItems(session).removeIf(item -> item.getPackageId().equals(packageId));
    }

    public void clear(HttpSession session) {
        getItems(session).clear();
    }

    public int count(HttpSession session) {
        return getItems(session).size();
    }

    public List<CartLine> getLines(HttpSession session) {
        List<CartLine> lines = new ArrayList<>();
        for (CartItem item : getItems(session)) {
            ConsultationPackage pkg = packageRepository.findById(item.getPackageId()).orElse(null);
            if (pkg == null) {
                continue;
            }
            Consultant consultant = item.getConsultantId() == null
                    ? pkg.getConsultant()
                    : consultantRepository.findById(item.getConsultantId()).orElse(pkg.getConsultant());
            lines.add(new CartLine(pkg, consultant, item.getPreferredDate(), item.getPreferredTime()));
        }
        return lines;
    }

    public double getTotal(HttpSession session) {
        return getLines(session).stream().mapToDouble(CartLine::getSubtotal).sum();
    }
}
