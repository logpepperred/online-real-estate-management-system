package com.realestate;

import com.realestate.config.DatabaseConfig;
import com.realestate.dao.AppointmentDao;
import com.realestate.dao.PropertyDao;
import com.realestate.dao.PropertyInquiryDao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RealEstateApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DatabaseConfig databaseConfig;

    @Autowired
    private PropertyDao propertyDao;

    @Autowired
    private PropertyInquiryDao inquiryDao;

    @Autowired
    private AppointmentDao appointmentDao;

    @Test
    void databaseConnectivityShouldSucceed() {
        Map<String, Object> health = databaseConfig.verifyConnection();
        assertThat(health.get("connected")).isEqualTo(true);
        assertThat(health.get("databaseProduct")).isNotNull();
    }

    @Test
    void standaloneSchemaSqlShouldExecuteCleanly() throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:h2:mem:schema_verify;DB_CLOSE_DELAY=-1", "sa", "")) {
            ScriptUtils.executeSqlScript(conn, new FileSystemResource("database/schema.sql"));
        }
    }

    @Test
    void jdbcDaoOperationsShouldReadAndWriteViaPreparedStatement() throws Exception {
        List<Map<String, Object>> filtered = propertyDao.findPropertiesByPriceRange(1000.0, 4000.0);
        assertThat(filtered).isNotEmpty();

        Map<String, Object> summary = propertyDao.getFinancialSummaryJdbc();
        assertThat(((Number) summary.get("totalCount")).longValue()).isGreaterThan(0L);

        long inquiryId = inquiryDao.save(1L, null, "Test Visitor", "visitor@example.com",
                "+15551234567", "JDBC Test Inquiry", "Checking JDBC PreparedStatement insert.", "PROPERTY");
        assertThat(inquiryId).isGreaterThan(0L);
        assertThat(inquiryDao.updateStatus(inquiryId, "CONTACTED")).isTrue();

        long apptId = appointmentDao.save(1L, null, 2L, "Tour Visitor", "tour@example.com",
                "+15557654321", LocalDate.now().plusDays(2), "11:00 AM - 11:45 AM", "Test tour");
        assertThat(apptId).isGreaterThan(0L);
        assertThat(appointmentDao.updateStatus(apptId, "CONFIRMED")).isTrue();
    }

    @Test
    void publicPagesAndJdbcApiEndpointsShouldRespondOk() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));

        mockMvc.perform(get("/properties"))
                .andExpect(status().isOk())
                .andExpect(view().name("properties"));

        mockMvc.perform(get("/properties/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("property-detail"));

        mockMvc.perform(get("/api/jdbc/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.connected").value(true));

        mockMvc.perform(get("/api/jdbc/filter").param("min", "1000").param("max", "3500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void contactAndPropertyFormsShouldPersistAndRedirect() throws Exception {
        mockMvc.perform(post("/contact")
                        .with(csrf())
                        .param("senderName", "Integration Tester")
                        .param("senderEmail", "tester@example.com")
                        .param("senderPhone", "+1 555-222-3333")
                        .param("subject", "General Test")
                        .param("message", "Testing end-to-end contact form submission to database."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/#contact"));

        mockMvc.perform(post("/properties/1/inquire")
                        .with(csrf())
                        .param("senderName", "Prospect Renter")
                        .param("senderEmail", "renter@example.com")
                        .param("message", "Is covered parking included with this apartment?"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/properties/1#inquiry-panel"));

        mockMvc.perform(post("/properties/1/appointments")
                        .with(csrf())
                        .param("visitorName", "Tour Guest")
                        .param("visitorEmail", "guest@example.com")
                        .param("appointmentDate", LocalDate.now().plusDays(4).toString())
                        .param("timeSlot", "02:00 PM - 02:45 PM"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/properties/1#tour-panel"));
    }

    @Test
    @WithMockUser(username = "admin@realestate.com", roles = {"ADMIN"})
    void adminInquiriesPageShouldBeAccessibleToAdmin() throws Exception {
        mockMvc.perform(get("/admin/inquiries"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/inquiries"));
    }

    @Test
    @WithMockUser(username = "manager@realestate.com", roles = {"PROPERTY_MANAGER"})
    void managerInquiriesPageShouldBeAccessibleToManager() throws Exception {
        mockMvc.perform(get("/manager/inquiries"))
                .andExpect(status().isOk())
                .andExpect(view().name("manager/inquiries"));
    }
}
