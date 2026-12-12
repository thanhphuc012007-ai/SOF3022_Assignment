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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.entity.Consultant;
import poly.edu.service.ConsultationService;

@Controller
@RequestMapping("/admin/consultant")
public class AdminConsultantController {

    private final ConsultationService consultationService;

    public AdminConsultantController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @GetMapping({"", "/index"})
    public String index(@RequestParam(name = "specialty", required = false) String specialty, Model model) {
        model.addAttribute("consultants", consultationService.findConsultantsBySpecialty(specialty));
        model.addAttribute("specialty", specialty);
        return "admin/consultant/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        Consultant consultant = new Consultant();
        consultant.setActive(true);
        model.addAttribute("consultant", consultant);
        model.addAttribute("editing", false);
        return "admin/consultant/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("consultant") Consultant consultant,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("editing", false);
            return "admin/consultant/form";
        }
        consultationService.saveConsultant(consultant);
        redirectAttributes.addFlashAttribute("successKey", "admin.consultant.created");
        return "redirect:/admin/consultant/index";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") Integer id, Model model, RedirectAttributes redirectAttributes) {
        Consultant consultant = consultationService.findConsultantById(id);
        if (consultant == null) {
            redirectAttributes.addFlashAttribute("errorKey", "admin.consultant.notFound");
            return "redirect:/admin/consultant/index";
        }
        model.addAttribute("consultant", consultant);
        model.addAttribute("editing", true);
        return "admin/consultant/form";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("consultant") Consultant consultant,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        Consultant existing = consultationService.findConsultantById(consultant.getId());
        if (existing == null) {
            result.reject("admin.consultant.notFound");
        }
        if (result.hasErrors()) {
            model.addAttribute("editing", true);
            return "admin/consultant/form";
        }
        consultant.setCreatedAt(existing.getCreatedAt());
        consultationService.saveConsultant(consultant);
        redirectAttributes.addFlashAttribute("successKey", "admin.consultant.updated");
        return "redirect:/admin/consultant/index";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            consultationService.deleteConsultant(id);
            redirectAttributes.addFlashAttribute("successKey", "admin.consultant.deleted");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorKey", ex.getMessage());
        }
        return "redirect:/admin/consultant/index";
    }

    @GetMapping("/toggle/{id}")
    public String toggle(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        consultationService.toggleConsultant(id);
        redirectAttributes.addFlashAttribute("successKey", "admin.consultant.toggled");
        return "redirect:/admin/consultant/index";
    }
}
