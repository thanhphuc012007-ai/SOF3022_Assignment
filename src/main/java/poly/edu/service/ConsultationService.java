package poly.edu.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import poly.edu.entity.Consultant;
import poly.edu.entity.ConsultationCategory;
import poly.edu.entity.ConsultationPackage;
import poly.edu.model.PackageForm;
import poly.edu.repository.BookingDetailRepository;
import poly.edu.repository.ConsultantRepository;
import poly.edu.repository.ConsultationCategoryRepository;
import poly.edu.repository.ConsultationPackageRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ConsultationService {

    private final ConsultationCategoryRepository categoryRepository;
    private final ConsultantRepository consultantRepository;
    private final ConsultationPackageRepository packageRepository;
    private final BookingDetailRepository bookingDetailRepository;
    private final FileStorageService fileStorageService;

    public ConsultationService(ConsultationCategoryRepository categoryRepository,
                               ConsultantRepository consultantRepository,
                               ConsultationPackageRepository packageRepository,
                               BookingDetailRepository bookingDetailRepository,
                               FileStorageService fileStorageService) {
        this.categoryRepository = categoryRepository;
        this.consultantRepository = consultantRepository;
        this.packageRepository = packageRepository;
        this.bookingDetailRepository = bookingDetailRepository;
        this.fileStorageService = fileStorageService;
    }

    /* ==================== Categories ==================== */

    public List<ConsultationCategory> findAllCategories() {
        return categoryRepository.findAll(Sort.by("name").ascending());
    }

    public ConsultationCategory findCategoryById(String id) {
        return id == null ? null : categoryRepository.findById(id).orElse(null);
    }

    public String findCategoryName(String categoryId) {
        ConsultationCategory category = findCategoryById(categoryId);
        return category == null ? categoryId : category.getName();
    }

    public Map<String, Long> countPackagesByCategory() {
        return categoryRepository.findAll().stream()
                .collect(Collectors.toMap(ConsultationCategory::getId,
                        category -> packageRepository.countByCategoryId(category.getId())));
    }

    @Transactional
    public ConsultationCategory saveCategory(ConsultationCategory category) {
        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(String id) {
        if (packageRepository.countByCategoryId(id) > 0) {
            throw new IllegalStateException("admin.category.delete.inUse");
        }
        categoryRepository.deleteById(id);
    }

    public boolean categoryNameExists(String name, String exceptId) {
        if (exceptId == null || exceptId.isBlank()) {
            return categoryRepository.existsByNameIgnoreCase(name);
        }
        return categoryRepository.existsByNameIgnoreCaseAndIdNot(name, exceptId);
    }

    /* ==================== Consultants ==================== */

    public List<Consultant> findAllConsultants() {
        return consultantRepository.findAll(Sort.by("fullName").ascending());
    }

    public List<Consultant> findActiveConsultants() {
        return consultantRepository.findByActiveTrueOrderByFullNameAsc();
    }

    public List<Consultant> findConsultantsBySpecialty(String specialty) {
        if (specialty == null || specialty.isBlank()) {
            return findAllConsultants();
        }
        return consultantRepository.findBySpecialtyContainingIgnoreCaseOrderByFullNameAsc(specialty);
    }

    public Consultant findConsultantById(Integer id) {
        return id == null ? null : consultantRepository.findById(id).orElse(null);
    }

    public Consultant findConsultantByUsername(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        return consultantRepository.findByAccountUsernameIgnoreCase(username)
                .orElseGet(() -> consultantRepository.findByEmailIgnoreCase(username).orElse(null));
    }

    public List<Consultant> findFeaturedConsultants(int limit) {
        List<Consultant> active = findActiveConsultants();
        return active.size() <= limit ? active : active.subList(0, limit);
    }

    @Transactional
    public Consultant saveConsultant(Consultant consultant) {
        if (consultant.getCreatedAt() == null) {
            consultant.setCreatedAt(LocalDateTime.now());
        }
        return consultantRepository.save(consultant);
    }

    @Transactional
    public void toggleConsultant(Integer id) {
        consultantRepository.findById(id).ifPresent(consultant -> consultant.setActive(!consultant.isActive()));
    }

    @Transactional
    public void deleteConsultant(Integer id) {
        if (packageRepository.countByConsultantId(id) > 0) {
            throw new IllegalStateException("admin.consultant.delete.inUse");
        }
        consultantRepository.deleteById(id);
    }

    public long countConsultants() {
        return consultantRepository.count();
    }

    public long countActiveConsultants() {
        return consultantRepository.countByActiveTrue();
    }

    /* ==================== Packages ==================== */

    public List<ConsultationPackage> findAll() {
        return packageRepository.findAll(Sort.by("id").ascending());
    }

    public ConsultationPackage findById(Integer id) {
        return id == null ? null : packageRepository.findById(id).orElse(null);
    }

    public List<ConsultationPackage> findByCategory(String categoryId) {
        return categoryId == null || categoryId.isBlank()
                ? packageRepository.findByActiveTrueOrderByIdAsc()
                : packageRepository.findByCategoryIdOrderByNameAsc(categoryId);
    }

    public List<ConsultationPackage> searchByKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return packageRepository.findByActiveTrueOrderByIdAsc();
        }
        return packageRepository.findByNameContainingIgnoreCaseOrderByNameAsc(keyword.trim());
    }

    public List<ConsultationPackage> searchByPrice(Double min, Double max) {
        double low = min == null ? 0 : min;
        double high = max == null ? Double.MAX_VALUE : max;
        return packageRepository.findByPriceBetweenOrderByPriceAsc(low, high);
    }

    public Page<ConsultationPackage> findPublicPage(String keyword, String categoryId, Double minPrice,
                                                    Double maxPrice, String sort, int page, int size) {
        String normalizedKeyword = normalize(keyword);
        String normalizedCategory = normalize(categoryId);

        if ("popular".equals(sort)) {
            List<ConsultationPackage> all = packageRepository.searchList(
                    normalizedKeyword, normalizedCategory, minPrice, maxPrice, true);
            all.sort(byPopularity());
            return paginate(all, page, size);
        }

        Pageable pageable = PageRequest.of(Math.max(page, 0), size, publicSort(sort));
        return packageRepository.search(normalizedKeyword, normalizedCategory, minPrice, maxPrice, true, pageable);
    }

    public Page<ConsultationPackage> findAdminPage(String keyword, String categoryId, Boolean active,
                                                   String sort, int page, int size) {
        String normalizedKeyword = normalize(keyword);
        String normalizedCategory = normalize(categoryId);

        if ("popular".equals(sort)) {
            List<ConsultationPackage> all = packageRepository.searchList(
                    normalizedKeyword, normalizedCategory, null, null, active);
            all.sort(byPopularity());
            return paginate(all, page, size);
        }

        Pageable pageable = PageRequest.of(Math.max(page, 0), size, adminSort(sort));
        return packageRepository.search(normalizedKeyword, normalizedCategory, null, null, active, pageable);
    }

    public List<ConsultationPackage> findRelated(Integer packageId) {
        ConsultationPackage current = findById(packageId);
        if (current == null || current.getCategory() == null) {
            return List.of();
        }
        return packageRepository.findTop4ByCategoryIdAndIdNotAndActiveTrue(
                current.getCategory().getId(), current.getId());
    }

    public List<ConsultationPackage> findFeatured(int limit) {
        List<ConsultationPackage> active = packageRepository.findByActiveTrueOrderByIdAsc();
        return active.size() <= limit ? active : active.subList(0, limit);
    }

    public List<ConsultationPackage> findNewest(int limit) {
        return packageRepository.findTop6ByActiveTrueOrderByCreatedAtDesc().stream()
                .limit(limit)
                .toList();
    }

    public List<ConsultationPackage> findMostBooked(int limit) {
        List<ConsultationPackage> packages = new ArrayList<>(packageRepository.findMostBooked());
        return packages.stream()
                .filter(ConsultationPackage::isActive)
                .limit(limit)
                .toList();
    }

    public long countPackages() {
        return packageRepository.count();
    }

    public long countActivePackages() {
        return packageRepository.countByActiveTrue();
    }

    public long countPackagesByConsultant(Integer consultantId) {
        return packageRepository.countByConsultantId(consultantId);
    }

    public PackageForm toForm(ConsultationPackage item) {
        PackageForm form = new PackageForm();
        form.setId(item.getId());
        form.setName(item.getName());
        form.setImage(item.getImage());
        form.setPrice(item.getPrice());
        form.setDuration(item.getDuration());
        form.setDescription(item.getDescription());
        form.setActive(item.isActive());
        form.setCategoryId(item.getCategory() == null ? null : item.getCategory().getId());
        form.setConsultantId(item.getConsultant() == null ? null : item.getConsultant().getId());
        return form;
    }

    @Transactional
    public ConsultationPackage savePackage(PackageForm form) {
        ConsultationCategory category = findCategoryById(form.getCategoryId());
        Consultant consultant = findConsultantById(form.getConsultantId());
        if (category == null) {
            throw new IllegalArgumentException("validation.package.category.invalid");
        }
        if (consultant == null) {
            throw new IllegalArgumentException("validation.consultant.invalid");
        }

        ConsultationPackage item = form.getId() == null ? new ConsultationPackage() : findById(form.getId());
        if (item == null) {
            throw new IllegalArgumentException("validation.package.invalid");
        }

        item.setName(form.getName().trim());
        item.setPrice(form.getPrice());
        item.setDuration(form.getDuration());
        item.setDescription(form.getDescription());
        item.setActive(form.isActive());
        item.setCategory(category);
        item.setConsultant(consultant);
        if (item.getCreatedAt() == null) {
            item.setCreatedAt(LocalDateTime.now());
        }

        String storedImage = fileStorageService.storePackageImage(form.getImageFile());
        if (storedImage != null) {
            item.setImage(storedImage);
        } else if (form.getImage() != null && !form.getImage().isBlank()) {
            item.setImage(form.getImage().trim());
        } else if (item.getImage() == null) {
            item.setImage("images/career.svg");
        }

        return packageRepository.save(item);
    }

    @Transactional
    public void deletePackage(Integer id) {
        if (bookingDetailRepository.countByPkgId(id) > 0) {
            throw new IllegalStateException("admin.package.delete.inUse");
        }
        packageRepository.deleteById(id);
    }

    private Comparator<ConsultationPackage> byPopularity() {
        return Comparator
                .comparingLong((ConsultationPackage item) -> bookingDetailRepository.countByPkgId(item.getId()))
                .reversed()
                .thenComparing(ConsultationPackage::getName);
    }

    private Page<ConsultationPackage> paginate(List<ConsultationPackage> all, int page, int size) {
        int safePage = Math.max(page, 0);
        int from = Math.min(safePage * size, all.size());
        int to = Math.min(from + size, all.size());
        List<ConsultationPackage> content = all.subList(from, to);
        return new PageImpl<>(content, PageRequest.of(safePage, size), all.size());
    }

    private Sort publicSort(String sort) {
        return switch (sort == null ? "" : sort) {
            case "name" -> Sort.by("name").ascending();
            case "priceAsc" -> Sort.by("price").ascending();
            case "priceDesc" -> Sort.by("price").descending();
            case "newest" -> Sort.by("createdAt").descending();
            default -> Sort.by("createdAt").descending();
        };
    }

    private Sort adminSort(String sort) {
        return switch (sort == null ? "" : sort) {
            case "name" -> Sort.by("name").ascending();
            case "priceAsc" -> Sort.by("price").ascending();
            case "priceDesc" -> Sort.by("price").descending();
            case "newest" -> Sort.by("createdAt").descending();
            default -> Sort.by("id").ascending();
        };
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
