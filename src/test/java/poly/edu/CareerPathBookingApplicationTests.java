package poly.edu;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.MessageSource;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import poly.edu.config.AuthInterceptor;
import poly.edu.entity.Role;
import poly.edu.model.SessionUser;

import java.time.LocalDate;
import java.util.Locale;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class CareerPathBookingApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MessageSource messageSource;

    private MockHttpSession sessionFor(String username, String fullName, Role role) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(AuthInterceptor.SESSION_USER,
                new SessionUser(username, fullName, username + "@careerpath.edu", role));
        return session;
    }

    private MockHttpSession studentSession() {
        return sessionFor("student", "Sinh Viên Demo", Role.STUDENT);
    }

    private MockHttpSession adminSession() {
        return sessionFor("admin", "Quản trị viên", Role.ADMIN);
    }

    private MockHttpSession consultantSession() {
        return sessionFor("an.nguyen", "Nguyễn Văn An", Role.CONSULTANT);
    }

    @Test
    void messagesResolveForBothLocales() {
        assertEquals("Trang chủ", messageSource.getMessage("nav.home", null, Locale.of("vi", "VN")));
        assertEquals("Home", messageSource.getMessage("nav.home", null, Locale.ENGLISH));
        assertEquals("Số điện thoại phải gồm 10 đến 11 chữ số.",
                messageSource.getMessage("validation.phone.pattern", null, Locale.of("vi", "VN")));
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
                .andExpect(model().attributeExists("packages", "categories"))
                .andExpect(content().string(containsString("Xây dựng lộ trình 6 tháng")))
                .andExpect(content().string(containsString("href=\"/consultation/detail/10\"")));
    }

    @Test
    void consultationDetailRenders() throws Exception {
        mockMvc.perform(get("/consultation/detail/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("consultation/detail"))
                .andExpect(model().attributeExists("pkg", "relatedPackages", "consultants", "timeSlots"));
    }

    @Test
    void languageSwitchKeepsCurrentPage() throws Exception {
        mockMvc.perform(get("/consultation/list").queryParam("lang", "en"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/consultation/list?lang=vi\"")))
                .andExpect(content().string(containsString("href=\"/consultation/list?lang=en\"")))
                .andExpect(content().string(containsString("Consultation packages")));
    }

    @Test
    void languageSwitchKeepsPathAndQueryParams() throws Exception {
        mockMvc.perform(get("/consultation/search").queryParam("keyword", "CV").queryParam("lang", "en"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(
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
    void guestBookingRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/booking/form"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login"));
    }

    @Test
    void loginPageRenders() throws Exception {
        mockMvc.perform(get("/auth/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(model().attributeExists("loginForm"));
    }

    @Test
    void loginFailsWithWrongPassword() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .param("username", "student")
                        .param("password", "sai-mat-khau"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    void loginSucceedsWithDemoAccount() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .param("username", "student")
                        .param("password", "student123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home/index"))
                .andExpect(request().sessionAttribute(AuthInterceptor.SESSION_USER, notNullValue()));
    }

    @Test
    void studentCannotOpenAdminPage() throws Exception {
        mockMvc.perform(get("/admin/report/index").session(studentSession()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/access-denied"));
    }

    @Test
    void bookingFormRendersForStudent() throws Exception {
        mockMvc.perform(get("/booking/form").session(studentSession()))
                .andExpect(status().isOk())
                .andExpect(view().name("booking/form"))
                .andExpect(model().attributeExists("bookingForm", "packages", "consultants", "timeSlots"));
    }

    @Test
    void bookingSaveKeepsDataWhenInvalid() throws Exception {
        mockMvc.perform(post("/booking/save").session(studentSession()))
                .andExpect(status().isOk())
                .andExpect(view().name("booking/form"))
                .andExpect(model().attributeHasFieldErrors("bookingForm", "fullName", "email", "phone"));
    }

    @Test
    void bookingSaveRedirectsWhenValid() throws Exception {
        mockMvc.perform(post("/booking/save")
                        .session(studentSession())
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
    void bookingListAndMyPackagesRender() throws Exception {
        mockMvc.perform(get("/booking/list").session(studentSession()))
                .andExpect(status().isOk())
                .andExpect(view().name("booking/list"))
                .andExpect(model().attributeExists("bookings"));

        mockMvc.perform(get("/booking/my-packages").session(studentSession()))
                .andExpect(status().isOk())
                .andExpect(view().name("booking/my-packages"))
                .andExpect(model().attributeExists("packages"));
    }

    @Test
    void guestCanUseCartThenMustLoginToCheckout() throws Exception {
        MvcResult addResult = mockMvc.perform(get("/cart/add/1")
                        .param("consultantId", "1")
                        .param("preferredDate", LocalDate.now().plusDays(3).toString())
                        .param("preferredTime", "09:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart/index"))
                .andReturn();

        MockHttpSession cartSession = (MockHttpSession) addResult.getRequest().getSession(false);
        mockMvc.perform(get("/cart/index").session(cartSession))
                .andExpect(status().isOk())
                .andExpect(view().name("cart/index"))
                .andExpect(model().attributeExists("lines", "total"));

        mockMvc.perform(get("/booking/checkout").session(cartSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login"));
    }

    @Test
    void signUpPageRenders() throws Exception {
        mockMvc.perform(get("/account/sign-up"))
                .andExpect(status().isOk())
                .andExpect(view().name("account/sign-up"))
                .andExpect(model().attributeExists("signUpForm"));
    }

    @Test
    void forgotPasswordPageRenders() throws Exception {
        mockMvc.perform(get("/account/forgot-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("account/forgot-password"))
                .andExpect(model().attributeExists("forgotPasswordForm"));
    }

    @Test
    void profileAndChangePasswordRenderForStudent() throws Exception {
        mockMvc.perform(get("/account/profile").session(studentSession()))
                .andExpect(status().isOk())
                .andExpect(view().name("account/profile"))
                .andExpect(model().attributeExists("profileForm", "account"));

        mockMvc.perform(get("/account/change-password").session(studentSession()))
                .andExpect(status().isOk())
                .andExpect(view().name("account/change-password"))
                .andExpect(model().attributeExists("changePasswordForm"));
    }

    @Test
    void consultantScheduleRendersForConsultant() throws Exception {
        mockMvc.perform(get("/consultant/schedule/index").session(consultantSession()))
                .andExpect(status().isOk())
                .andExpect(view().name("consultant/schedule/list"))
                .andExpect(model().attributeExists("consultant", "details"));
    }

    @Test
    void adminPagesRender() throws Exception {
        MockHttpSession admin = adminSession();
        mockMvc.perform(get("/admin/report/index").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/report/index"))
                .andExpect(model().attributeExists("revenueByCategory", "topCustomers", "topConsultants",
                        "totalBookings", "totalRevenue", "statusCounts"));

        mockMvc.perform(get("/admin/category/index").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/category/list"));

        mockMvc.perform(get("/admin/package/index").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/package/list"));

        mockMvc.perform(get("/admin/consultant/index").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/consultant/list"));

        mockMvc.perform(get("/admin/account/index").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/account/list"));

        mockMvc.perform(get("/admin/booking/index").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/booking/list"));

        mockMvc.perform(get("/admin/booking/detail/1").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/booking/detail"));
    }

    @Test
    void adminCanCreateAndDeleteCategory() throws Exception {
        MockHttpSession admin = adminSession();
        mockMvc.perform(post("/admin/category/create").session(admin)
                        .param("id", "CAT99")
                        .param("name", "Loại tư vấn kiểm thử"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/category/index"));

        mockMvc.perform(get("/admin/category/index").session(admin))
                .andExpect(content().string(containsString("Loại tư vấn kiểm thử")));

        mockMvc.perform(get("/admin/category/delete/CAT99").session(admin))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/category/index"));
    }

    @Test
    void adminFormPagesRender() throws Exception {
        MockHttpSession admin = adminSession();

        mockMvc.perform(get("/admin/category/create").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/category/form"))
                .andExpect(model().attributeExists("category"));

        mockMvc.perform(get("/admin/category/edit/CAT01").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/category/form"))
                .andExpect(model().attribute("editing", true));

        mockMvc.perform(get("/admin/package/create").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/package/form"))
                .andExpect(model().attributeExists("packageForm", "categories", "consultants"));

        mockMvc.perform(get("/admin/package/edit/1").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/package/form"))
                .andExpect(model().attribute("editing", true));

        mockMvc.perform(get("/admin/consultant/create").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/consultant/form"));

        mockMvc.perform(get("/admin/consultant/edit/1").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/consultant/form"))
                .andExpect(model().attribute("editing", true));

        mockMvc.perform(get("/admin/account/create").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/account/form"));

        mockMvc.perform(get("/admin/account/edit/student").session(admin))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/account/form"))
                .andExpect(model().attribute("editing", true));
    }

    @Test
    void studentCanCheckoutCartAndCartIsCleared() throws Exception {
        MvcResult addResult = mockMvc.perform(get("/cart/add/1")
                        .param("consultantId", "1")
                        .param("preferredDate", LocalDate.now().plusDays(5).toString())
                        .param("preferredTime", "13:30"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        MockHttpSession session = (MockHttpSession) addResult.getRequest().getSession(false);
        session.setAttribute(AuthInterceptor.SESSION_USER,
                new SessionUser("student", "Sinh Viên Demo", "student@student.edu.vn", Role.STUDENT));

        mockMvc.perform(get("/booking/checkout").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("booking/checkout"))
                .andExpect(model().attributeExists("checkoutForm", "lines", "total"));

        mockMvc.perform(post("/booking/checkout")
                        .session(session)
                        .param("note", "Thanh toán giỏ hàng kiểm thử"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/booking/list"));

        mockMvc.perform(get("/cart/index").session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("lines", org.hamcrest.Matchers.empty()));
    }

    @Test
    void adminCanUpdateBookingStatus() throws Exception {
        mockMvc.perform(post("/admin/booking/status").session(adminSession())
                        .param("id", "3")
                        .param("status", "CONFIRMED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/booking/detail/3"));

        mockMvc.perform(get("/admin/booking/detail/3").session(adminSession()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CONFIRMED")));
    }

    @Test
    void systemStatusReturnsText() throws Exception {
        mockMvc.perform(get("/system/status"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CareerPath Booking Portal")));
    }
}
