package com.buzzingjava.export;

import com.buzzingjava.config.SiteProperties;
import com.buzzingjava.notes.NoteEntry;
import com.buzzingjava.notes.NotesSnapshotService;
import com.buzzingjava.web.PageModel;
import com.buzzingjava.web.BookPreviewContent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Component
@Profile("export")
public class StaticSiteExporter implements CommandLineRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(StaticSiteExporter.class);
    private static final Map<String, String> PAGE_TEMPLATES = Map.ofEntries(
            Map.entry("home", "index"),
            Map.entry("timeline", "java-in-30-years"),
            Map.entry("java-editions", "java-editions"),
            Map.entry("buzzwords", "buzzwords"),
            Map.entry("answers", "answers"),
            Map.entry("jeps", "jeps"),
            Map.entry("upgrade-guide", "java-8-to-25"),
            Map.entry("book", "book"),
            Map.entry("author", "author"),
            Map.entry("notes", "notes"),
            Map.entry("privacy-policy", "privacy-policy"),
            Map.entry("terms-of-service", "terms-of-service"));
    private final SiteProperties site;
    private final TemplateEngine templateEngine;
    private final BookPreviewContent bookPreviewContent;
    private final NotesSnapshotService notesSnapshotService;

    public StaticSiteExporter(SiteProperties site, TemplateEngine templateEngine,
                              BookPreviewContent bookPreviewContent, NotesSnapshotService notesSnapshotService) {
        this.site = site;
        this.templateEngine = templateEngine;
        this.bookPreviewContent = bookPreviewContent;
        this.notesSnapshotService = notesSnapshotService;
    }

    @Override
    public void run(String... args) throws IOException {
        Map<String, String> exportLastModified = resolveLastModifiedDates();
        List<NoteEntry> notes = notesSnapshotService.refreshForExport();
        Path output = Path.of("dist");
        if (Files.exists(output)) {
            try (var paths = Files.walk(output)) {
                paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException exception) {
                        throw new IllegalStateException("Unable to clean static export directory", exception);
                    }
                });
            }
        }
        Files.createDirectories(output);
        var model = new org.springframework.ui.ExtendedModelMap();
        PageModel.addTo(model, site);
        model.addAttribute("notesEntries", notes);
        model.addAttribute("assetBasePath", "./");
        PageModel.addLastModified(model, site, "home", exportLastModified.get("home"));
        Files.writeString(output.resolve("index.html"), process("index", model));
        model.addAttribute("assetBasePath", "../");
        if (site.flags().sampleChapterLive()
                && bookPreviewContent.resourceExists("content/sample-chapter.md")) {
            String previewHeadline = "Java and trusted, long-lived software";
            String previewDescription = "A sample chapter about Java's engineering contracts and the systems built around them.";
            String previewCanonicalUrl = "https://buzzingjava.com/book-preview/";
            model.addAttribute("previewPages", bookPreviewContent.pages());
            model.addAttribute("previewLabel", "SAMPLE CHAPTER / 01");
            model.addAttribute("previewTitle", previewHeadline);
            model.addAttribute("previewDescription", "A two-page preview from <em>BuzzingJava</em>. Turn through the opening pages of the chapter.");
            model.addAttribute("previewRobots", "index, follow");
            model.addAttribute("previewSeoTitle", "Java and Long-Lived Software | BuzzingJava");
            model.addAttribute("previewSeoDescription", previewDescription);
            model.addAttribute("previewCanonicalUrl", previewCanonicalUrl);
            model.addAttribute("previewOgUrl", previewCanonicalUrl);
            model.addAttribute("articleJson", PageModel.articleJson(site, previewCanonicalUrl, previewHeadline, previewDescription));
            Files.createDirectories(output.resolve("book-preview"));
            Files.writeString(output.resolve("book-preview/index.html"), process("book-preview", model));
        }
        Files.createDirectories(output.resolve("privacypolicy"));
        PageModel.addLastModified(model, site, "privacy-policy", exportLastModified.get("privacy-policy"));
        model.addAttribute("pageTitle", "Privacy Policy | BuzzingJava");
        model.addAttribute("pageDescription", "Learn what information the BuzzingJava waitlist collects, how it is used and shared, how long it is retained, and how to request correction or deletion.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/privacypolicy/");
        Files.writeString(output.resolve("privacypolicy/index.html"), process("privacy-policy", model));
        Files.createDirectories(output.resolve("termsofservice"));
        PageModel.addLastModified(model, site, "terms-of-service", exportLastModified.get("terms-of-service"));
        model.addAttribute("pageTitle", "Terms of Service | BuzzingJava");
        model.addAttribute("pageDescription", "Review the terms for the BuzzingJava website and project waitlist, including email consent, site content, and how terms may change.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/termsofservice/");
        Files.writeString(output.resolve("termsofservice/index.html"), process("terms-of-service", model));
        PageModel.addTimelineMetadata(model, site);
        exportPage(output, model, "java-in-30-years", "timeline", "java-in-30-years",
                "Java Timeline: 30 Years of Releases and LTS Versions",
                PageModel.timelineDescription(site),
                "https://buzzingjava.com/java-in-30-years/", exportLastModified);
        model.addAttribute("techArticleJson", PageModel.techArticleJson(site,
                "https://buzzingjava.com/java-in-30-years/", "Java Timeline: 30 Years of Releases and LTS Versions",
                PageModel.JAVA_TIMELINE_ARTICLE_DESCRIPTION, exportLastModified.get("timeline")));
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/java-in-30-years/", "Home", "Java Timeline"));
        // Re-export after article attributes were set.
        Files.writeString(output.resolve("java-in-30-years/index.html"), process("java-in-30-years", model));
        exportPage(output, model, "java-editions", "java-editions", "java-editions",
                "Java EE, Jakarta EE and Java ME: release history | BuzzingJava",
                "Release dates, Java SE baselines, and specification changes for Java EE, Jakarta EE, and Java ME.",
                "https://buzzingjava.com/java-editions/", exportLastModified);
        model.addAttribute("techArticleJson", PageModel.techArticleJson(site,
                "https://buzzingjava.com/java-editions/", "Java EE, Jakarta EE and Java ME: release history",
                "Release dates, Java SE baselines, and specification changes for Java EE, Jakarta EE, and Java ME.",
                exportLastModified.get("java-editions")));
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/java-editions/", "Home", "Java Timeline", "Java editions"));
        Files.writeString(output.resolve("java-editions/index.html"), process("java-editions", model));
        exportPage(output, model, "buzzwords", "buzzwords", "buzzwords",
                "Java Buzzwords | BuzzingJava",
                "Ten Java terms, grouped with the language and runtime behaviors each term describes.",
                "https://buzzingjava.com/buzzwords/", exportLastModified);
        model.addAttribute("techArticleJson", PageModel.techArticleJson(site,
                "https://buzzingjava.com/buzzwords/", "Java Buzzwords",
                "Ten Java terms, grouped with the language and runtime behaviors each term describes.",
                exportLastModified.get("buzzwords")));
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/buzzwords/", "Home", "Buzzwords"));
        Files.writeString(output.resolve("buzzwords/index.html"), process("buzzwords", model));
        exportPage(output, model, "answers", "answers", "answers",
                "Java FAQs: Questions Answered Directly | BuzzingJava",
                "Fourteen answers about Java API compatibility, JDK behavior, and upgrade checks from Java 8 to 25.",
                "https://buzzingjava.com/answers/", exportLastModified);
        model.addAttribute("faqJson", PageModel.faqJson(site));
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/answers/", "Home", "FAQs"));
        Files.writeString(output.resolve("answers/index.html"), process("answers", model));
        model.asMap().remove("faqJson");
        exportPage(output, model, "book", "book", "book",
                "The Book | BuzzingJava",
                "A book in progress about Java and trusted, long-lived software.",
                "https://buzzingjava.com/book/", exportLastModified);
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/book/", "Home", "Book"));
        Files.writeString(output.resolve("book/index.html"), process("book", model));
        exportPage(output, model, "author", "author", "author",
                "Author | BuzzingJava",
                site.author().bio(),
                "https://buzzingjava.com/author/", exportLastModified);
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/author/", "Home", "Author"));
        Files.writeString(output.resolve("author/index.html"), process("author", model));
        exportPage(output, model, "jeps", "jeps", "jeps",
                "Recent Java JEPs, Explained by Buzzword | BuzzingJava",
                "Selected delivered JEPs from JDK 21 to 27, grouped by the Java engineering contracts they affect.",
                "https://buzzingjava.com/jeps/", exportLastModified);
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/jeps/", "Home", "JEPs"));
        Files.writeString(output.resolve("jeps/index.html"), process("jeps", model));
        exportPage(output, model, "java-8-to-25", "upgrade-guide", "java-8-to-25",
                "Java 8 to 25 Upgrade Guide | BuzzingJava",
                "A four-step LTS upgrade guide covering Java 8 to 11, 11 to 17, 17 to 21, and 21 to 25.",
                "https://buzzingjava.com/java-8-to-25/", exportLastModified);
        PageModel.addUpgradeGuideMetadata(model, site);
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/java-8-to-25/", "Home", "Java 8 to 25"));
        Files.writeString(output.resolve("java-8-to-25/index.html"), process("java-8-to-25", model));
        exportPage(output, model, "notes", "notes", "notes",
                "Notes | BuzzingJava",
                "Essays on Java, the JDK and production systems from the Beyond the Stack Now newsletter.",
                "https://buzzingjava.com/notes/", exportLastModified);
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/notes/", "Home", "Notes"));
        Files.writeString(output.resolve("notes/index.html"), process("notes", model));
        copyResource("static/css/site.css", output.resolve("css/site.css"));
        copyResource("static/js/site.js", output.resolve("js/site.js"));
        copyResource("static/images/og-image.jpg", output.resolve("images/og-image.jpg"));
        copyResource("static/images/author-photo.jpg", output.resolve("images/author-photo.jpg"));
        copyResource("static/images/author-photo-192.webp", output.resolve("images/author-photo-192.webp"));
        copyResource("static/assets/apple-touch-icon.png", output.resolve("assets/apple-touch-icon.png"));
        copyResource("static/assets/favicon-96x96.png", output.resolve("assets/favicon-96x96.png"));
        copyResource("static/assets/favicon.svg", output.resolve("assets/favicon.svg"));
        copyResource("static/assets/favicon.ico", output.resolve("assets/favicon.ico"));
        copyResource("static/assets/site.webmanifest", output.resolve("assets/site.webmanifest"));
        copyResource("static/assets/web-app-manifest-192x192.png", output.resolve("assets/web-app-manifest-192x192.png"));
        copyResource("static/assets/web-app-manifest-512x512.png", output.resolve("assets/web-app-manifest-512x512.png"));
        copyResource("static/mfwd7h3z8tbd69h3nzcnugkqk2hqq7av.txt", output.resolve("mfwd7h3z8tbd69h3nzcnugkqk2hqq7av.txt"));
        copyResource("static/robots.txt", output.resolve("robots.txt"));
        writeSitemap(output, exportLastModified);
        copyResource("static/llms.txt", output.resolve("llms.txt"));
        writeNotesFeed(output.resolve("feed.xml"), notes);

        Files.createDirectories(output.resolve("fonts"));
    }

    private void exportPage(Path output, org.springframework.ui.ExtendedModelMap model,
                            String directory, String pageKey, String template, String title,
                            String description, String canonicalUrl,
                            Map<String, String> exportLastModified) throws IOException {
        PageModel.addLastModified(model, site, pageKey, exportLastModified.get(pageKey));
        model.addAttribute("pageTitle", title);
        model.addAttribute("pageDescription", description);
        model.addAttribute("canonicalUrl", canonicalUrl);
        Files.createDirectories(output.resolve(directory));
        Files.writeString(output.resolve(directory).resolve("index.html"), process(template, model));
    }

    private void writeSitemap(Path output, Map<String, String> exportLastModified) throws IOException {
        String sitemap;
        try (var input = new ClassPathResource("static/sitemap.xml").getInputStream()) {
            sitemap = new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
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
            String location = "<loc>https://buzzingjava.com/" + route.getValue() + "</loc>";
            int locationIndex = sitemap.indexOf(location);
            int dateStart = sitemap.indexOf("<lastmod>", locationIndex) + "<lastmod>".length();
            int dateEnd = sitemap.indexOf("</lastmod>", dateStart);
            String date = exportLastModified.get(route.getKey());
            if (locationIndex < 0 || dateStart < "<lastmod>".length() || dateEnd < dateStart
                    || date == null) {
                throw new IOException("Unable to resolve sitemap date for route " + route.getKey());
            }
            sitemap = sitemap.substring(0, dateStart) + date + sitemap.substring(dateEnd);
        }
        Files.writeString(output.resolve("sitemap.xml"), sitemap);
    }

    private Map<String, String> resolveLastModifiedDates() throws IOException {
        Map<String, String> dates = new HashMap<>(site.pageLastModified());
        for (Map.Entry<String, String> page : PAGE_TEMPLATES.entrySet()) {
            try {
                String date = latestCommitDate(page.getValue());
                if (date == null) {
                    LOGGER.warn("No Git commit date found for {}; using its configured last-modified date.",
                            page.getKey());
                } else {
                    dates.put(page.getKey(), date);
                }
            } catch (IOException exception) {
                LOGGER.warn("Unable to read the Git commit date for {}; using its configured last-modified date.",
                        page.getKey(), exception);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IOException("Interrupted while resolving static export dates", exception);
            }
        }
        return dates;
    }

    private String latestCommitDate(String template) throws IOException, InterruptedException {
        Process process;
        try {
            process = new ProcessBuilder("git", "log", "-1", "--format=%cs", "--",
                    "src/main/resources/templates/" + template + ".html",
                    "src/main/resources/application.yml")
                    .redirectErrorStream(true)
                    .start();
        } catch (IOException exception) {
            throw new IOException("Unable to run Git while resolving export dates", exception);
        }
        String output;
        try (var stream = process.getInputStream()) {
            output = new String(stream.readAllBytes(), StandardCharsets.UTF_8).trim();
        }
        if (process.waitFor() != 0 || output.isBlank()) {
            return null;
        }
        try {
            return java.time.LocalDate.parse(output).toString();
        } catch (java.time.format.DateTimeParseException exception) {
            LOGGER.warn("Git returned an invalid commit date for template {}: {}", template, output);
            return null;
        }
    }

    private String process(String template, org.springframework.ui.ExtendedModelMap model) {
        var context = new Context(Locale.ENGLISH, model.asMap());
        return templateEngine.process(template, context);
    }

    private void copyResource(String classpath, Path destination) throws IOException {
        Files.createDirectories(destination.getParent());
        try (var input = new ClassPathResource(classpath).getInputStream()) {
            Files.copy(input, destination, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void writeNotesFeed(Path destination, List<NoteEntry> notes) throws IOException {
        StringBuilder feed = new StringBuilder("""
                <?xml version="1.0" encoding="UTF-8"?>
                <rss version="2.0" xmlns:dc="http://purl.org/dc/elements/1.1/">
                  <channel>
                    <title>BuzzingJava Notes</title>
                    <link>https://buzzingjava.com/notes/</link>
                    <description>Project updates and reference additions from BuzzingJava.</description>
                """);
        for (NoteEntry note : notes) {
            feed.append("    <item>\n")
                    .append("      <title>").append(xmlEscape(note.title())).append("</title>\n")
                    .append("      <link>").append(xmlEscape(note.link())).append("</link>\n")
                    .append("      <dc:date>").append(note.date()).append("</dc:date>\n")
                    .append("    </item>\n");
        }
        feed.append("  </channel>\n</rss>\n");
        Files.writeString(destination, feed);
    }

    private String xmlEscape(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
