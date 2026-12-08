package com.buzzingjava;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = "buzzing-java.api-base=https://api.buzzingjava.com")
@ActiveProfiles({"test", "export"})
class StaticSiteExporterTests {
    @Test
    void exportsRedesignedSiteWithoutGatedOrOldSamplePages() throws Exception {
        assertThat(Files.exists(Path.of("dist/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/java-in-30-years/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/buzzwords/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/answers/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/book/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/notes/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/book-preview/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/privacypolicy/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/termsofservice/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/feed.xml"))).isTrue();
        assertThat(Files.exists(Path.of("dist/images/og-image.jpg"))).isTrue();

        String homepage = Files.readString(Path.of("dist/index.html"));
        assertThat(homepage)
            .contains("BuzzingJava", "<base href=\"./\">", "data-theme-toggle",
                "Java and trusted, long-lived software", "id=\"waitlist-form\"",
                "https://buzzingjava.com/images/og-image.jpg")
            .doesNotContain("Until launch", "Coming Soon", "40M Events/Day",
                "350+ Members", "book-cover-hero", "The Hidden Reason Java");
        assertThat(structuredData(homepage))
            .anyMatch(node -> node.path("@type").asText().equals("Person"))
            .anyMatch(node -> node.path("@type").asText().equals("WebSite"))
            .noneMatch(node -> node.path("@type").asText().equals("Book"))
            .noneMatch(node -> node.path("@type").asText().equals("Event"));

        String answers = Files.readString(Path.of("dist/answers/index.html"));
        assertThat(answers).contains("FAQPage", "<h1>Java questions, answered directly</h1>");

        String timeline = Files.readString(Path.of("dist/java-in-30-years/index.html"));
        assertThat(timeline)
            .contains("<table", "Oracle Java LTS releases", "March 2014", "Expected September 2027",
                "What LTS means", "Before Java (1990-95)", "The Sun era", "The Oracle era",
                "Oracle completes its acquisition of Sun", "Last verified:",
                "December 8, 2026", "Updates every March and September",
                "https://www.oracle.com/java/technologies/java-se-support-roadmap.html",
                "https://openjdk.org/jeps/444", "\"@type\":\"TechArticle\"",
                "Codename", "J2EE / Java EE", "J2ME", "Tiger", "Pradeep certified in 2006",
                "Verification note:")
            .doesNotContain("\"@type\":\"Book\"", "Verify against a primary source before relying on this detail.",
                "For long-lived software:");

        String sitemap = Files.readString(Path.of("dist/sitemap.xml"));
        assertThat(sitemap)
            .contains("https://buzzingjava.com/java-in-30-years/",
                "https://buzzingjava.com/buzzwords/",
                "https://buzzingjava.com/answers/",
                "https://buzzingjava.com/book/",
                "https://buzzingjava.com/notes/",
                "https://buzzingjava.com/book-preview/")
            .doesNotContain("change-is-the-only-constant", "sample-chapter");
        assertThat(Files.readString(Path.of("dist/book-preview/index.html")))
            .contains("name=\"robots\" content=\"index, follow\"", "rel=\"canonical\" href=\"https://buzzingjava.com/book-preview/\"");
        assertThat(Files.exists(Path.of("dist/sample-chapter-2/index.html"))).isFalse();

        String llms = Files.readString(Path.of("dist/llms.txt"));
        assertThat(llms).contains("# BuzzingJava", "https://buzzingjava.com/book-preview/")
            .doesNotContain("The Hidden Reason");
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
