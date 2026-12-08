package com.buzzingjava;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.buzzingjava.config.SiteProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LandingPageApplicationTests {
    @Autowired MockMvc mockMvc;
    @Autowired SiteProperties site;

    @Test
    void reportsApplicationHealth() throws Exception {
        mockMvc.perform(get("/actuator/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"))
            .andExpect(jsonPath("$.components").doesNotExist());
    }

    @Test
    void rendersPublicPages() throws Exception {
        for (String path : List.of("/", "/java-in-30-years/", "/buzzwords/",
                "/answers/", "/book/", "/notes/", "/privacy-policy", "/terms-of-service")) {
            mockMvc.perform(get(path)).andExpect(status().isOk());
        }
    }

    @Test
    void homepageUsesNeutralPersonAndWebSiteJsonLd() throws Exception {
        String html = mockMvc.perform(get("/")).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        List<JsonNode> entities = structuredData(html);
        assertThat(entities).anyMatch(node -> node.path("@type").asText().equals("Person"));
        assertThat(entities).anyMatch(node -> node.path("@type").asText().equals("WebSite"));
        assertThat(entities).noneMatch(node -> node.path("@type").asText().equals("Organization"));
        assertThat(entities).noneMatch(node -> node.path("@type").asText().equals("Book"));
        assertThat(entities).noneMatch(node -> node.path("@type").asText().equals("Event"));
        assertThat(html)
            .contains("BuzzingJava", "data-theme-toggle", "Stay on the list.",
                "Sun Certified Java Programmer", "credential-java-5",
                "/java-in-30-years/#java-2004")
            .doesNotContain("40M Events/Day", "350+ Members", "Until launch",
                "book-cover-hero", "The Hidden Reason Java");
    }

    @Test
    void samplePreviewRouteIsIndexable() throws Exception {
        String html = mockMvc.perform(get("/book-preview/")).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        assertThat(html).contains("index, follow", "rel=\"canonical\" href=\"https://buzzingjava.com/book-preview/\"");
    }

    @Test
    void loadsNeutralConfigurationAndFlags() {
        assertThat(site.book().title()).isEqualTo("BuzzingJava");
        assertThat(site.book().subtitle()).isEmpty();
        assertThat(site.cta().mode()).isEqualTo("waitlist");
        assertThat(site.cta().label()).isEqualTo("Get the Free Chapter + Launch Price");
        assertThat(site.cta().nonFormLabel()).isEqualTo("Join the waitlist");
        assertThat(site.flags().sampleChapterLive()).isFalse();
        assertThat(site.flags().bookTitleRevealed()).isFalse();
        assertThat(site.flags().publicationDateShown()).isFalse();
        assertThat(site.flags().quizEnabled()).isFalse();
        assertThat(site.freebie().enabled()).isFalse();
        assertThat(site.launchEvent().enabled()).isFalse();
        assertThat(site.answers()).hasSizeGreaterThanOrEqualTo(15);
        assertThat(site.buzzwords()).hasSize(10);
        assertThat(site.perks()).hasSize(2);
        assertThat(site.organization().sameAs()).hasSize(4);
    }

    @Test
    void waitlistApiReturnsCountAndSuccess() throws Exception {
        mockMvc.perform(get("/api/waitlist/count"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.count").value(0));
        mockMvc.perform(post("/api/waitlist")
                .contentType("application/json")
                .content("{\"name\":\"Test Builder\",\"email\":\"builder@example.com\",\"party\":\"Online\",\"privacyConsent\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("You are on the list!"));
    }

    private List<JsonNode> structuredData(String html) throws Exception {
        Matcher matcher = Pattern.compile(
            "<script type=\"application/ld\\+json\">(.*?)</script>", Pattern.DOTALL).matcher(html);
        List<JsonNode> entities = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        while (matcher.find()) entities.add(mapper.readTree(matcher.group(1)));
        return entities;
    }
}
