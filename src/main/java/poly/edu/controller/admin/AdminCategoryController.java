package poly.edu.controller.admin;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.entity.ConsultationCategory;
import poly.edu.service.ConsultationService;

@Controller
@RequestMapping("/admin/category")
public class AdminCategoryController {

    private final ConsultationService consultationService;

    public AdminCategoryController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @GetMapping({"", "/index"})
    public String index(Model model) {
        model.addAttribute("categories", consultationService.findAllCategories());
        model.addAttribute("counts", consultationService.countPackagesByCategory());
        return "admin/category/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("category", new ConsultationCategory());
        model.addAttribute("editing", false);
        return "admin/category/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("category") ConsultationCategory category,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (consultationService.findCategoryById(category.getId()) != null) {
            result.rejectValue("id", "admin.category.id.exists");
        }
        if (category.getName() != null && consultationService.categoryNameExists(category.getName(), null)) {
            result.rejectValue("name", "admin.category.name.exists");
        }
        if (result.hasErrors()) {
            model.addAttribute("editing", false);
            return "admin/category/form";
        }
        consultationService.saveCategory(category);
        redirectAttributes.addFlashAttribute("successKey", "admin.category.created");
        return "redirect:/admin/category/index";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") String id, Model model, RedirectAttributes redirectAttributes) {
        ConsultationCategory category = consultationService.findCategoryById(id);
        if (category == null) {
            redirectAttributes.addFlashAttribute("errorKey", "admin.category.notFound");
            return "redirect:/admin/category/index";
        }
        model.addAttribute("category", category);
        model.addAttribute("editing", true);
        return "admin/category/form";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("category") ConsultationCategory category,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (consultationService.findCategoryById(category.getId()) == null) {
            result.rejectValue("id", "admin.category.notFound");
        }
        if (category.getName() != null
                && consultationService.categoryNameExists(category.getName(), category.getId())) {
            result.rejectValue("name", "admin.category.name.exists");
        }
        if (result.hasErrors()) {
            model.addAttribute("editing", true);
            return "admin/category/form";
        }
        consultationService.saveCategory(category);
        redirectAttributes.addFlashAttribute("successKey", "admin.category.updated");
        return "redirect:/admin/category/index";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") String id, RedirectAttributes redirectAttributes) {
        try {
            consultationService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("successKey", "admin.category.deleted");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorKey", ex.getMessage());
        }
        return "redirect:/admin/category/index";
    }
}
