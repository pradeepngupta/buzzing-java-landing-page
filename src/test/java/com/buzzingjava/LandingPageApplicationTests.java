package com.buzzingjava;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.buzzingjava.config.SiteProperties;
import com.buzzingjava.notes.NotesSnapshotService;
import com.buzzingjava.web.BookPreviewContent;
import com.buzzingjava.web.FurtherReadingHelper;
import com.buzzingjava.web.LandingPageController;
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
import org.springframework.http.HttpStatus;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LandingPageApplicationTests {
    @Autowired MockMvc mockMvc;
    @Autowired SiteProperties site;
    @Autowired NotesSnapshotService notesSnapshotService;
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
        assertThat(entries).hasSize(17)
            .allSatisfy(jep -> assertThat(jep.status())
                .isIn("Final", "Product feature", "Default", "Removed"));
        assertThat(entries).anySatisfy(jep -> {
            assertThat(jep.number()).isEqualTo("472");
            assertThat(jep.jdkVersion()).isEqualTo("24");
            assertThat(jep.status()).isEqualTo("Final");
        });
        assertThat(html.split("class=\"jep-entry\"", -1)).hasSize(18);
        assertThat(html)
            .contains("Recent JEPs, read through the buzzwords",
                "JEP 444: Virtual Threads", "JDK 27 · Default",
                "<strong>Stable:</strong>", "<strong>Change:</strong>", "<strong>Verify:</strong>",
                "https://openjdk.org/jeps/534", "https://openjdk.org/jeps/486",
                "JEP 512: Compact Source Files and Instance Main Methods",
                "JEP 527: Post-Quantum Hybrid Key Exchange for TLS 1.3",
                "JEP 503: Remove the 32-bit x86 Port",
                "JEP 515: Ahead-of-Time Method Profiling",
                "JEP 513: Flexible Constructor Bodies",
                "JDK 24 · Final",
                "href=\"java-8-to-25/\"", "No JEP in this range maps directly to:",
                "<span>Failure Is the Baseline</span>")
            .doesNotContain("VERIFY:", "No recent JEP maps here.",
                "href=\"jeps/#buzzword-failure\"", "id=\"buzzword-failure\"",
                "Closed / Delivered");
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
        assertThat(site.furtherReading()).hasSize(6);
        assertThat(site.furtherReading().stream().map(SiteProperties.FurtherReading::title).toList())
            .containsExactly(
                "The 40 GB Lie in Your Java 27 Upgrade Plan",
                "Java Is Memory-Safe. Java4Shell Didn't Care.",
                "I Memorized Java in 2005. It Took Me 21 Years to Understand It.",
                "A Plan, a Plot Twist, and a Month of Silence",
                "The Programming Language Everyone Underestimates",
                "Your “Simple” System Design Is Probably Why It Fails in Production Systems");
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
                "FAQs", "Java Timeline", "Upgrade guide", "Start with a reference page",
                "JDK changes, read through the buzzwords",
                "The plan changed:", "book/#what-changed", "href=\"author/\"",
                "Join the waitlist",
                "BuzzingJava is a reference library on Java, and the home of a book in progress about trusted, long-lived software.")
            .doesNotContain("40M Events/Day", "350+ Members", "Until launch", "02 / Stay in touch",
                "book-cover-hero", "The Hidden Reason Java",
                "Sun Certified Java Programmer", "hero-art");
        assertThat(html.split("From Java 8 to 25", -1)).hasSize(2);
        assertThat(html.indexOf("id=\"waitlist-form\""))
            .isLessThan(html.indexOf("Start with a reference page"));
        assertThat(html.indexOf("What to expect"))
            .isLessThan(html.indexOf("id=\"waitlist-form\""));
        assertThat(html.indexOf("Start with a reference page"))
            .isLessThan(html.indexOf("The author"));
    }

    @Test
    void bookChangeAnchorAndAuthorCredibilityAreAvailable() throws Exception {
        String book = mockMvc.perform(get("/book/?utm_source=qr&utm_medium=manuscript&utm_campaign=book-launch"))
            .andExpect(status().isOk())
            .andExpect(header().doesNotExist("Location"))
            .andReturn().getResponse().getContentAsString();
        assertThat(book).contains("id=\"what-changed\"", "id=\"waitlist-form\"",
            "Part 1: The Original Promises", "Chapter 1: Java&#39;s Enduring Buzz",
            "Java developers and technical leads who maintain production applications, and engineers earlier in their careers who want the reasoning behind the platform.")
            .doesNotContain("<ol class=\"outline-list\">");
        assertThat(book).contains(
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
                "Roles and dates on LinkedIn", "Portrait of Pradeep Gupta",
                "width=\"180\" height=\"240\"",
                "Beyond the Code: Performance, Quality",
                "Every Java Object Pays a Tax", "Andersen IT Community with Bangalore Java User Group",
                "2026-11-28", "Location:</strong> <span>Bengaluru</span>",
                "Watch the talk on YouTube", "https://breakpoints-of-a-career.vercel.app",
                "Views expressed are the author's own.",
                "Beyond the Stack Now on Substack", "aria-label=\"Social contacts\"",
                "aria-label=\"LinkedIn\"", "aria-label=\"X\"", "aria-label=\"GitHub\"",
                "aria-label=\"Substack\"", "class=\"author-social-icon\"",
                "https://substack.com/@pradgupt")
            .doesNotContain("VERIFY:", "worksFor", "Elsewhere", "Godrej Capital",
                "IBM", "Cisco", "JPMorgan Chase", "<p class=\"employer-list\">");
        assertThat(author).contains("He works in financial services and writes the Beyond the Stack Now newsletter on Java and production systems. The book in progress asks what makes software stay understandable and dependable for years.");
        assertThat(author.indexOf("Professional experience"))
            .isLessThan(author.indexOf("Roles and dates on LinkedIn"));
        assertThat(author.indexOf("<h2 id=\"writing-title\">Writing</h2>"))
            .isLessThan(author.indexOf("<p class=\"author-disclaimer\">"));
        assertThat(author.indexOf("<p class=\"author-disclaimer\">"))
            .isLessThan(author.indexOf("<nav class=\"author-social-grid\""));
        int socialStart = author.indexOf("<nav class=\"author-social-grid\"");
        int socialEnd = author.indexOf("</nav>", socialStart) + "</nav>".length();
        String socialLinks = author.substring(socialStart, socialEnd);
        assertThat(socialLinks)
            .doesNotContain(">LinkedIn</a>", ">X</a>", ">GitHub</a>", ">Substack</a>", "fill=\"#", "stroke=\"#");
        assertThat(socialLinks).contains("fill=\"currentColor\"", "fill-rule=\"evenodd\"");
        assertThat(socialLinks.split("class=\"author-social-icon\"", -1)).hasSize(5);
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
    void sampleRoutesRemain404WhenEnabledButContentFilesAreMissing() {
        SiteProperties properties = withSampleChapterFlag(true);
        BookPreviewContent content = new BookPreviewContent();
        assertThat(content.resourceExists("content/sample-chapter.md")).isFalse();
        assertThat(content.resourceExists("content/change-is-the-only-constant.md")).isFalse();
        LandingPageController controller = new LandingPageController(
                properties, content, notesSnapshotService);

        assertNotFound(() -> controller.bookPreview(new ExtendedModelMap()));
        assertNotFound(() -> controller.changeIsTheOnlyConstantPreview(new ExtendedModelMap()));
        assertNotFound(() -> controller.sampleChapterTwoRedirect(new ExtendedModelMap()));
    }

    private SiteProperties withSampleChapterFlag(boolean enabled) {
        SiteProperties.Flags flags = site.flags();
        return new SiteProperties(site.book(), site.cta(),
                new SiteProperties.Flags(flags.publisherNamed(), flags.publicationDateShown(),
                        flags.buyLinksShown(), flags.bookTitleRevealed(), enabled,
                        flags.extraSampleChaptersShown(), flags.quizEnabled()),
                site.waitlist(), site.freebie(), site.credibility(), site.perks(), site.seo(),
                site.organization(), site.launchEvent(), site.apiBase(), site.author(),
                site.timelineLastVerified(), site.upgradeGuideLastVerified(), site.pageLastModified(),
                site.timeline(), site.timelineSections(), site.ltsReleases(), site.javaEeReleases(),
                site.javaMeReleases(), site.timelineSources(), site.buzzwords(), site.answers(),
                site.jepGroups(), site.furtherReading(), site.chapters(), site.landingSlots());
    }

    private void assertNotFound(org.assertj.core.api.ThrowableAssert.ThrowingCallable operation) {
        assertThatThrownBy(operation)
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(exception -> assertThat(((ResponseStatusException) exception).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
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
    void requestedPagesUseTheUpdatedDateWithoutChangingVerificationDates() {
        for (String page : List.of("home", "book", "buzzwords", "answers", "upgrade-guide", "notes")) {
            assertThat(site.pageLastModified().get(page)).as("last modified for %s", page)
                .isEqualTo("2026-12-15");
        }
        assertThat(site.timelineLastVerified()).isEqualTo("2026-12-14");
        assertThat(site.upgradeGuideLastVerified()).isEqualTo("2026-12-11");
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
        assertThat(answersHtml)
            .contains("<title>Java FAQs: Questions Answered Directly | BuzzingJava</title>",
                "<h1>Java FAQs</h1>", "Fourteen answers about Java compatibility");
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
        JsonNode faqBreadcrumb = structuredData(answersHtml).stream()
            .filter(node -> node.path("@type").asText().equals("BreadcrumbList"))
            .findFirst().orElseThrow();
        assertThat(faqBreadcrumb.path("itemListElement").get(1).path("name").asText())
            .isEqualTo("FAQs");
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
        SiteProperties.Answer simpleAnswer = site.answers().stream()
            .filter(answer -> answer.slug().equals("simple-is-hard"))
            .findFirst().orElseThrow();
        assertThat(simpleAnswer.answer())
            .contains("pointer arithmetic", "manual memory management",
                "explicit boundaries", "resource lifetimes", "failure handling");
        SiteProperties.Answer upgradeAnswer = site.answers().stream()
            .filter(answer -> answer.slug().equals("upgrading-safely"))
            .findFirst().orElseThrow();
        assertThat(upgradeAnswer.relatedLabelSecondary()).isEqualTo("JEPs");
        assertThat(upgradeAnswer.relatedUrlSecondary()).isEqualTo("jeps/");
    }

    @Test
    void notesUseEditorialLeadAndFormattedPublicationDates() throws Exception {
        String html = mockMvc.perform(get("/notes/")).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        assertThat(html)
            .contains("Essays on Java, the JDK and production systems from the Beyond the Stack Now newsletter.",
                "datetime=\"2026-12-10\">Dec 10, 2026</time>");
    }

    @Test
    void timelineAndFaqsUseRenamedBreadcrumbLabels() throws Exception {
        String timeline = mockMvc.perform(get("/java-in-30-years/")).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        assertThat(timeline)
            .contains("<h1>Java Timeline: 30 Years of Releases and LTS Versions</h1>")
            .contains("aria-current=\"page\">Java Timeline</span>")
            .contains("Last verified: <time datetime=\"2026-12-14\">December 14, 2026</time>");
        JsonNode timelineBreadcrumb = structuredData(timeline).stream()
            .filter(node -> node.path("@type").asText().equals("BreadcrumbList"))
            .findFirst().orElseThrow();
        assertThat(timelineBreadcrumb.path("itemListElement").get(1).path("name").asText())
            .isEqualTo("Java Timeline");
    }

    @Test
    void employerNamesAreNotRenderedInPageContentOrStructuredData() throws Exception {
        List<String> employers = List.of("IBM", "Cisco", "JPMorgan Chase");
        for (String path : List.of("/", "/book/", "/author/", "/buzzwords/", "/answers/",
                "/java-in-30-years/", "/java-editions/", "/jeps/", "/java-8-to-25/", "/notes/")) {
            String html = mockMvc.perform(get(path)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
            assertThat(html).doesNotContain(employers.toArray(String[]::new));
            assertThat(structuredData(html).toString()).doesNotContain(employers.toArray(String[]::new));
        }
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
