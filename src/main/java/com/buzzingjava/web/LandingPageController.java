package com.buzzingjava.web;

import com.buzzingjava.config.SiteProperties;
import com.buzzingjava.notes.NotesSnapshotService;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class LandingPageController {
    private final SiteProperties properties;
    private final BookPreviewContent bookPreviewContent;
    private final NotesSnapshotService notesSnapshotService;

    public LandingPageController(SiteProperties properties, BookPreviewContent bookPreviewContent,
                                 NotesSnapshotService notesSnapshotService) {
        this.properties = properties;
        this.bookPreviewContent = bookPreviewContent;
        this.notesSnapshotService = notesSnapshotService;
    }

    @GetMapping("/")
    public String index(Model model) {
        PageModel.addTo(model, properties);
        return "index";
    }

    @GetMapping({"/book-preview", "/book-preview/"})
    public String bookPreview(Model model) throws IOException {
        requireLiveSample("content/sample-chapter.md");
        PageModel.addTo(model, properties);
        String headline = "Java and trusted, long-lived software";
        String description = "A sample chapter about Java's engineering contracts and the systems built around them.";
        String canonicalUrl = "https://buzzingjava.com/book-preview/";
        model.addAttribute("previewPages", bookPreviewContent.pages());
        model.addAttribute("previewLabel", "SAMPLE CHAPTER / 01");
        model.addAttribute("previewTitle", headline);
        model.addAttribute("previewDescription", "A two-page preview from <em>BuzzingJava</em>. Turn through the opening pages of the chapter.");
        model.addAttribute("previewRobots", "index, follow");
        model.addAttribute("previewSeoTitle", "Java and Long-Lived Software | BuzzingJava");
        model.addAttribute("previewSeoDescription", description);
        model.addAttribute("previewCanonicalUrl", canonicalUrl);
        model.addAttribute("previewOgUrl", canonicalUrl);
        model.addAttribute("articleJson", PageModel.articleJson(properties, canonicalUrl, headline, description));
        return "book-preview";
    }

    @GetMapping({"/book-preview/change-is-the-only-constant", "/book-preview/change-is-the-only-constant/"})
    public String changeIsTheOnlyConstantPreview(Model model) throws IOException {
        requireLiveSample("content/change-is-the-only-constant.md");
        PageModel.addTo(model, properties);
        model.addAttribute("previewPages", bookPreviewContent.pages("content/change-is-the-only-constant.md", 22, Integer.MAX_VALUE));
        model.addAttribute("previewLabel", "SAMPLE CHAPTER / 02");
        model.addAttribute("previewTitle", "Change Is the Only Constant");
        model.addAttribute("previewDescription", "A sample chapter about Java and trusted, long-lived software. Turn through the pages of the chapter.");
        model.addAttribute("previewRobots", "noindex, nofollow");
        model.addAttribute("previewOgUrl", "https://buzzingjava.com/book-preview/change-is-the-only-constant");
        return "book-preview";
    }

    @GetMapping({"/sample-chapter-2", "/sample-chapter-2/"})
    public String sampleChapterTwoRedirect(Model model) {
        requireLiveSample("content/change-is-the-only-constant.md");
        PageModel.addTo(model, properties);
        model.addAttribute("pageTitle", "Opening Sample Chapter 2 | Buzzing Java");
        model.addAttribute("pageDescription", "Open a sample chapter from BuzzingJava about durable software and Java engineering principles.");
        model.addAttribute("pageRobots", "noindex, nofollow");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/sample-chapter-2/");
        model.addAttribute("redirectTarget", "/book-preview/change-is-the-only-constant");
        return "sample-chapter-2-redirect";
    }

    private void requireLiveSample(String resourcePath) {
        if (!properties.flags().sampleChapterLive() || !bookPreviewContent.resourceExists(resourcePath)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping({"/privacy-policy", "/privacy-policy/", "/privacypolicy", "/privacypolicy/"})
    public String privacyPolicy(Model model) {
        PageModel.addTo(model, properties);
        PageModel.addLastModified(model, properties, "privacy-policy");
        model.addAttribute("pageTitle", "Privacy Policy | BuzzingJava");
        model.addAttribute("pageDescription", "Learn what information the BuzzingJava waitlist collects, how it is used and shared, how long it is retained, and how to request correction or deletion.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/privacypolicy/");
        return "privacy-policy";
    }

    @GetMapping({"/terms-of-service", "/terms-of-service/", "/termsofservice", "/termsofservice/"})
    public String termsOfService(Model model) {
        PageModel.addTo(model, properties);
        PageModel.addLastModified(model, properties, "terms-of-service");
        model.addAttribute("pageTitle", "Terms of Service | BuzzingJava");
        model.addAttribute("pageDescription", "Review the terms for the BuzzingJava website and project waitlist, including email consent, site content, and how terms may change.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/termsofservice/");
        return "terms-of-service";
    }

    @GetMapping({"/java-in-30-years", "/java-in-30-years/"})
    public String timeline(Model model) {
        PageModel.addTo(model, properties);
        PageModel.addLastModified(model, properties, "timeline");
        PageModel.addTimelineMetadata(model, properties);
        model.addAttribute("pageTitle", "Java Timeline: 30 Years of Releases and LTS Versions");
        model.addAttribute("pageDescription", PageModel.timelineDescription(properties));
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/java-in-30-years/");
        model.addAttribute("techArticleJson", PageModel.techArticleJson(properties,
                "https://buzzingjava.com/java-in-30-years/",
                "Java Timeline: 30 Years of Releases and LTS Versions",
                PageModel.JAVA_TIMELINE_ARTICLE_DESCRIPTION,
                properties.pageLastModified().get("timeline")));
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/java-in-30-years/", "Home", "Java Timeline"));
        return "java-in-30-years";
    }

    @GetMapping({"/java-editions", "/java-editions/"})
    public String javaEditions(Model model) {
        PageModel.addTo(model, properties);
        PageModel.addLastModified(model, properties, "java-editions");
        model.addAttribute("pageTitle", "Java EE, Jakarta EE and Java ME: release history | BuzzingJava");
        model.addAttribute("pageDescription", "Release dates, Java SE baselines, and specification changes for Java EE, Jakarta EE, and Java ME.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/java-editions/");
        model.addAttribute("techArticleJson", PageModel.techArticleJson(properties,
                "https://buzzingjava.com/java-editions/",
                "Java EE, Jakarta EE and Java ME: release history",
                "Release dates, Java SE baselines, and specification changes for Java EE, Jakarta EE, and Java ME.",
                properties.pageLastModified().get("java-editions")));
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/java-editions/", "Home", "Java Timeline", "Java editions"));
        return "java-editions";
    }

    @GetMapping({"/buzzwords", "/buzzwords/"})
    public String buzzwords(Model model) {
        PageModel.addTo(model, properties);
        PageModel.addLastModified(model, properties, "buzzwords");
        model.addAttribute("pageTitle", "Java Buzzwords | BuzzingJava");
        model.addAttribute("pageDescription", "Ten Java terms, grouped with the language and runtime behaviors each term describes.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/buzzwords/");
        model.addAttribute("techArticleJson", PageModel.techArticleJson(properties,
                "https://buzzingjava.com/buzzwords/",
                "Java Buzzwords",
                "Short explanations of Java buzzwords and durable software.",
                properties.pageLastModified().get("buzzwords")));
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/buzzwords/", "Home", "Buzzwords"));
        return "buzzwords";
    }

    @GetMapping({"/answers", "/answers/"})
    public String answers(Model model) {
        PageModel.addTo(model, properties);
        PageModel.addLastModified(model, properties, "answers");
        model.addAttribute("faqJson", PageModel.faqJson(properties));
        model.addAttribute("pageTitle", "Java FAQs: Questions Answered Directly | BuzzingJava");
        model.addAttribute("pageDescription", "Fourteen answers about Java API compatibility, JDK behavior, and upgrade checks from Java 8 to 25.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/answers/");
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/answers/", "Home", "FAQs"));
        return "answers";
    }

    @GetMapping({"/book", "/book/"})
    public String book(Model model) {
        PageModel.addTo(model, properties);
        PageModel.addLastModified(model, properties, "book");
        model.addAttribute("pageTitle", "The Book | BuzzingJava");
        model.addAttribute("pageDescription", "A book in progress about Java and trusted, long-lived software.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/book/");
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/book/", "Home", "Book"));
        return "book";
    }

    @GetMapping({"/author", "/author/"})
    public String author(Model model) {
        PageModel.addTo(model, properties);
        model.addAttribute("pageTitle", "Author | BuzzingJava");
        model.addAttribute("pageDescription", properties.author().bio());
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/author/");
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/author/", "Home", "Author"));
        return "author";
    }

    @GetMapping({"/jeps", "/jeps/"})
    public String jeps(Model model) {
        PageModel.addTo(model, properties);
        model.addAttribute("pageTitle", "Recent Java JEPs, Explained by Buzzword | BuzzingJava");
        model.addAttribute("pageDescription", "Selected delivered JEPs from JDK 21 to 27, grouped by the Java engineering contracts they affect.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/jeps/");
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/jeps/", "Home", "JEPs"));
        return "jeps";
    }

    @GetMapping({"/java-8-to-25", "/java-8-to-25/"})
    public String java8To25(Model model) {
        PageModel.addTo(model, properties);
        PageModel.addLastModified(model, properties, "upgrade-guide");
        PageModel.addUpgradeGuideMetadata(model, properties);
        model.addAttribute("pageTitle", "Java 8 to 25 Upgrade Guide | BuzzingJava");
        model.addAttribute("pageDescription", "A four-step LTS upgrade guide covering Java 8 to 11, 11 to 17, 17 to 21, and 21 to 25.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/java-8-to-25/");
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/java-8-to-25/", "Home", "Java 8 to 25"));
        return "java-8-to-25";
    }

    @GetMapping({"/notes", "/notes/"})
    public String notes(Model model) throws IOException {
        PageModel.addTo(model, properties);
        PageModel.addLastModified(model, properties, "notes");
        model.addAttribute("notesEntries", notesSnapshotService.readSnapshot());
        model.addAttribute("pageTitle", "Notes | BuzzingJava");
        model.addAttribute("pageDescription", "The newest 20 dated posts cover Java, JDK 25 and 27, memory safety, and production-system design.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/notes/");
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/notes/", "Home", "Notes"));
        return "notes";
    }

    @GetMapping({"/quiz", "/quiz/"})
    public String quiz(Model model) {
        PageModel.addTo(model, properties);
        model.addAttribute("pageTitle", "Java Quiz | BuzzingJava");
        model.addAttribute("pageDescription", "The BuzzingJava quiz is planned for after the book is live.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/quiz/");
        model.addAttribute("pageRobots", "noindex, nofollow");
        return "quiz";
    }
}
