package com.buzzingjava;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.buzzingjava.config.SiteProperties;
import com.buzzingjava.web.FurtherReadingHelper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
    private final FurtherReadingHelper furtherReadingHelper = new FurtherReadingHelper();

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
                "/java-editions/", "/answers/", "/book/", "/notes/", "/quiz/",
                "/author/", "/jeps/", "/java-8-to-25/", "/privacy-policy", "/terms-of-service")) {
            mockMvc.perform(get(path)).andExpect(status().isOk());
        }
    }

    @Test
    void jepPageGroupsVerifiedChangesAndUsesPlainStatusLabels() throws Exception {
        String html = mockMvc.perform(get("/jeps/"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        List<SiteProperties.Jep> entries = site.jepGroups().stream()
            .flatMap(group -> group.entries().stream()).toList();
        assertThat(site.jepGroups()).hasSize(10);
        assertThat(entries).hasSize(15)
            .allSatisfy(jep -> assertThat(jep.status())
                .isIn("Final", "Product feature", "Default", "Removed"));
        assertThat(html.split("class=\"jep-entry\"", -1)).hasSize(16);
        assertThat(html)
            .contains("Recent JEPs, read through the buzzwords",
                "JEP 444: Virtual Threads", "JDK 27 · Default",
                "<strong>Stable:</strong>", "<strong>Change:</strong>", "<strong>Verify:</strong>",
                "https://openjdk.org/jeps/534", "https://openjdk.org/jeps/486",
                "JEP 512: Compact Source Files and Instance Main Methods",
                "JEP 527: Post-Quantum Hybrid Key Exchange for TLS 1.3",
                "href=\"java-8-to-25/\"", "No recent JEP maps here.")
            .doesNotContain("VERIFY:", "Closed / Delivered");
        assertThat(structuredData(html))
            .noneMatch(node -> node.path("@type").asText().equals("FAQPage"));
    }

    @Test
    void upgradeGuideCoversOnlyTheFourRequestedLtsJumps() throws Exception {
        String html = mockMvc.perform(get("/java-8-to-25/"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        assertThat(html)
            .contains("id=\"java-8-to-11\"", "id=\"java-11-to-17\"",
                "id=\"java-17-to-21\"", "id=\"java-21-to-25\"",
                "jdeps --jdk-internals", "jdeprscan --release 11",
                "jdeprscan --release 17", "jdeprscan --release 21",
                "jdeprscan --release 25", "JEP 403", "JEP 451",
                "javax.*", "jakarta.*", "Spring Boot 3",
                "docs.openrewrite.org/recipes/java/migrate/java8tojava11",
                "docs.openrewrite.org/recipes/java/migrate/upgradetojava17",
                "docs.openrewrite.org/recipes/java/migrate/upgradetojava21",
                "docs.openrewrite.org/recipes/java/migrate/upgradetojava25",
                "JEP 372 removed the Nashorn JavaScript engine",
                "JEP 407 removed RMI Activation",
                "JEP 400 made UTF-8 the default charset in JDK 18",
                "Last verified:")
            .doesNotContain("href=\"java-17/\"", "href=\"java-21/\"", "VERIFY:");
    }

    @Test
    void furtherReadingStartsEmptyAndTrackingPreservesExistingQueryAndFragment() {
        assertThat(site.furtherReading()).isEmpty();
        assertThat(furtherReadingHelper.forPage(site, "notes")).isEmpty();
        assertThat(furtherReadingHelper.trackedUrl(
                "https://beyondthestacknow.substack.com/p/verified-post?ref=archive&utm_source=old#java"))
            .isEqualTo("https://beyondthestacknow.substack.com/p/verified-post?ref=archive"
                + "&utm_source=buzzingjava&utm_medium=site&utm_campaign=further-reading#java");
        assertThat(furtherReadingHelper.trackedUrl(
                "https://beyondthestacknow.substack.com/p/verified-post", "notes"))
            .endsWith("utm_source=buzzingjava&utm_medium=site&utm_campaign=notes");
    }

    @Test
    void configuredNewsletterArticlesAppearOnNoMoreThanThreePages() {
        assertThat(site.furtherReading()).allSatisfy(article -> {
            assertThat(article.title()).isNotBlank();
            assertThat(article.url()).startsWith("https://");
            assertThat(article.reason()).isNotBlank();
            assertThat(article.reason()).doesNotContain("\n", "\r");
            assertThat(article.pages()).isNotEmpty().hasSizeLessThanOrEqualTo(3);
        });
        for (String page : List.of("home", "book", "author", "timeline", "buzzwords",
                "answers", "jeps", "upgrades", "notes")) {
            assertThat(furtherReadingHelper.forPage(site, page)).hasSizeLessThanOrEqualTo(3);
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
                "Toggle navigation", "footer-groups", "The Book",
                "Answers", "Timeline", "Upgrade guide",
                "The plan changed:", "book/#what-changed", "href=\"author/\"",
                "Join the waitlist",
                "BuzzingJava is a reference library on Java, and the home of a book in progress about trusted, long-lived software.")
            .doesNotContain("40M Events/Day", "350+ Members", "Until launch",
                "book-cover-hero", "The Hidden Reason Java",
                "Sun Certified Java Programmer", "hero-art");
        assertThat(html.indexOf("id=\"waitlist-form\""))
            .isLessThan(html.indexOf("Five reference pages"));
        assertThat(html.indexOf("What to expect"))
            .isLessThan(html.indexOf("id=\"waitlist-form\""));
        assertThat(html.indexOf("Five reference pages"))
            .isLessThan(html.indexOf("The author"));
    }

    @Test
    void bookChangeAnchorAndAuthorCredibilityAreAvailable() throws Exception {
        String book = mockMvc.perform(get("/book/?utm_source=qr&utm_medium=manuscript&utm_campaign=book-launch"))
            .andExpect(status().isOk())
            .andExpect(header().doesNotExist("Location"))
            .andReturn().getResponse().getContentAsString();
        assertThat(book).contains("id=\"what-changed\"", "id=\"waitlist-form\"",
            "Appendix A: Major Inflection Points in Java&#39;s Evolution",
            "Appendix B: The Buzzwords as a Decision Framework",
            "Appendix C: Production Readiness Checklist for Java Systems",
            "Appendix D: Upgrade Strategy Without Panic");
        String author = mockMvc.perform(get("/author/")).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        assertThat(author)
            .contains("Java 1.3 (2000) through Java 25 (2025)",
                "Sun Certified Java Programmer, Java 5 (earned 2006)",
                "AWS Certified Cloud Practitioner", "HashiCorp Certified: Terraform Associate",
                "3,800+ LinkedIn followers, writing on LinkedIn and Substack",
                "Author of the ebook Breakpoints of a Career", "Professional experience",
                "IBM", "Cisco", "JPMorgan Chase", "Portrait of Pradeep Gupta",
                "width=\"683\" height=\"911\"",
                "Beyond the Code: Performance, Quality",
                "Every Java Object Pays a Tax", "Andersen IT Community with Bangalore Java User Group",
                "2026-11-28", "Location:</strong> <span>Bengaluru</span>",
                "Watch the talk on YouTube", "https://breakpoints-of-a-career.vercel.app",
                "Views expressed are the author's own.",
                "Beyond the Stack Now on Substack", "aria-label=\"Social contacts\"",
                "https://substack.com/@pradgupt")
            .doesNotContain("VERIFY:", "worksFor", "Elsewhere", "Godrej Capital");
        assertThat(author.split("href=\"https://substack.com/@pradgupt\"", -1)).hasSize(2);
        assertThat(structuredData(author))
            .filteredOn(node -> node.path("@type").asText().equals("Person"))
            .singleElement()
            .satisfies(node -> assertThat(node.path("sameAs").isArray()).isTrue())
            .satisfies(node -> assertThat(node.path("knowsAbout").isArray()).isTrue())
            .satisfies(node -> assertThat(node.has("worksFor")).isFalse());
    }

    @Test
    void samplePreviewRoutesAreDormantUntilFlagIsEnabled() throws Exception {
        mockMvc.perform(get("/book-preview/")).andExpect(status().isNotFound());
        mockMvc.perform(get("/book-preview/change-is-the-only-constant/")).andExpect(status().isNotFound());
        mockMvc.perform(get("/sample-chapter-2/")).andExpect(status().isNotFound());
    }

    @Test
    void answersPageDoesNotSuppressReferrers() throws Exception {
        mockMvc.perform(get("/answers/"))
            .andExpect(status().isOk())
            .andExpect(header().doesNotExist("Referrer-Policy"));
    }

    @Test
    void sharedHeadPreservesNoindexAndRedirectMetadata() throws Exception {
        String quiz = mockMvc.perform(get("/quiz/")).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        assertThat(quiz)
            .contains("name=\"robots\" content=\"noindex, nofollow\"",
                "rel=\"canonical\" href=\"https://buzzingjava.com/quiz/\"",
                "https://analytics.buzzingjava.com/script.js");

    }

    @Test
    void loadsNeutralConfigurationAndFlags() {
        assertThat(site.book().title()).isEqualTo("BuzzingJava");
        assertThat(site.book().subtitle()).isEmpty();
        assertThat(site.cta().mode()).isEqualTo("waitlist");
        assertThat(site.cta().label()).isEqualTo("Join the waitlist");
        assertThat(site.cta().nonFormLabel()).isEqualTo("Join the waitlist");
        assertThat(site.flags().sampleChapterLive()).isFalse();
        assertThat(site.flags().bookTitleRevealed()).isFalse();
        assertThat(site.flags().publicationDateShown()).isFalse();
        assertThat(site.flags().quizEnabled()).isFalse();
        assertThat(site.freebie().enabled()).isFalse();
        assertThat(site.launchEvent().enabled()).isFalse();
        assertThat(site.credibility().showEmployers()).isTrue();
        assertThat(site.credibility().employers())
            .containsExactly("IBM", "Cisco", "JPMorgan Chase");
        assertThat(site.answers()).hasSize(14);
        assertThat(site.buzzwords()).hasSize(10);
        assertThat(site.answers().stream()
                .filter(answer -> answer.buzzwordSlug() != null)
                .map(SiteProperties.Answer::buzzwordSlug).toList())
            .containsExactlyInAnyOrderElementsOf(site.buzzwords().stream()
                .map(SiteProperties.Buzzword::slug).toList());
        assertThat(site.answers().stream()
                .filter(answer -> answer.buzzwordSlug() == null)
                .map(SiteProperties.Answer::slug).toList())
            .containsExactly("why-java", "software-long-lived",
                "backward-compatibility", "upgrading-safely");
        assertThat(site.buzzwords().stream().map(SiteProperties.Buzzword::title).toList())
            .containsExactly("Simple Is Hard", "Objects and Responsibility",
                "Write Once, Run Anywhere", "Security by Default", "Failure Is the Baseline",
                "Concurrency Is Coordination", "The Myth of Interpreted vs. Compiled",
                "Performance Is a Moving Target", "Distributed Systems by Default",
                "Change Is the Only Constant");
        assertThat(site.perks()).hasSize(2);
        assertThat(site.organization().sameAs()).hasSize(4);
    }

    @Test
    void answersStructuredDataMatchesVisibleAnswersOnly() throws Exception {
        String answersHtml = mockMvc.perform(get("/answers/")).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        JsonNode faq = structuredData(answersHtml).stream()
            .filter(node -> node.path("@type").asText().equals("FAQPage"))
            .findFirst().orElseThrow();
        assertThat(faq.path("mainEntity")).hasSize(14);
        for (int index = 0; index < site.answers().size(); index++) {
            SiteProperties.Answer answer = site.answers().get(index);
            JsonNode question = faq.path("mainEntity").get(index);
            assertThat(question.path("name").asText()).isEqualTo(answer.question());
            assertThat(question.path("acceptedAnswer").path("text").asText())
                .isEqualTo(answer.answer());
            assertThat(answersHtml).contains(">" + answer.question() + "</h2>",
                org.springframework.web.util.HtmlUtils.htmlEscape(answer.answer()));
        }
        for (String path : List.of("/", "/book/", "/author/", "/buzzwords/",
                "/java-in-30-years/", "/java-editions/", "/jeps/", "/java-8-to-25/", "/notes/")) {
            String html = mockMvc.perform(get(path)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
            assertThat(structuredData(html))
                .noneMatch(node -> node.path("@type").asText().equals("FAQPage"));
        }
    }

    @Test
    void buzzwordBackLinkIsHiddenByDefaultAndCssPreservesHidden() throws Exception {
        String answers = mockMvc.perform(get("/answers/#simple-is-hard"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(answers).contains("class=\"buzzword-back-link\"")
            .contains("data-buzzword-backlink hidden>");
        String css = mockMvc.perform(get("/css/site.css")).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        assertThat(css).contains(".buzzword-back-link[hidden]{display:none}");
        assertThat(java.nio.file.Files.readString(
                java.nio.file.Path.of("src/main/resources/static/js/site.js")))
            .contains("normalizePath(buzzwordsUrl.pathname)", "document.baseURI");
    }

    @Test
    void buzzwordShortAnswersNameTheirJavaMechanisms() {
        Map<String, String> explanations = site.buzzwords().stream()
            .collect(java.util.stream.Collectors.toMap(
                SiteProperties.Buzzword::slug, SiteProperties.Buzzword::shortAnswer));
        assertThat(explanations.get("simple"))
            .contains("pointer arithmetic", "manual memory management", "system design");
        assertThat(explanations.get("objects")).contains("encapsulation");
        assertThat(explanations.get("wora")).contains("class files", "JVM specification");
        assertThat(explanations.get("security"))
            .contains("Bytecode verification", "class loading", "JEP 403", "JDK 17");
        assertThat(explanations.get("failure")).contains("exceptions", "timeouts");
        assertThat(explanations.get("concurrency")).contains("Java 5", "JEP 444", "JDK 21");
        assertThat(explanations.get("compiled")).contains("bytecode", "JIT");
        assertThat(explanations.get("performance")).contains("Garbage-collector", "JIT", "JDK releases");
        assertThat(explanations.get("distributed")).contains("latency", "duplicate", "partial success");
        assertThat(explanations.get("change")).contains("compatibility", "deprecation for removal");
    }

    @Test
    void employerNamesAreLimitedToAuthorPageAndExcludedFromStructuredData() throws Exception {
        List<String> employers = site.credibility().employers();
        for (String path : List.of("/", "/book/", "/buzzwords/", "/answers/",
                "/java-in-30-years/", "/java-editions/", "/jeps/", "/java-8-to-25/", "/notes/")) {
            String html = mockMvc.perform(get(path)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
            assertThat(html).doesNotContain(employers.toArray(String[]::new));
            assertThat(structuredData(html).toString()).doesNotContain(employers.toArray(String[]::new));
        }
        String author = mockMvc.perform(get("/author/")).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        assertThat(author).contains(employers.toArray(String[]::new));
        assertThat(structuredData(author).toString()).doesNotContain(employers.toArray(String[]::new));
    }

    @Test
    void unrevealedBookDetailsDoNotAppearInStructuredDataOrOffers() throws Exception {
        assertThat(site.flags().bookTitleRevealed()).isFalse();
        for (String path : List.of("/", "/book/", "/author/", "/answers/",
                "/buzzwords/", "/java-in-30-years/", "/java-editions/", "/jeps/",
                "/java-8-to-25/", "/notes/")) {
            String html = mockMvc.perform(get(path)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
            assertThat(structuredData(html))
                .noneMatch(node -> node.path("@type").asText().equals("Book"));
            assertThat(html).doesNotContain("Buy now", "Buy the book", "Launch price:",
                "Early chapter offer", "Free chapter download");
        }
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
