package poly.edu.controller.admin;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.entity.ConsultationPackage;
import poly.edu.model.PackageForm;
import poly.edu.service.ConsultationService;

@Controller
@RequestMapping("/admin/package")
public class AdminPackageController {

    private static final int PAGE_SIZE = 6;

    private final ConsultationService consultationService;

    public AdminPackageController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @GetMapping({"", "/index", "/page"})
    public String index(@RequestParam(name = "keyword", required = false) String keyword,
                        @RequestParam(name = "categoryId", required = false) String categoryId,
                        @RequestParam(name = "active", required = false) String active,
                        @RequestParam(name = "sort", required = false, defaultValue = "newest") String sort,
                        @RequestParam(name = "page", defaultValue = "0") int page,
                        Model model) {
        Boolean activeFilter = parseActive(active);
        Page<ConsultationPackage> result = consultationService.findAdminPage(
                keyword, categoryId, activeFilter, sort, Math.max(page, 0), PAGE_SIZE);
        model.addAttribute("packages", result.getContent());
        model.addAttribute("page", result);
        model.addAttribute("currentPage", result.getNumber());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("totalItems", result.getTotalElements());
        model.addAttribute("pageSize", PAGE_SIZE);
        model.addAttribute("categories", consultationService.findAllCategories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", categoryId);
        model.addAttribute("active", active);
        model.addAttribute("sort", sort);
        return "admin/package/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        PackageForm form = new PackageForm();
        form.setActive(true);
        form.setDuration(60);
        model.addAttribute("packageForm", form);
        model.addAttribute("editing", false);
        addFormData(model);
        return "admin/package/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("packageForm") PackageForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("editing", false);
            addFormData(model);
            return "admin/package/form";
        }
        try {
            consultationService.savePackage(form);
        } catch (IllegalArgumentException ex) {
            result.reject(ex.getMessage());
            model.addAttribute("editing", false);
            addFormData(model);
            return "admin/package/form";
        }
        redirectAttributes.addFlashAttribute("successKey", "admin.package.created");
        return "redirect:/admin/package/index";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") Integer id, Model model, RedirectAttributes redirectAttributes) {
        ConsultationPackage item = consultationService.findById(id);
        if (item == null) {
            redirectAttributes.addFlashAttribute("errorKey", "admin.package.notFound");
            return "redirect:/admin/package/index";
        }
        model.addAttribute("packageForm", consultationService.toForm(item));
        model.addAttribute("editing", true);
        addFormData(model);
        return "admin/package/form";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("packageForm") PackageForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (form.getId() == null || consultationService.findById(form.getId()) == null) {
            result.reject("admin.package.notFound");
        }
        if (result.hasErrors()) {
            model.addAttribute("editing", true);
            addFormData(model);
            return "admin/package/form";
        }
        try {
            consultationService.savePackage(form);
        } catch (IllegalArgumentException ex) {
            result.reject(ex.getMessage());
            model.addAttribute("editing", true);
            addFormData(model);
            return "admin/package/form";
        }
        redirectAttributes.addFlashAttribute("successKey", "admin.package.updated");
        return "redirect:/admin/package/index";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            consultationService.deletePackage(id);
            redirectAttributes.addFlashAttribute("successKey", "admin.package.deleted");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorKey", ex.getMessage());
        }
        return "redirect:/admin/package/index";
    }

    private void addFormData(Model model) {
        model.addAttribute("categories", consultationService.findAllCategories());
        model.addAttribute("consultants", consultationService.findAllConsultants());
    }

    private Boolean parseActive(String value) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        return null;
    }
}
