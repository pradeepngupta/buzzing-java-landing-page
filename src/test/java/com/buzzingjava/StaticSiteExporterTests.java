package com.buzzingjava;

import static org.assertj.core.api.Assertions.assertThat;

import com.buzzingjava.config.SiteProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = "buzzing-java.api-base=https://api.buzzingjava.com")
@ActiveProfiles({"test", "export"})
class StaticSiteExporterTests {
    @Autowired SiteProperties site;

    @Test
    void exportsRedesignedSiteWithoutGatedOrOldSamplePages() throws Exception {
        assertThat(Files.exists(Path.of("dist/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/java-in-30-years/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/buzzwords/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/answers/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/book/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/author/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/jeps/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/java-8-to-25/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/notes/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/book-preview/index.html"))).isFalse();
        assertThat(Files.exists(Path.of("dist/privacypolicy/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/termsofservice/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/feed.xml"))).isTrue();
        assertThat(Files.exists(Path.of("dist/images/og-image.jpg"))).isTrue();

        String homepage = Files.readString(Path.of("dist/index.html"));
        assertThat(homepage)
            .contains("BuzzingJava", "<base href=\"./\">", "data-theme-toggle",
                "Java and trusted, long-lived software", "id=\"waitlist-form\"",
                "footer-link-table", "The Book", "FAQs", "Java Timeline", "Upgrades &amp; Rollout",
                "https://buzzingjava.com/images/og-image.jpg",
                "https://analytics.ahrefs.com/analytics.js",
                "https://analytics.buzzingjava.com/script.js")
            .doesNotContain("Until launch", "Coming Soon", "40M Events/Day",
                "350+ Members", "book-cover-hero", "The Hidden Reason Java");
        assertThat(countOccurrences(homepage, "https://analytics.ahrefs.com/analytics.js")).isEqualTo(1);
        assertThat(countOccurrences(homepage, "https://analytics.buzzingjava.com/script.js")).isEqualTo(1);
        assertThat(countOccurrences(homepage, "<article class=\"credential\"")).isZero();
        assertThat(homepage)
            .contains("The plan changed:", "book/#what-changed", "href=\"author/\"")
            .doesNotContain("IBM →", "Cisco", "JPMorgan Chase",
                "Sun Certified Java Programmer",
                "3,800+ LinkedIn followers", "countdown", "FAQPage",
                "Java’s Enduring Buzz", "Free Sample Chapter", "hero-art");
        String footer = homepage.substring(homepage.indexOf("<footer"));
        assertThat(footer)
            .contains("The Book", "FAQs", "Author", "Notes", "LinkedIn",
                "Java Timeline", "Buzzwords", "JEPs", "Upgrades &amp; Rollout",
                "Terms of Service", "Privacy Policy", "https://beyondthestacknow.substack.com")
            .doesNotContain("<th");
        String primaryNav = homepage.substring(homepage.indexOf("<nav class=\"primary-nav\""),
            homepage.indexOf("</nav>", homepage.indexOf("<nav class=\"primary-nav\"")));
        assertThat(primaryNav.indexOf(">Book</a>"))
            .isLessThan(primaryNav.indexOf(">FAQs</a>"))
            .isLessThan(primaryNav.indexOf(">Reference</summary>"));
        String referenceNav = primaryNav.substring(primaryNav.indexOf("<details class=\"reference-menu\""));
        assertThat(referenceNav).contains(">Java Timeline</a>").doesNotContain("answers/");
        assertThat(structuredData(homepage))
            .anyMatch(node -> node.path("@type").asText().equals("Person"))
            .anyMatch(node -> node.path("@type").asText().equals("WebSite"))
            .noneMatch(node -> node.path("@type").asText().equals("Book"))
            .noneMatch(node -> node.path("@type").asText().equals("Event"));

        String author = Files.readString(Path.of("dist/author/index.html"));
        assertThat(author)
            .contains("financial services", "Sun Certified Java Programmer",
                "Other technology certifications", "Beyond the Code: Performance, Quality",
                "Every Java Object Pays a Tax", "Andersen IT Community with Bangalore Java User Group",
                "2026-11-28", "Godrej Capital, Bengaluru",
                "Watch the talk on YouTube", "Breakpoints of a Career", "Views are my own.",
                "Beyond the Stack Now on Substack", "aria-label=\"Social contacts\"",
                "https://substack.com/@pradgupt")
            .doesNotContain("VERIFY:", "worksFor", "JPMorgan Chase", "IBM", "Cisco",
                "<img", "linkedinFollowers", "Elsewhere");
        assertThat(author.split("href=\"https://substack.com/@pradgupt\"", -1)).hasSize(2);
        assertThat(structuredData(author))
            .filteredOn(node -> node.path("@type").asText().equals("Person"))
            .singleElement()
            .satisfies(node -> assertThat(node.path("sameAs").isArray()).isTrue())
            .satisfies(node -> assertThat(node.path("knowsAbout").isArray()).isTrue())
            .satisfies(node -> assertThat(node.has("worksFor")).isFalse());

        String answers = Files.readString(Path.of("dist/answers/index.html"));
        assertThat(answers)
            .contains("<h1>Java questions, answered directly</h1>")
            .doesNotContain("FAQPage");
        String book = Files.readString(Path.of("dist/book/index.html"));
        assertThat(book)
            .contains("Appendix A: Major Inflection Points in Java&#39;s Evolution",
                "Appendix B: The Buzzwords as a Decision Framework",
                "Appendix C: Production Readiness Checklist for Java Systems",
                "Appendix D: Upgrade Strategy Without Panic");
        String buzzwords = Files.readString(Path.of("dist/buzzwords/index.html"));
        String jeps = Files.readString(Path.of("dist/jeps/index.html"));
        String upgradeGuide = Files.readString(Path.of("dist/java-8-to-25/index.html"));
        assertThat(jeps)
            .contains("Recent JEPs, read through the buzzwords",
                "JEP 444: Virtual Threads", "JEP 534: Compact Object Headers by Default",
                "JDK 27 · Closed / Delivered", "JEP 504: Remove the Applet API",
                "https://openjdk.org/projects/jdk/27/")
            .doesNotContain("VERIFY:");
        assertThat(countOccurrences(jeps, "class=\"jep-entry\"")).isEqualTo(15);
        assertThat(upgradeGuide)
            .contains("id=\"java-8-to-11\"", "id=\"java-11-to-17\"",
                "id=\"java-17-to-21\"", "id=\"java-21-to-25\"",
                "jdeps --jdk-internals", "jdeprscan --release 25",
                "Spring Boot 3", "jakarta.*", "upgrade_guide_waitlist",
                "docs.openrewrite.org/recipes/java/migrate/java8tojava11",
                "docs.openrewrite.org/recipes/java/migrate/upgradetojava17",
                "docs.openrewrite.org/recipes/java/migrate/upgradetojava21",
                "docs.openrewrite.org/recipes/java/migrate/upgradetojava25")
            .doesNotContain("VERIFY:", "href=\"java-17/\"", "href=\"java-21/\"");
        Set<String> buzzwordAnswerSlugs = new HashSet<>();
        Set<String> answerIds = ids(answers);
        for (SiteProperties.Buzzword item : site.buzzwords()) {
            assertThat(item.answerSlug()).isNotBlank();
            assertThat(buzzwordAnswerSlugs.add(item.answerSlug())).isTrue();
            assertThat(buzzwords)
                .contains("id=\"" + item.slug() + "\"",
                    "href=\"../answers/#" + item.answerSlug() + "\"",
                    "View details<span class=\"visually-hidden\"> about " + item.title() + "</span>");
            assertThat(answers)
                .contains("id=\"" + item.answerSlug() + "\" data-buzzword=\"" + item.slug() + "\"",
                    "Back to <span>" + item.title() + "</span>");
            assertThat(answerIds).contains(item.answerSlug());
        }

        assertThat(buzzwordAnswerSlugs).hasSize(10);
        assertThat(answerIds)
            .contains("why-java", "software-long-lived", "backward-compatibility", "upgrading-safely");
        assertThat(answers)
            .contains("data-buzzword-backlink hidden>")
            .doesNotContain("name=\"referrer\" content=\"no-referrer\"");
        Map<String, String> pages = Map.of(
            "/", homepage,
            "/buzzwords/", buzzwords,
            "/answers/", answers,
            "/author/", author,
            "/jeps/", jeps,
            "/java-8-to-25/", upgradeGuide);
        assertInternalAnchorTargetsResolve("/buzzwords/", buzzwords, pages);
        assertInternalAnchorTargetsResolve("/answers/", answers, pages);

        String timeline = Files.readString(Path.of("dist/java-in-30-years/index.html"));
        assertThat(timeline)
            .contains("<table", "<caption>Oracle Java LTS releases and one notable platform change</caption>",
                "class=\"table-overflow\"", "Oracle Java LTS releases", "March 2014", "September 2027",
                "Status", "<td>Expected</td>",
                "href=\"java-in-30-years/#lts-table-title\"",
                "href=\"java-in-30-years/#timeline-history\"",
                "href=\"java-in-30-years/#java-ee-history\"",
                "href=\"java-in-30-years/#java-me-history\"",
                "href=\"java-in-30-years/#sources-title\"",
                "name=\"description\" content=\"Java LTS releases are 8, 11, 17, 21, 25, and 29 (planned).",
                "What LTS means", "Before Java (1990-95)", "The Sun era", "The Oracle era",
                "Oracle completes its acquisition of Sun", "Last verified:",
                "December 8, 2026", "Updates every March and September",
                "In 2017, Oracle announced that Java EE would move to the Eclipse Foundation",
                "that announcement was not the completed transfer",
                "EE4J project used Java EE 8 as its baseline",
                "Jakarta EE 9 was released in November 2020",
                "<code>javax.*</code> APIs with <code>jakarta.*</code>",
                "Minimum Java SE", "J2EE 1.2", "December 1999", "J2SE 1.2",
                "Servlet 2.2 web apps, JSP 1.1 tag libraries, and EJB 1.1 modules",
                "September 2017", "November 2020", "Java SE 8", "Java SE 11", "Java SE 17",
                "https://www.oracle.com/java/technologies/java-se-support-roadmap.html",
                "https://openjdk.org/jeps/444", "\"@type\":\"TechArticle\"",
                "Codename", "Playground", "Kestrel", "Merlin", "Tiger",
                "Mustang", "Dolphin",
                "Java 5 certification · earned in 2006",
                "J2EE 1.2 deployment descriptor DTDs (Oracle archive)",
                "EJB 2.0 specification (JSR 19)",
                "J2ME MIDP 2.1 maintenance release (JSR 118)",
                "Jakarta EE FAQ: javax namespace",
                "class=\"wrap page-shell timeline-page\"",
                "Java 21 (LTS): virtual threads become standard",
                "Sun Microsystems—and later Oracle—stopped assigning animal or thematic codenames",
                "Spider” was an unofficial community nickname for Java 8",
                "timeline_waitlist_after_lts", "timeline_waitlist_end",
                "href=\"./#waitlist-form\"",
                "Occasional project updates only; no launch bonus is promised.",
                "Java EE and Jakarta EE releases",
                "Jakarta EE 11",
                "Added Jakarta Data 1.0 and virtual-thread support in Concurrency 3.1",
                "J2ME CLDC 1.0",
                "J2ME MIDP 2.0",
                "J2ME MIDP 2.1",
                "JCP maintenance release for the MIDP 2.0 specification.",
                "Push Registry",
                "href=\"buzzwords/\"", "href=\"answers/#backward-compatibility\"")
            .doesNotContain("\"@type\":\"Book\"", "<!-- VERIFY -->", "may need re-checking",
                "written in original prose", "Pradeep certified in 2006",
                "<dt>Codename</dt><dd>Spider</dd>",
                "href=\"https://jcp.org/en/jsr/detail?id=5\"",
                "J2EE / Java EE", "<dt>J2ME</dt>",
                "For long-lived software:", "<h3></h3>", "<time>Early 1990s</time>");
        assertThat(timeline.indexOf("timeline_waitlist_after_lts"))
            .isLessThan(timeline.indexOf("What LTS means"));
        assertThat(timeline.indexOf("timeline_waitlist_end"))
            .isGreaterThan(timeline.indexOf("Last verified:"));
        assertThat(countOccurrences(timeline, "https://analytics.ahrefs.com/analytics.js")).isEqualTo(1);
        assertThat(countOccurrences(timeline, "https://analytics.buzzingjava.com/script.js")).isEqualTo(1);
        List<JsonNode> timelineStructuredData = structuredData(timeline);
        assertThat(timelineStructuredData)
            .filteredOn(node -> node.path("@type").asText().equals("TechArticle"))
            .singleElement()
            .satisfies(node -> assertThat(node.path("dateModified").asText()).isEqualTo("2026-12-08"));
        assertThat(timeline.indexOf("Oracle completes its acquisition of Sun"))
            .isLessThan(timeline.indexOf("<h3>Java 7: safer resource handling and NIO.2</h3>"));
        assertInternalAnchorTargetsResolve("/java-in-30-years/", timeline,
            Map.of("/", homepage, "/buzzwords/", buzzwords, "/answers/", answers,
                "/author/", author,
                "/jeps/", jeps, "/java-8-to-25/", upgradeGuide,
                "/java-in-30-years/", timeline));

        String sitemap = Files.readString(Path.of("dist/sitemap.xml"));
        assertThat(sitemap)
            .contains("https://buzzingjava.com/java-in-30-years/",
                "https://buzzingjava.com/buzzwords/",
                "https://buzzingjava.com/answers/",
                "https://buzzingjava.com/jeps/",
                "https://buzzingjava.com/java-8-to-25/",
                "https://buzzingjava.com/book/",
                "https://buzzingjava.com/jeps/",
                "https://buzzingjava.com/java-8-to-25/",
                "https://buzzingjava.com/notes/")
            .doesNotContain("change-is-the-only-constant", "sample-chapter");
        String privacy = Files.readString(Path.of("dist/privacypolicy/index.html"));
        String terms = Files.readString(Path.of("dist/termsofservice/index.html"));
        assertThat(privacy)
            .contains("how it is used and shared, how long it is retained",
                "https://analytics.buzzingjava.com/script.js",
                "Last updated: <time datetime=\"2026-12-10\">December 10, 2026</time>");
        assertThat(terms)
            .contains("including email consent, site content",
                "https://analytics.buzzingjava.com/script.js",
                "Last updated: <time datetime=\"2026-12-10\">December 10, 2026</time>");
        assertThat(Files.readString(Path.of("dist/css/site.css")))
            .contains(".timeline-page{width:min(1440px,calc(100% - 2.5rem))}")
            .contains("h1{margin:.8rem 0 1.25rem;font-size:clamp(3rem,7vw,6.5rem)}",
                ".author-experience{display:grid;grid-template-columns:repeat(2,minmax(0,1fr))")
            .doesNotContain("max-width:12ch", ".author-page h1{max-width:")
            .contains("grid-template-rows:auto minmax(0,1fr) auto",
                "body>main{min-height:0;overflow-y:auto;overscroll-behavior:contain}",
                ".masthead{position:sticky;top:0;width:100%")
            .contains(".timeline-entry{position:relative;padding:1.5rem 0 1.75rem;border-bottom:1px solid var(--line)}")
            .doesNotContain(".timeline-entry{position:relative;padding:1.5rem 0 1.75rem;border-bottom:1px solid var(--line);max-width:68ch}");
        assertThat(Files.exists(Path.of("dist/sample-chapter-2/index.html"))).isFalse();
        assertThat(Files.exists(Path.of("dist/book-preview/index.html"))).isFalse();

        String llms = Files.readString(Path.of("dist/llms.txt"));
        assertThat(llms).contains("# BuzzingJava",
                "https://buzzingjava.com/jeps/",
                "https://buzzingjava.com/java-8-to-25/")
            .doesNotContain("The Hidden Reason", "book-preview", "Enduring Buzz");
        assertThat(homepage).doesNotContain("newsletter-reading", "Designing for change");
    }

    @Test
    void everyInternalAnchorInExportedPagesResolves() throws Exception {
        Map<String, String> pages = new HashMap<>();
        Path output = Path.of("dist");
        try (Stream<Path> paths = Files.walk(output)) {
            for (Path htmlPath : paths.filter(path -> path.toString().endsWith(".html")).toList()) {
                Path relative = output.relativize(htmlPath);
                Path parent = relative.getParent();
                String route = parent == null
                    ? "/"
                    : "/" + parent.toString().replace('\\', '/') + "/";
                pages.put(route, Files.readString(htmlPath));
            }
        }
        for (Map.Entry<String, String> page : pages.entrySet()) {
            assertUniqueIds(page.getKey(), page.getValue());
            assertInternalAnchorTargetsResolve(page.getKey(), page.getValue(), pages);
        }
    }

    private List<JsonNode> structuredData(String html) throws Exception {
        Matcher matcher = Pattern.compile(
            "<script type=\"application/ld\\+json\">(.*?)</script>", Pattern.DOTALL).matcher(html);
        List<JsonNode> entities = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        while (matcher.find()) entities.add(mapper.readTree(matcher.group(1)));
        return entities;
    }

    private int countOccurrences(String value, String target) {
        return (value.length() - value.replace(target, "").length()) / target.length();
    }

    private Set<String> ids(String html) {
        Matcher matcher = Pattern.compile("\\bid=\"([^\"]+)\"").matcher(html);
        Set<String> result = new HashSet<>();
        while (matcher.find()) result.add(matcher.group(1));
        return result;
    }

    private void assertUniqueIds(String route, String html) {
        Matcher matcher = Pattern.compile("\\bid=\"([^\"]+)\"").matcher(html);
        Set<String> seen = new HashSet<>();
        while (matcher.find()) {
            assertThat(seen.add(matcher.group(1)))
                .as("id %s is unique on %s", matcher.group(1), route)
                .isTrue();
        }
    }

    private void assertInternalAnchorTargetsResolve(String route, String html, Map<String, String> pages) {
        Matcher baseMatcher = Pattern.compile("<base href=\"([^\"]+)\"").matcher(html);
        URI pageUri = URI.create("https://buzzingjava.com" + route);
        URI baseUri = baseMatcher.find() ? pageUri.resolve(baseMatcher.group(1)) : pageUri;
        Matcher hrefMatcher = Pattern.compile("href=\"([^\"]*#[^\"]+)\"").matcher(html);
        while (hrefMatcher.find()) {
            URI target = baseUri.resolve(hrefMatcher.group(1)).normalize();
            if (!"buzzingjava.com".equals(target.getHost()) || target.getFragment() == null) continue;
            String targetPath = target.getPath().replaceAll("^/(?:\\.\\./)+", "/");
            if (targetPath.isEmpty()) targetPath = "/";
            if (!targetPath.endsWith("/")) targetPath += "/";
            String targetHtml = pages.get(targetPath);
            assertThat(targetHtml)
                .as("internal link %s on %s resolves to exported route %s", hrefMatcher.group(1), route, targetPath)
                .isNotNull();
            assertThat(ids(targetHtml))
                .as("fragment #%s exists on %s", target.getFragment(), targetPath)
                .contains(target.getFragment());
        }
    }
}
