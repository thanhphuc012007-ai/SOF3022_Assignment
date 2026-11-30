package poly.edu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import poly.edu.entity.ConsultationPackage;
import poly.edu.service.ConsultationService;

@Controller
@RequestMapping("/consultation")
public class ConsultationController {

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    private void addFilterData(Model model) {
        model.addAttribute("categories", consultationService.findAllCategories());
    }

    @GetMapping({"", "/list"})
    public String list(Model model) {
        addFilterData(model);
        model.addAttribute("packages", consultationService.findAll());
        return "consultation/list";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable("id") Integer id, Model model) {
        ConsultationPackage item = consultationService.findById(id);
        if (item == null) {
            return "redirect:/consultation/list";
        }
        model.addAttribute("pkg", item);
        model.addAttribute("relatedPackages", consultationService.findRelated(id));
        return "consultation/detail";
    }

    @GetMapping("/search")
    public String search(@RequestParam(name = "keyword", required = false) String keyword, Model model) {
        addFilterData(model);
        model.addAttribute("packages", consultationService.searchByKeyword(keyword));
        model.addAttribute("keyword", keyword);
        return "consultation/list";
    }

    @GetMapping("/category/{id}")
    public String category(@PathVariable("id") String id, Model model) {
        addFilterData(model);
        model.addAttribute("packages", consultationService.findByCategory(id));
        model.addAttribute("selectedCategory", id);
        model.addAttribute("selectedCategoryName", consultationService.findCategoryName(id));
        return "consultation/list";
    }

    @GetMapping("/search-price")
    public String searchPrice(@RequestParam(name = "min", required = false) Double min,
                              @RequestParam(name = "max", required = false) Double max,
                              Model model) {
        addFilterData(model);
        model.addAttribute("packages", consultationService.searchByPrice(min, max));
        model.addAttribute("minPrice", min);
        model.addAttribute("maxPrice", max);
        return "consultation/list";
    }
}
