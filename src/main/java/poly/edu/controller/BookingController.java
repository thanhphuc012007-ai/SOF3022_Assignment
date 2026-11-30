package poly.edu.controller;

import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.entity.Consultant;
import poly.edu.entity.ConsultationPackage;
import poly.edu.model.Booking;
import poly.edu.model.BookingForm;
import poly.edu.service.BookingService;
import poly.edu.service.ConsultationService;

import java.util.List;

@Controller
@RequestMapping("/booking")
public class BookingController {

    private final ConsultationService consultationService;
    private final BookingService bookingService;
    private final MessageSource messageSource;

    public BookingController(ConsultationService consultationService,
                             BookingService bookingService,
                             MessageSource messageSource) {
        this.consultationService = consultationService;
        this.bookingService = bookingService;
        this.messageSource = messageSource;
    }

    private void addFormData(Model model) {
        model.addAttribute("packages", consultationService.findAll());
        model.addAttribute("consultants", consultationService.findAllConsultants());
        model.addAttribute("timeSlots",
                List.of("08:00", "09:00", "10:00", "11:00", "13:30", "14:30", "15:30", "16:30"));
    }

    @GetMapping("/form")
    public String form(@RequestParam(name = "packageId", required = false) Integer packageId,
                       @RequestParam(name = "consultantId", required = false) Integer consultantId,
                       Model model) {
        BookingForm form = new BookingForm();
        if (packageId != null) {
            ConsultationPackage item = consultationService.findById(packageId);
            if (item != null) {
                form.setConsultationPackageId(item.getId());
                if (item.getConsultant() != null) {
                    form.setConsultantId(item.getConsultant().getId());
                }
            }
        }
        if (consultantId != null && consultationService.findConsultantById(consultantId) != null) {
            form.setConsultantId(consultantId);
        }
        model.addAttribute("bookingForm", form);
        addFormData(model);
        return "booking/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("bookingForm") BookingForm form,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        ConsultationPackage item = form.getConsultationPackageId() == null
                ? null
                : consultationService.findById(form.getConsultationPackageId());
        Consultant consultant = form.getConsultantId() == null
                ? null
                : consultationService.findConsultantById(form.getConsultantId());

        if (form.getConsultationPackageId() != null && item == null) {
            result.rejectValue("consultationPackageId", "validation.package.invalid",
                    messageSource.getMessage("validation.package.invalid", null, LocaleContextHolder.getLocale()));
        }
        if (form.getConsultantId() != null && consultant == null) {
            result.rejectValue("consultantId", "validation.consultant.invalid",
                    messageSource.getMessage("validation.consultant.invalid", null, LocaleContextHolder.getLocale()));
        }
        if (result.hasErrors()) {
            addFormData(model);
            return "booking/form";
        }

        Booking booking = new Booking();
        booking.setFullName(form.getFullName());
        booking.setEmail(form.getEmail());
        booking.setPhone(form.getPhone());
        booking.setPackageName(item.getName());
        booking.setConsultantName(consultant.getFullName());
        booking.setPreferredDate(form.getPreferredDate());
        booking.setPreferredTime(form.getPreferredTime());
        booking.setNote(form.getNote());
        if (form.getAttachment() != null && !form.getAttachment().isEmpty()) {
            booking.setAttachmentName(form.getAttachment().getOriginalFilename());
        }
        bookingService.save(booking);

        redirectAttributes.addFlashAttribute("success", true);
        return "redirect:/booking/list";
    }

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("bookings", bookingService.findAll());
        return "booking/list";
    }
}
