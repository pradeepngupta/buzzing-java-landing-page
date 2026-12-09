package com.buzzingjava.export;

import com.buzzingjava.config.SiteProperties;
import com.buzzingjava.web.PageModel;
import com.buzzingjava.web.BookPreviewContent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Component
@Profile("export")
public class StaticSiteExporter implements CommandLineRunner {
    private final SiteProperties site;
    private final TemplateEngine templateEngine;
    private final BookPreviewContent bookPreviewContent;

    public StaticSiteExporter(SiteProperties site, TemplateEngine templateEngine, BookPreviewContent bookPreviewContent) {
        this.site = site;
        this.templateEngine = templateEngine;
        this.bookPreviewContent = bookPreviewContent;
    }

    @Override
    public void run(String... args) throws IOException {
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
        model.addAttribute("assetBasePath", "./");
        Files.writeString(output.resolve("index.html"), process("index", model));
        model.addAttribute("assetBasePath", "../");
        if (site.flags().sampleChapterLive()) {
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
        model.addAttribute("pageTitle", "Privacy Policy | BuzzingJava");
        model.addAttribute("pageDescription", "Learn what information the BuzzingJava waitlist collects, how it is used and shared, how long it is retained, and how to request correction or deletion.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/privacypolicy/");
        Files.writeString(output.resolve("privacypolicy/index.html"), process("privacy-policy", model));
        Files.createDirectories(output.resolve("termsofservice"));
        model.addAttribute("pageTitle", "Terms of Service | BuzzingJava");
        model.addAttribute("pageDescription", "Review the terms for the BuzzingJava website and project waitlist, including email consent, site content, and how terms may change.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/termsofservice/");
        Files.writeString(output.resolve("termsofservice/index.html"), process("terms-of-service", model));
        PageModel.addTimelineMetadata(model, site);
        exportPage(output, model, "java-in-30-years", "java-in-30-years",
                "Java Timeline: 30 Years of Releases and LTS Versions",
                PageModel.timelineDescription(site),
                "https://buzzingjava.com/java-in-30-years/");
        model.addAttribute("techArticleJson", PageModel.techArticleJson(site,
                "https://buzzingjava.com/java-in-30-years/", "Java Timeline: 30 Years of Releases and LTS Versions",
                PageModel.JAVA_TIMELINE_ARTICLE_DESCRIPTION, site.timelineLastVerified()));
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/java-in-30-years/", "Home", "Timeline"));
        // Re-export after article attributes were set.
        Files.writeString(output.resolve("java-in-30-years/index.html"), process("java-in-30-years", model));
        exportPage(output, model, "buzzwords", "buzzwords",
                "Java Buzzwords | BuzzingJava",
                "Short explanations of Java buzzwords and their role in durable software.",
                "https://buzzingjava.com/buzzwords/");
        model.addAttribute("techArticleJson", PageModel.techArticleJson(site,
                "https://buzzingjava.com/buzzwords/", "Java Buzzwords",
                "Short explanations of Java buzzwords and durable software.", "2026-12-08"));
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/buzzwords/", "Home", "Buzzwords"));
        Files.writeString(output.resolve("buzzwords/index.html"), process("buzzwords", model));
        exportPage(output, model, "answers", "answers",
                "Java Answers | BuzzingJava",
                "Direct answers about Java, backward compatibility, upgrading safely, and long-lived software.",
                "https://buzzingjava.com/answers/");
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/answers/", "Home", "Answers"));
        Files.writeString(output.resolve("answers/index.html"), process("answers", model));
        exportPage(output, model, "book", "book",
                "The Book | BuzzingJava",
                "A book in progress about Java and trusted, long-lived software.",
                "https://buzzingjava.com/book/");
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/book/", "Home", "Book"));
        Files.writeString(output.resolve("book/index.html"), process("book", model));
        exportPage(output, model, "author", "author",
                "Author | BuzzingJava",
                "Pradeep Gupta writes about Java, financial services software, and engineering judgment.",
                "https://buzzingjava.com/author/");
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/author/", "Home", "Author"));
        Files.writeString(output.resolve("author/index.html"), process("author", model));
        exportPage(output, model, "jeps", "jeps",
                "Recent Java JEPs, Explained by Buzzword | BuzzingJava",
                "Selected delivered JEPs from JDK 21 to 27, grouped by the Java engineering contracts they affect.",
                "https://buzzingjava.com/jeps/");
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/jeps/", "Home", "JEPs"));
        Files.writeString(output.resolve("jeps/index.html"), process("jeps", model));
        exportPage(output, model, "java-8-to-25", "java-8-to-25",
                "Java 8 to 25 Upgrade Guide | BuzzingJava",
                "A four-step LTS upgrade guide covering Java 8 to 11, 11 to 17, 17 to 21, and 21 to 25.",
                "https://buzzingjava.com/java-8-to-25/");
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/java-8-to-25/", "Home", "Java 8 to 25"));
        Files.writeString(output.resolve("java-8-to-25/index.html"), process("java-8-to-25", model));
        exportPage(output, model, "notes", "notes",
                "Notes | BuzzingJava",
                "Notes and updates from Beyond the Stack Now.",
                "https://buzzingjava.com/notes/");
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
        copyResource("static/sitemap.xml", output.resolve("sitemap.xml"));
        copyResource("static/llms.txt", output.resolve("llms.txt"));
        copyResource("static/feed.xml", output.resolve("feed.xml"));

        Files.createDirectories(output.resolve("fonts"));
    }

    private void exportPage(Path output, org.springframework.ui.ExtendedModelMap model,
                            String directory, String template, String title,
                            String description, String canonicalUrl) throws IOException {
        model.addAttribute("pageTitle", title);
        model.addAttribute("pageDescription", description);
        model.addAttribute("canonicalUrl", canonicalUrl);
        Files.createDirectories(output.resolve(directory));
        Files.writeString(output.resolve(directory).resolve("index.html"), process(template, model));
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
}
