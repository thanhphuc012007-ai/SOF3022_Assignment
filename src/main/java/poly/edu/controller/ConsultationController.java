package poly.edu.controller;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import poly.edu.entity.ConsultationPackage;
import poly.edu.service.ConsultationService;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/consultation")
public class ConsultationController {

    private static final int PAGE_SIZE = 6;

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @GetMapping({"", "/list"})
    public String list(@RequestParam(name = "keyword", required = false) String keyword,
                       @RequestParam(name = "categoryId", required = false) String categoryId,
                       @RequestParam(name = "minPrice", required = false) Double minPrice,
                       @RequestParam(name = "maxPrice", required = false) Double maxPrice,
                       @RequestParam(name = "sort", required = false, defaultValue = "newest") String sort,
                       @RequestParam(name = "page", defaultValue = "0") int page,
                       Model model) {
        return renderList(model, keyword, categoryId, minPrice, maxPrice, sort, page);
    }

    @GetMapping("/search")
    public String search(@RequestParam(name = "keyword", required = false) String keyword,
                         @RequestParam(name = "page", defaultValue = "0") int page,
                         Model model) {
        return renderList(model, keyword, null, null, null, "newest", page);
    }

    @GetMapping("/category/{id}")
    public String category(@PathVariable("id") String id,
                           @RequestParam(name = "page", defaultValue = "0") int page,
                           Model model) {
        return renderList(model, null, id, null, null, "newest", page);
    }

    @GetMapping("/search-price")
    public String searchPrice(@RequestParam(name = "min", required = false) Double min,
                              @RequestParam(name = "max", required = false) Double max,
                              @RequestParam(name = "page", defaultValue = "0") int page,
                              Model model) {
        return renderList(model, null, null, min, max, "newest", page);
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable("id") Integer id, Model model) {
        ConsultationPackage item = consultationService.findById(id);
        if (item == null) {
            return "redirect:/consultation/list";
        }
        model.addAttribute("pkg", item);
        model.addAttribute("relatedPackages", consultationService.findRelated(id));
        model.addAttribute("consultants", consultationService.findActiveConsultants());
        model.addAttribute("timeSlots", timeSlots());
        model.addAttribute("defaultDate", LocalDate.now().plusDays(1));
        return "consultation/detail";
    }

    private String renderList(Model model, String keyword, String categoryId, Double minPrice,
                              Double maxPrice, String sort, int page) {
        Page<ConsultationPackage> result = consultationService.findPublicPage(
                keyword, categoryId, minPrice, maxPrice, sort, Math.max(page, 0), PAGE_SIZE);

        model.addAttribute("categories", consultationService.findAllCategories());
        model.addAttribute("packages", result.getContent());
        model.addAttribute("page", result);
        model.addAttribute("currentPage", result.getNumber());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("totalItems", result.getTotalElements());
        model.addAttribute("pageSize", PAGE_SIZE);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", categoryId);
        model.addAttribute("selectedCategoryName", categoryId == null ? null
                : consultationService.findCategoryName(categoryId));
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("sort", sort);
        return "consultation/list";
    }

    private List<String> timeSlots() {
        return List.of("08:00", "09:00", "10:00", "11:00", "13:30", "14:30", "15:30", "16:30");
    }
}
