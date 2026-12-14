package com.buzzingjava;

import static org.assertj.core.api.Assertions.assertThat;

import com.buzzingjava.config.SiteProperties;
import com.buzzingjava.notes.NoteEntry;
import com.buzzingjava.notes.NotesFeedClient;
import com.buzzingjava.notes.NotesSnapshotService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.context.TestConfiguration;

@SpringBootTest(properties = "buzzing-java.api-base=https://api.buzzingjava.com")
@ActiveProfiles({"test", "export"})
@Import(StaticSiteExporterTests.OfflineNotesConfiguration.class)
class StaticSiteExporterTests {
    @Autowired SiteProperties site;
    @Autowired NotesSnapshotService notesSnapshotService;

    @TestConfiguration(proxyBeanMethods = false)
    static class OfflineNotesConfiguration {
        @Bean
        @Primary
        NotesFeedClient offlineNotesFeedClient() {
            return new NotesFeedClient() {
                @Override
                public List<NoteEntry> fetch() throws java.io.IOException {
                    throw new java.io.IOException("Network access disabled in exporter tests");
                }
            };
        }
    }

    @Test
    void exportsRedesignedSiteWithoutGatedSampleContent() throws Exception {
        assertThat(Files.exists(Path.of("dist/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/java-in-30-years/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/buzzwords/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/answers/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/book/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/author/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/jeps/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/java-8-to-25/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/java-editions/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/notes/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/privacypolicy/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/termsofservice/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/feed.xml"))).isTrue();
        assertThat(Files.exists(Path.of("dist/images/og-image.jpg"))).isTrue();

        String homepage = Files.readString(Path.of("dist/index.html"));
        assertThat(homepage)
            .contains("BuzzingJava", "<base href=\"./\">", "data-theme-toggle",
                "Java and trusted, long-lived software", "id=\"waitlist-form\"",
                "footer-groups", "The Book", "FAQs", "Java Timeline", "Upgrade guide",
                "Start with a reference page",
                "JDK changes, read through the buzzwords",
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
                "Java Timeline", "Buzzwords", "JEPs", "Upgrade guide", "Java editions",
                "Terms of Service", "Privacy Policy", "https://beyondthestacknow.substack.com")
            .doesNotContain("<th");
        String bookFooterColumn = footer.substring(footer.indexOf("<h2>Book</h2>"),
            footer.indexOf("<h2>Author</h2>"));
        String referenceFooterColumn = footer.substring(footer.indexOf("<h2>Reference</h2>"),
            footer.indexOf("<h2>Policies</h2>"));
        assertThat(bookFooterColumn).doesNotContain(">FAQs</a>");
        assertThat(referenceFooterColumn).contains(">FAQs</a>", ">Java Timeline</a>");
        int previousReferenceLink = -1;
        for (String linkText : List.of("Java Timeline", "Buzzwords", "FAQs", "JEPs",
                "Upgrade guide", "Java editions")) {
            int linkIndex = referenceFooterColumn.indexOf(">" + linkText + "</a>");
            assertThat(linkIndex).as("Reference footer link order: %s", linkText)
                .isGreaterThan(previousReferenceLink);
            previousReferenceLink = linkIndex;
        }
        String primaryNav = homepage.substring(homepage.indexOf("<nav class=\"primary-nav\""),
            homepage.indexOf("</nav>", homepage.indexOf("<nav class=\"primary-nav\"")));
        assertThat(primaryNav.indexOf(">Book</a>"))
            .isLessThan(primaryNav.indexOf(">FAQs</a>"))
            .isLessThan(primaryNav.indexOf(">Reference</summary>"));
        String referenceNav = primaryNav.substring(primaryNav.indexOf("<details class=\"reference-menu\""));
        assertThat(referenceNav).contains(">Java Timeline</a>", ">Upgrade guide</a>", ">Java editions</a>")
            .doesNotContain("answers/");
        assertThat(structuredData(homepage))
            .anyMatch(node -> node.path("@type").asText().equals("Person"))
            .anyMatch(node -> node.path("@type").asText().equals("WebSite"))
            .noneMatch(node -> node.path("@type").asText().equals("Book"))
            .noneMatch(node -> node.path("@type").asText().equals("Event"));

        String author = Files.readString(Path.of("dist/author/index.html"));
        assertThat(author)
            .contains("Java 1.3 (2000) through Java 25 (2025)",
                "Sun Certified Java Programmer",
                "Beyond the Code: Performance, Quality",
                "Every Java Object Pays a Tax", "Andersen IT Community with Bangalore Java User Group",
                "2026-11-28", "Location:</strong> <span>Bengaluru</span>",
                "Watch the talk on YouTube", "Breakpoints of a Career",
                "Views expressed are the author's own.",
                "AWS Certified Cloud Practitioner", "HashiCorp Certified: Terraform Associate",
                "He works in financial services and writes the Beyond the Stack Now newsletter on Java and production systems. The book in progress asks what makes software stay understandable and dependable for years.",
                "Roles and dates on LinkedIn", "Portrait of Pradeep Gupta",
                "width=\"180\" height=\"240\"",
                "Beyond the Stack Now on Substack", "aria-label=\"Social contacts\"",
                "aria-label=\"LinkedIn\"", "aria-label=\"X\"", "aria-label=\"GitHub\"",
                "aria-label=\"Substack\"", "class=\"author-social-icon\"",
                "https://substack.com/@pradgupt")
            .doesNotContain("VERIFY:", "worksFor", "Godrej Capital",
                "linkedinFollowers", "Elsewhere", "where his page lists 3,800+ followers");
        assertThat(author).contains("class=\"author-intro\"", "width=\"180\" height=\"240\"",
            "Professional experience").doesNotContain("IBM", "Cisco", "JPMorgan Chase",
                "<p class=\"employer-list\">");
        String socialLinks = author.substring(author.indexOf("<nav class=\"author-social-grid\""),
            author.indexOf("</nav>", author.indexOf("<nav class=\"author-social-grid\"")));
        assertThat(socialLinks).contains("fill=\"currentColor\"", "fill-rule=\"evenodd\"")
            .doesNotContain("fill=\"#", "stroke=\"#");
        assertThat(author.split("href=\"https://substack.com/@pradgupt\"", -1)).hasSize(2);
        assertThat(structuredData(author))
            .filteredOn(node -> node.path("@type").asText().equals("Person"))
            .singleElement()
            .satisfies(node -> assertThat(node.path("sameAs").isArray()).isTrue())
            .satisfies(node -> assertThat(node.path("knowsAbout").isArray()).isTrue())
            .satisfies(node -> assertThat(node.has("worksFor")).isFalse());
        assertThat(structuredData(author).toString())
            .doesNotContain("IBM", "Cisco", "JPMorgan Chase");

        String answers = Files.readString(Path.of("dist/answers/index.html"));
        assertThat(answers)
            .contains("<title>Java FAQs: Questions Answered Directly | BuzzingJava</title>",
                "<h1>Java FAQs</h1>", "Fourteen answers about Java compatibility")
            .contains("FAQPage", "answers-jump", "answer-copy-link");
        assertThat(structuredData(answers))
            .filteredOn(node -> node.path("@type").asText().equals("FAQPage"))
            .singleElement()
            .satisfies(node -> assertThat(node.path("mainEntity")).hasSize(14));
        String book = Files.readString(Path.of("dist/book/index.html"));
        assertThat(book)
            .contains("This book is about the engineering judgment",
                "No publication date is announced.", "No sample chapter is available right now.")
            .doesNotContain("The Hidden Reason Java", "Buy now", "Launch price:")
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
                "JDK 24 · Final", "JEP 472: Prepare to Restrict the Use of JNI",
                "JDK 27 · Default", "JEP 504: Remove the Applet API",
                "JEP 512: Compact Source Files and Instance Main Methods",
                "JEP 527: Post-Quantum Hybrid Key Exchange for TLS 1.3",
                "JEP 503: Remove the 32-bit x86 Port",
                "JEP 515: Ahead-of-Time Method Profiling",
                "JEP 513: Flexible Constructor Bodies",
                "No JEP in this range maps directly to:", "<span>Failure Is the Baseline</span>",
                "https://openjdk.org/projects/jdk/27/")
            .doesNotContain("VERIFY:", "No recent JEP maps here.", "Closed / Delivered");
        assertThat(countOccurrences(jeps, "class=\"jep-entry\"")).isEqualTo(17);
        assertThat(upgradeGuide)
            .contains("id=\"java-8-to-11\"", "id=\"java-11-to-17\"",
                "id=\"java-17-to-21\"", "id=\"java-21-to-25\"",
                "jdeps --jdk-internals", "jdeprscan --release 25",
                "Spring Boot 3", "jakarta.*", "upgrade_guide_waitlist",
                "docs.openrewrite.org/recipes/java/migrate/java8tojava11",
                "docs.openrewrite.org/recipes/java/migrate/upgradetojava17",
                "docs.openrewrite.org/recipes/java/migrate/upgradetojava21",
                "docs.openrewrite.org/recipes/java/migrate/upgradetojava25")
            .contains("JEP 372 removed the Nashorn JavaScript engine",
                "JEP 407 removed RMI Activation",
                "JEP 400 made UTF-8 the default charset in JDK 18",
                "Last verified:")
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
        String timeline = Files.readString(Path.of("dist/java-in-30-years/index.html"));
        Map<String, String> pages = Map.of(
            "/", homepage,
            "/buzzwords/", buzzwords,
            "/answers/", answers,
            "/author/", author,
            "/jeps/", jeps,
            "/java-8-to-25/", upgradeGuide,
            "/java-in-30-years/", timeline);
        assertInternalAnchorTargetsResolve("/buzzwords/", buzzwords, pages);
        assertInternalAnchorTargetsResolve("/answers/", answers, pages);

        assertThat(timeline)
            .contains("<table", "<caption>As of December 2026: Oracle Java LTS releases and one notable platform change</caption>",
                "class=\"table-overflow\"", "Oracle Java LTS releases", "March 2014", "September 2027",
                "Status", "<td>Expected</td>",
                "href=\"java-in-30-years/#lts-table-title\"",
                "href=\"java-in-30-years/#timeline-history\"",
                "href=\"java-editions/\"",
                "href=\"java-in-30-years/#sources-title\"",
                "name=\"description\" content=\"Oracle&#39;s roadmap lists Java LTS releases 8, 11, 17, 21, 25, and 29 (planned).",
                "What LTS means", "Before Java", "The Sun era", "The Oracle era",
                "Green Project and Oak", "Java reaches the public",
                "Java SE 6 and the OpenJDK project",
                "Sun began the Green Project in 1991",
                "Sun announced Java at SunWorld on May 23, 1995",
                "released Java source as a full public alpha",
                "On November 13, Sun released the first components",
                "Oracle completes its acquisition of Sun (announced April 2009, completed January 2010)",
                "Last updated:", "Last verified:", "December 14, 2026",
                "Updates every March and September",
                "https://www.oracle.com/java/technologies/java-se-support-roadmap.html",
                "https://openjdk.org/jeps/444", "\"@type\":\"TechArticle\"",
                "Codename", "Playground", "Kestrel", "Merlin", "Tiger", "Dolphin",
                "Author&#39;s note",
                "class=\"wrap page-shell timeline-page\"",
                "Java 21 (LTS): virtual threads become standard",
                "The codenames shown in the 1998–2011 entries are release labels",
                "timeline_waitlist_after_lts", "timeline_waitlist_end",
                "href=\"./#waitlist-form\"",
                "href=\"buzzwords/\"", "href=\"answers/#backward-compatibility\"")
            .doesNotContain("\"@type\":\"Book\"", "<!-- VERIFY -->", "may need re-checking",
                "written in original prose", "Pradeep certified in 2006",
                "<dt>Codename</dt><dd>Spider</dd>",
                "href=\"https://jcp.org/en/jsr/detail?id=5\"",
                "J2EE / Java EE", "<dt>J2ME</dt>",
                "Java EE and Jakarta EE releases", "J2ME MIDP 2.1",
                "For long-lived software:", "<h3></h3>", "<time>Early 1990s</time>",
                "no launch bonus is promised", "does not guarantee a free chapter");
        assertThat(timeline)
            .contains("datetime=\"" + site.pageLastModified().get("timeline") + "\"",
                "datetime=\"" + site.timelineLastVerified() + "\"");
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
            .satisfies(node -> assertThat(node.path("dateModified").asText())
                .isEqualTo(site.pageLastModified().get("timeline")));
        int java6Index = timeline.indexOf("<h3>Java SE 6 and the OpenJDK project</h3>");
        int acquisitionIndex = timeline.indexOf(
            "Oracle completes its acquisition of Sun (announced April 2009, completed January 2010)");
        int oracleEraIndex = timeline.indexOf("<h2 class=\"era-divider\">The Oracle era</h2>");
        int java7Index = timeline.indexOf("<h3>Java 7: safer resource handling and NIO.2</h3>");
        int java8Index = timeline.indexOf("<h3>Java 8 (LTS): lambdas and the Stream API</h3>");
        int codenameNoteIndex = timeline.indexOf(
            "The codenames shown in the 1998–2011 entries are release labels");
        assertThat(java6Index).isLessThan(acquisitionIndex);
        assertThat(acquisitionIndex).isLessThan(oracleEraIndex);
        assertThat(oracleEraIndex).isLessThan(java7Index);
        assertThat(java7Index).isLessThan(codenameNoteIndex);
        assertThat(codenameNoteIndex).isLessThan(java8Index);
        assertInternalAnchorTargetsResolve("/java-in-30-years/", timeline,
            Map.of("/", homepage, "/buzzwords/", buzzwords, "/answers/", answers,
                "/author/", author,
                "/jeps/", jeps, "/java-8-to-25/", upgradeGuide,
                "/java-in-30-years/", timeline));

        String sitemap = Files.readString(Path.of("dist/sitemap.xml"));
        assertThat(sitemap)
            .contains("https://buzzingjava.com/java-in-30-years/",
                "https://buzzingjava.com/java-editions/",
                "https://buzzingjava.com/buzzwords/",
                "https://buzzingjava.com/answers/",
                "https://buzzingjava.com/jeps/",
                "https://buzzingjava.com/java-8-to-25/",
                "https://buzzingjava.com/book/",
                "https://buzzingjava.com/jeps/",
                "https://buzzingjava.com/java-8-to-25/",
                "https://buzzingjava.com/notes/")
            .doesNotContain("book-preview", "change-is-the-only-constant", "sample-chapter", "404.html");
        assertThat(sitemap)
            .contains("<loc>https://buzzingjava.com/java-editions/</loc><lastmod>"
                + site.pageLastModified().get("java-editions") + "</lastmod>");
        Map<String, String> sitemapRoutes = Map.ofEntries(
            Map.entry("home", ""),
            Map.entry("timeline", "java-in-30-years/"),
            Map.entry("java-editions", "java-editions/"),
            Map.entry("buzzwords", "buzzwords/"),
            Map.entry("answers", "answers/"),
            Map.entry("jeps", "jeps/"),
            Map.entry("upgrade-guide", "java-8-to-25/"),
            Map.entry("book", "book/"),
            Map.entry("author", "author/"),
            Map.entry("notes", "notes/"),
            Map.entry("privacy-policy", "privacypolicy/"),
            Map.entry("terms-of-service", "termsofservice/"));
        for (Map.Entry<String, String> route : sitemapRoutes.entrySet()) {
            Matcher sitemapDate = Pattern.compile("<loc>"
                + Pattern.quote("https://buzzingjava.com/" + route.getValue())
                + "</loc>\\s*<lastmod>"
                + Pattern.quote(site.pageLastModified().get(route.getKey()))
                + "</lastmod>").matcher(sitemap);
            assertThat(sitemapDate.find())
                .as("configured sitemap date for %s", route.getKey()).isTrue();
        }
        String editions = Files.readString(Path.of("dist/java-editions/index.html"));
        assertThat(editions)
            .contains("Java EE, Jakarta EE and Java ME: release history",
                "Java EE and Jakarta EE releases", "J2ME MIDP 2.1",
                "Jakarta EE 11", "Added Jakarta Data 1.0 and virtual-thread support in Concurrency 3.1",
                "J2ME CLDC 1.0", "J2ME MIDP 2.0", "Push Registry", "\"@type\":\"TechArticle\"");

        String notesPage = Files.readString(Path.of("dist/notes/index.html"));
        String notesFeed = Files.readString(Path.of("dist/feed.xml"));
        List<NoteEntry> snapshotNotes = notesSnapshotService.readSnapshot();
        assertThat(snapshotNotes).isNotEmpty().hasSizeLessThanOrEqualTo(20);
        assertThat(notesPage).contains("Recent notes", "utm_campaign=notes");
        assertThat(notesPage)
            .contains("Essays on Java, the JDK and production systems from the Beyond the Stack Now newsletter.",
                "datetime=\"2026-12-10\">Dec 10, 2026</time>");
        assertThat(countOccurrences(notesPage, "<h3><a")).isEqualTo(snapshotNotes.size());
        assertThat(countOccurrences(notesFeed, "<item>")).isEqualTo(snapshotNotes.size());
        for (NoteEntry note : snapshotNotes) {
            assertThat(notesPage)
                .contains(escapeHtmlText(note.title()),
                    note.date().toString());
            assertThat(notesFeed)
                .contains("<title>" + escapeXml(note.title()) + "</title>",
                    "<link>" + escapeXml(note.link()) + "</link>",
                    "<dc:date>" + note.date() + "</dc:date>");
        }

        try (Stream<Path> paths = Files.walk(Path.of("dist"))) {
            for (Path htmlPath : paths.filter(path -> path.toString().endsWith(".html"))
                    .filter(path -> !path.startsWith(Path.of("dist/author"))).toList()) {
                String html = Files.readString(htmlPath);
                assertThat(html).doesNotContain("IBM", "Cisco", "JPMorgan Chase");
                assertThat(structuredData(html).toString())
                    .doesNotContain("IBM", "Cisco", "JPMorgan Chase")
                    .doesNotContain("\"@type\":\"Book\"");
            }
        }
        String privacy = Files.readString(Path.of("dist/privacypolicy/index.html"));
        String terms = Files.readString(Path.of("dist/termsofservice/index.html"));
        assertThat(privacy)
            .contains("how it is used and shared, how long it is retained",
                "https://analytics.buzzingjava.com/script.js",
                lastUpdatedMarkup(site.pageLastModified().get("privacy-policy")));
        assertThat(terms)
            .contains("including email consent, site content",
                "https://analytics.buzzingjava.com/script.js",
                lastUpdatedMarkup(site.pageLastModified().get("terms-of-service")));
        assertThat(Files.readString(Path.of("dist/css/site.css")))
            .contains(".timeline-page{width:min(1440px,calc(100% - 2.5rem))}")
            .contains("h1{margin:.8rem 0 1.25rem;font-size:clamp(3rem,7vw,6.5rem)}",
                ".author-experience{display:grid;grid-template-columns:repeat(2,minmax(0,1fr))",
                ".author-photo{display:block;width:min(180px,100%);height:220px",
                ".author-social-grid{display:flex;flex-wrap:wrap;gap:.75rem",
                ".author-social-grid a{display:grid;place-items:center;width:2.5rem;height:2.5rem",
                ".author-social-icon{display:block;width:1.25rem;height:1.25rem}",
                ".author-disclaimer{margin:2rem 0 0;color:var(--muted);font-size:.85rem;text-align:left}",
                ".author-disclaimer small{font-size:inherit}",
                "@media (min-width:700px){.author-intro{grid-template-columns:180px minmax(0,1fr)")
            .doesNotContain("max-width:12ch", ".author-page h1{max-width:")
            .contains("grid-template-rows:auto minmax(0,1fr) auto",
                "body>main{min-height:0;overflow-y:auto;overscroll-behavior:contain}",
                ".masthead{position:sticky;top:0;width:100%")
            .contains(".timeline-entry{position:relative;padding:1.5rem 0 1.75rem;border-bottom:1px solid var(--line)}")
            .doesNotContain(".timeline-entry{position:relative;padding:1.5rem 0 1.75rem;border-bottom:1px solid var(--line);max-width:68ch}");
        String llms = Files.readString(Path.of("dist/llms.txt"));
        assertThat(llms).contains("# BuzzingJava",
                "https://buzzingjava.com/jeps/",
                "https://buzzingjava.com/java-8-to-25/")
            .doesNotContain("The Hidden Reason", "book-preview", "Enduring Buzz");
        assertThat(llms.substring(llms.indexOf("## Main Pages"), llms.indexOf("## Book")))
            .contains("- [Author](https://buzzingjava.com/author/)");
        assertThat(homepage)
            .contains("newsletter-reading", "The Programming Language Everyone Underestimates")
            .doesNotContain("Designing for change");
    }

    @Test
    void exportsRetiredRoutesAndNotFoundPage() throws Exception {
        String sitemap = Files.readString(Path.of("dist/sitemap.xml"));
        String homepage = Files.readString(Path.of("dist/index.html"));
        for (String route : List.of("book-preview", "book-preview/change-is-the-only-constant",
                "sample-chapter-2")) {
            String redirect = Files.readString(Path.of("dist", route, "index.html"));
            assertThat(redirect)
                .contains("<meta http-equiv=\"refresh\" content=\"0; url=/book/\">",
                    "<link rel=\"canonical\" href=\"https://buzzingjava.com/book/\">",
                    "<a href=\"/book/\">This page has moved")
                .doesNotContain("SAMPLE CHAPTER /", "<meta name=\"robots\"");
            assertFallbackSiteChrome(redirect, homepage);
            assertThat(sitemap).doesNotContain("https://buzzingjava.com/" + route + "/");
        }
        assertThat(Files.exists(Path.of("dist/privacy-policy/index.html"))).isFalse();
        assertThat(Files.exists(Path.of("dist/terms-of-service/index.html"))).isFalse();
        assertThat(Files.exists(Path.of("dist/privacypolicy/index.html"))).isTrue();
        assertThat(Files.exists(Path.of("dist/termsofservice/index.html"))).isTrue();
        String notFound = Files.readString(Path.of("dist/404.html"));
        assertThat(notFound).contains("<meta name=\"robots\" content=\"noindex\">")
            .doesNotContain("http-equiv=\"refresh\"", "rel=\"canonical\"");
        assertFallbackSiteChrome(notFound, homepage);
        for (Map.Entry<String, String> link : Map.of(
                "/book/", "Book", "/java-in-30-years/", "Java Timeline",
                "/answers/", "FAQs", "/buzzwords/", "Buzzwords", "/jeps/", "JEPs",
                "/java-8-to-25/", "Upgrade guide", "/notes/", "Notes", "/author/", "Author").entrySet()) {
            assertThat(notFound).contains("<a href=\"" + link.getKey() + "\">" + link.getValue() + "</a>");
            assertThat(Files.exists(Path.of("dist", link.getKey().substring(1), "index.html"))).isTrue();
        }
        assertThat(sitemap).doesNotContain("404.html");
    }

    private void assertFallbackSiteChrome(String html, String homepage) {
        assertThat(html).contains("<link rel=\"stylesheet\" href=\"/css/site.css\">",
            "<link rel=\"icon\" type=\"image/svg+xml\" href=\"/assets/favicon.svg\">",
            "<script src=\"/js/fallback-theme.js\" defer></script>",
            "<header class=\"masthead\">", "<footer class=\"footer wrap\">",
            "data-theme-toggle", "aria-label=\"Primary navigation\"", "aria-label=\"Footer navigation\"");
        assertThat(Files.exists(Path.of("dist/js/fallback-theme.js"))).isTrue();
        for (String element : List.of("header", "footer")) {
            assertThat(navigationLinks(html, element)).isEqualTo(navigationLinks(homepage, element));
        }
        Matcher assets = Pattern.compile("(?:href|src)=\"([^\"]+)\"").matcher(html);
        while (assets.find()) {
            assertThat(assets.group(1)).as("root-relative or external link/asset")
                .matches("^(?:/[^/]|/$|#|https://).*");
        }
    }

    private Set<URI> navigationLinks(String html, String element) {
        Matcher section = Pattern.compile("(?s)<" + element + "\\b[^>]*>.*?</" + element + ">")
            .matcher(html);
        assertThat(section.find()).as("%s is present", element).isTrue();
        Matcher hrefs = Pattern.compile("href=\"([^\"]+)\"").matcher(section.group());
        Set<URI> links = new HashSet<>();
        while (hrefs.find()) links.add(URI.create("https://buzzingjava.com/").resolve(hrefs.group(1)));
        return links;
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
                    ? (relative.toString().equals("index.html") ? "/" : "/" + relative)
                    : "/" + parent.toString().replace('\\', '/') + "/";
                pages.put(route, Files.readString(htmlPath));
            }
        }

        for (Map.Entry<String, String> page : pages.entrySet()) {
            assertUniqueIds(page.getKey(), page.getValue());
            assertInternalAnchorTargetsResolve(page.getKey(), page.getValue(), pages);
        }
    }

    @Test
    void renderedMainContentHashesRequireAConfiguredDateBump() throws Exception {
        Map<String, Path> exportedPages = Map.ofEntries(
            Map.entry("home", Path.of("dist/index.html")),
            Map.entry("timeline", Path.of("dist/java-in-30-years/index.html")),
            Map.entry("java-editions", Path.of("dist/java-editions/index.html")),
            Map.entry("buzzwords", Path.of("dist/buzzwords/index.html")),
            Map.entry("answers", Path.of("dist/answers/index.html")),
            Map.entry("jeps", Path.of("dist/jeps/index.html")),
            Map.entry("upgrade-guide", Path.of("dist/java-8-to-25/index.html")),
            Map.entry("book", Path.of("dist/book/index.html")),
            Map.entry("author", Path.of("dist/author/index.html")),
            Map.entry("notes", Path.of("dist/notes/index.html")),
            Map.entry("privacy-policy", Path.of("dist/privacypolicy/index.html")),
            Map.entry("terms-of-service", Path.of("dist/termsofservice/index.html")));
        Path hashFile = Path.of("docs/site_export/page-hashes.json");
        JsonNode recordedHashes = new ObjectMapper().readTree(Files.readString(hashFile));

        assertThat(recordedHashes.size()).isEqualTo(exportedPages.size());
        for (Map.Entry<String, Path> page : exportedPages.entrySet()) {
            String pageKey = page.getKey();
            String configuredDate = site.pageLastModified().get(pageKey);
            JsonNode recorded = recordedHashes.path(pageKey);
            assertThat(configuredDate).as("configured last-updated date for %s", pageKey)
                .isNotBlank();
            assertThat(recorded.isObject()).as("stored page hash for %s", pageKey).isTrue();
            assertThat(recorded.path("date").asText())
                .as("Update the stored date/hash for %s after changing its configured page date",
                    pageKey)
                .isEqualTo(configuredDate);
            String currentHash = sha256(mainContent(Files.readString(page.getValue())));
            assertThat(recorded.path("sha256").asText())
                .as("Rendered main content for %s changed while its date remained %s. "
                    + "Bump the page date in application.yml and update page-hashes.json.",
                    pageKey, configuredDate)
                .isEqualTo(currentHash);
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

    private String mainContent(String html) {
        Matcher mainMatcher = Pattern.compile("(?s)<main\\b[^>]*>(.*?)</main>").matcher(html);
        assertThat(mainMatcher.find()).as("rendered page has a main element").isTrue();
        return mainMatcher.group(1)
            .replaceAll("(?s)<nav\\b[^>]*>.*?</nav>", "")
            .replaceAll("(?s)<p\\b[^>]*>\\s*Last (?:updated|verified):.*?</p>", "")
            .replaceAll(">\\s+<", "><")
            .replaceAll("\\s+", " ")
            .trim();
    }

    private String sha256(String value) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256")
            .digest(value.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
    }

    private String lastUpdatedMarkup(String date) {
        String display = LocalDate.parse(date)
                .format(DateTimeFormatter.ofPattern("MMMM d, uuuu", Locale.ENGLISH));
        return "Last updated: <time datetime=\"" + date + "\">" + display + "</time>";
    }

    private int countOccurrences(String value, String target) {
        return (value.length() - value.replace(target, "").length()) / target.length();
    }

    private String escapeXml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("\"", "&quot;").replace("'", "&apos;");
    }

    private String escapeHtmlText(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("'", "&#39;");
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
            if (!pages.containsKey(targetPath) && !targetPath.endsWith("/")) targetPath += "/";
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
