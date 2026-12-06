package dev.launchpad.api.application;

import com.jayway.jsonpath.JsonPath;
import dev.launchpad.api.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ApplicationControllerTests {

    private final MockMvc mockMvc;

    @Autowired
    ApplicationControllerTests(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    private Cookie registerCookie() throws Exception {
        String email = "user-" + UUID.randomUUID() + "@test.com";
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"password123\",\"displayName\":\"Test\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return result.getResponse().getCookie("launchpad_token");
    }

    private String createApplication(Cookie cookie, String json) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/applications")
                        .cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }

    @Test
    void createAndListOwnApplication() throws Exception {
        Cookie cookie = registerCookie();
        createApplication(cookie, "{\"company\":\"Acme\",\"roleTitle\":\"Software Engineer\",\"status\":\"APPLIED\"}");

        mockMvc.perform(get("/api/applications").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].company").value("Acme"))
                .andExpect(jsonPath("$.content[0].ghosted").value(false))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void otherUserCannotSeeOrTouchMyApplication() throws Exception {
        Cookie mine = registerCookie();
        String id = createApplication(mine, "{\"company\":\"Acme\",\"roleTitle\":\"Software Engineer\"}");
        Cookie stranger = registerCookie();

        mockMvc.perform(get("/api/applications").cookie(stranger))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(0));
        mockMvc.perform(get("/api/applications/" + id).cookie(stranger))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/applications/" + id).cookie(stranger)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"company\":\"Hacked\",\"roleTitle\":\"Software Engineer\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/applications/" + id).cookie(stranger))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateThenDeleteOwnApplication() throws Exception {
        Cookie cookie = registerCookie();
        String id = createApplication(cookie, "{\"company\":\"Acme\",\"roleTitle\":\"Software Engineer\"}");

        mockMvc.perform(put("/api/applications/" + id).cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"company\":\"Acme\",\"roleTitle\":\"Software Engineer\",\"status\":\"ASSESSMENT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSESSMENT"));

        mockMvc.perform(delete("/api/applications/" + id).cookie(cookie))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/applications/" + id).cookie(cookie))
                .andExpect(status().isNotFound());
    }

    @Test
    void filtersByStatusAndSearchText() throws Exception {
        Cookie cookie = registerCookie();
        createApplication(cookie, "{\"company\":\"Acme\",\"roleTitle\":\"Software Engineer\",\"status\":\"APPLIED\"}");
        createApplication(cookie, "{\"company\":\"Globex\",\"roleTitle\":\"Backend Developer\",\"status\":\"SAVED\"}");

        mockMvc.perform(get("/api/applications").cookie(cookie).param("status", "APPLIED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].company").value("Acme"));
        mockMvc.perform(get("/api/applications").cookie(cookie).param("q", "glob"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].company").value("Globex"));
    }

    @Test
    void unauthenticatedIsRejected() throws Exception {
        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"company\":\"Acme\",\"roleTitle\":\"Software Engineer\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void createRequiresCompany() throws Exception {
        Cookie cookie = registerCookie();
        mockMvc.perform(post("/api/applications").cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roleTitle\":\"Software Engineer\"}"))
                .andExpect(status().isBadRequest());
    }
}