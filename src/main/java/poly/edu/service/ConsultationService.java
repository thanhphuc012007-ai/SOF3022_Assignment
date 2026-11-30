package poly.edu.service;

import org.springframework.stereotype.Service;
import poly.edu.entity.Consultant;
import poly.edu.entity.ConsultationCategory;
import poly.edu.entity.ConsultationPackage;

import java.util.ArrayList;
import java.util.List;

@Service
public class ConsultationService {

    private final List<ConsultationCategory> categories = new ArrayList<>();
    private final List<Consultant> consultants = new ArrayList<>();
    private final List<ConsultationPackage> packages = new ArrayList<>();

    public ConsultationService() {
        ConsultationCategory career = new ConsultationCategory("CAT01", "Định hướng nghề nghiệp");
        ConsultationCategory interview = new ConsultationCategory("CAT02", "Kỹ năng phỏng vấn");
        ConsultationCategory academic = new ConsultationCategory("CAT03", "Luyện thi và học thuật");
        ConsultationCategory softSkill = new ConsultationCategory("CAT04", "Kỹ năng mềm");
        categories.add(career);
        categories.add(interview);
        categories.add(academic);
        categories.add(softSkill);

        Consultant an = new Consultant(1, "Nguyễn Văn An", "an.nguyen@careerpath.edu", "Định hướng nghề nghiệp", true);
        Consultant binh = new Consultant(2, "Trần Thị Bình", "binh.tran@careerpath.edu", "Kỹ năng phỏng vấn", true);
        Consultant cuong = new Consultant(3, "Lê Hoàng Cường", "cuong.le@careerpath.edu", "Công nghệ thông tin", true);
        Consultant dung = new Consultant(4, "Phạm Thu Dung", "dung.pham@careerpath.edu", "Kỹ năng mềm", true);
        Consultant khang = new Consultant(5, "Võ Minh Khang", "khang.vo@careerpath.edu", "Học thuật", false);
        consultants.add(an);
        consultants.add(binh);
        consultants.add(cuong);
        consultants.add(dung);
        consultants.add(khang);

        packages.add(new ConsultationPackage(1, "Định hướng nghề nghiệp 1-1", "career.svg", 500000.0, 60,
                "Tư vấn cá nhân giúp sinh viên xác định thế mạnh và lựa chọn hướng đi phù hợp.", true, career, an));
        packages.add(new ConsultationPackage(2, "Review CV và Portfolio", "career.svg", 350000.0, 45,
                "Chuyên viên góp ý trực tiếp CV, portfolio và cách trình bày kinh nghiệm nổi bật.", true, career, an));
        packages.add(new ConsultationPackage(3, "Chọn ngành - chọn trường", "career.svg", 400000.0, 60,
                "Phân tích điểm mạnh, sở thích và cơ hội nghề nghiệp để chọn ngành học phù hợp.", true, career, cuong));
        packages.add(new ConsultationPackage(4, "Luyện phỏng vấn thử", "interview.svg", 450000.0, 60,
                "Mô phỏng buổi phỏng vấn thực tế và nhận phản hồi chi tiết sau buổi luyện tập.", true, interview, binh));
        packages.add(new ConsultationPackage(5, "Phỏng vấn chuyên sâu IT", "interview.svg", 700000.0, 90,
                "Luyện phỏng vấn kỹ thuật và hành vi dành cho sinh viên ngành công nghệ thông tin.", true, interview, cuong));
        packages.add(new ConsultationPackage(6, "Kỹ năng thuyết trình", "softskill.svg", 300000.0, 60,
                "Rèn luyện cách trình bày tự tin, xây dựng nội dung và xử lý câu hỏi trước đám đông.", true, softSkill, dung));
        packages.add(new ConsultationPackage(7, "Quản lý thời gian và mục tiêu", "softskill.svg", 250000.0, 45,
                "Thiết lập mục tiêu học tập, lịch trình cá nhân và phương pháp tập trung hiệu quả.", true, softSkill, dung));
        packages.add(new ConsultationPackage(8, "Phương pháp học đại học", "study.svg", 280000.0, 60,
                "Hướng dẫn ghi chú, ôn thi và kỹ năng tự học phù hợp với môi trường đại học.", true, academic, khang));
        packages.add(new ConsultationPackage(9, "Luyện thi TOEIC cấp tốc", "study.svg", 600000.0, 90,
                "Lộ trình ôn thi TOEIC trong thời gian ngắn với tài liệu và bài tập chọn lọc.", false, academic, khang));
        packages.add(new ConsultationPackage(10, "Xây dựng lộ trình 6 tháng", "career.svg", 1200000.0, 120,
                "Lập kế hoạch phát triển năng lực và kinh nghiệm trong 6 tháng tới cùng chuyên viên.", true, career, cuong));
    }

    public List<ConsultationPackage> findAll() {
        return new ArrayList<>(packages);
    }

    public ConsultationPackage findById(Integer id) {
        if (id == null) {
            return null;
        }
        for (ConsultationPackage item : packages) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    public List<ConsultationPackage> findByCategory(String categoryId) {
        List<ConsultationPackage> result = new ArrayList<>();
        if (categoryId == null) {
            return findAll();
        }
        for (ConsultationPackage item : packages) {
            if (item.getCategory() != null && categoryId.equals(item.getCategory().getId())) {
                result.add(item);
            }
        }
        return result;
    }

    public List<ConsultationPackage> searchByKeyword(String keyword) {
        List<ConsultationPackage> result = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String key = keyword.trim().toLowerCase();
        for (ConsultationPackage item : packages) {
            if (item.getName().toLowerCase().contains(key)) {
                result.add(item);
            }
        }
        return result;
    }

    public List<ConsultationPackage> searchByPrice(Double min, Double max) {
        List<ConsultationPackage> result = new ArrayList<>();
        for (ConsultationPackage item : packages) {
            if (min != null && item.getPrice() < min) {
                continue;
            }
            if (max != null && item.getPrice() > max) {
                continue;
            }
            result.add(item);
        }
        return result;
    }

    public List<ConsultationPackage> findRelated(Integer packageId) {
        ConsultationPackage current = findById(packageId);
        List<ConsultationPackage> result = new ArrayList<>();
        if (current == null || current.getCategory() == null) {
            return result;
        }
        for (ConsultationPackage item : packages) {
            if (item.getId().equals(current.getId())) {
                continue;
            }
            if (item.getCategory() != null && item.getCategory().getId().equals(current.getCategory().getId())) {
                result.add(item);
                if (result.size() == 4) {
                    break;
                }
            }
        }
        return result;
    }

    public List<ConsultationPackage> findFeatured(int limit) {
        List<ConsultationPackage> result = new ArrayList<>();
        for (ConsultationPackage item : packages) {
            if (item.isActive()) {
                result.add(item);
                if (result.size() >= limit) {
                    break;
                }
            }
        }
        return result;
    }

    public List<ConsultationCategory> findAllCategories() {
        return new ArrayList<>(categories);
    }

    public String findCategoryName(String categoryId) {
        for (ConsultationCategory item : categories) {
            if (item.getId().equals(categoryId)) {
                return item.getName();
            }
        }
        return categoryId;
    }

    public List<Consultant> findAllConsultants() {
        return new ArrayList<>(consultants);
    }

    public Consultant findConsultantById(Integer id) {
        if (id == null) {
            return null;
        }
        for (Consultant item : consultants) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    public List<Consultant> findFeaturedConsultants(int limit) {
        List<Consultant> result = new ArrayList<>();
        for (Consultant item : consultants) {
            if (item.isActive()) {
                result.add(item);
                if (result.size() >= limit) {
                    break;
                }
            }
        }
        return result;
    }

    public int countPackages() {
        return packages.size();
    }
}
