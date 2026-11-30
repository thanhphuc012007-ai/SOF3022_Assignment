package poly.edu;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.MessageSource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class CareerPathBookingApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MessageSource messageSource;

    @Test
    void messagesResolveForBothLocales() {
        assertEquals("Trang chủ", messageSource.getMessage("nav.home", null, Locale.of("vi", "VN")));
        assertEquals("Home", messageSource.getMessage("nav.home", null, Locale.ENGLISH));
    }

    @Test
    void contextLoads() {
    }

    @Test
    void rootRedirectsToHome() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home/index"));
    }

    @Test
    void homeIndexRenders() throws Exception {
        mockMvc.perform(get("/home/index"))
                .andExpect(status().isOk())
                .andExpect(view().name("home/index"))
                .andExpect(model().attributeExists("featuredPackages", "featuredConsultants",
                        "totalPackages", "totalBookings", "totalConsultants"));
    }

    @Test
    void consultationListRenders() throws Exception {
        mockMvc.perform(get("/consultation/list"))
                .andExpect(status().isOk())
                .andExpect(view().name("consultation/list"))
                .andExpect(model().attributeExists("packages", "categories"));
    }

    @Test
    void consultationDetailRenders() throws Exception {
        mockMvc.perform(get("/consultation/detail/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("consultation/detail"))
                .andExpect(model().attributeExists("pkg", "relatedPackages"));
    }

    @Test
    void languageSwitchKeepsCurrentPage() throws Exception {
        mockMvc.perform(get("/consultation/list").queryParam("lang", "en"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "href=\"/consultation/list?lang=vi\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "href=\"/consultation/list?lang=en\"")));
    }

    @Test
    void languageSwitchKeepsPathAndQueryParams() throws Exception {
        mockMvc.perform(get("/consultation/search").queryParam("keyword", "CV").queryParam("lang", "en"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "href=\"/consultation/search?keyword=CV&amp;lang=vi\"")));
    }

    @Test
    void consultationSearchWithNoResult() throws Exception {
        mockMvc.perform(get("/consultation/search").param("keyword", "khong-ton-tai"))
                .andExpect(status().isOk())
                .andExpect(view().name("consultation/list"))
                .andExpect(model().attribute("packages", org.hamcrest.Matchers.empty()));
    }

    @Test
    void bookingFormRenders() throws Exception {
        mockMvc.perform(get("/booking/form"))
                .andExpect(status().isOk())
                .andExpect(view().name("booking/form"))
                .andExpect(model().attributeExists("bookingForm", "packages", "consultants", "timeSlots"));
    }

    @Test
    void bookingSaveKeepsDataWhenInvalid() throws Exception {
        mockMvc.perform(post("/booking/save"))
                .andExpect(status().isOk())
                .andExpect(view().name("booking/form"))
                .andExpect(model().attributeHasFieldErrors("bookingForm", "fullName", "email", "phone"));
    }

    @Test
    void bookingSaveRedirectsWhenValid() throws Exception {
        mockMvc.perform(post("/booking/save")
                        .param("fullName", "Nguyễn Văn Test")
                        .param("email", "test@student.edu.vn")
                        .param("phone", "0912345678")
                        .param("consultationPackageId", "1")
                        .param("consultantId", "1")
                        .param("preferredDate", LocalDate.now().plusDays(7).toString())
                        .param("preferredTime", "09:00")
                        .param("note", "Đặt lịch kiểm thử"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/booking/list"));
    }

    @Test
    void systemStatusReturnsText() throws Exception {
        mockMvc.perform(get("/system/status"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("CareerPath Booking Portal")));
    }
}
