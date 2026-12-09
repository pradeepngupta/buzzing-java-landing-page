package com.buzzingjava.web;

import com.buzzingjava.config.SiteProperties;
import java.io.IOException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LandingPageController {
    private final SiteProperties properties;
    private final BookPreviewContent bookPreviewContent;

    public LandingPageController(SiteProperties properties, BookPreviewContent bookPreviewContent) {
        this.properties = properties;
        this.bookPreviewContent = bookPreviewContent;
    }

    @GetMapping("/")
    public String index(Model model) {
        PageModel.addTo(model, properties);
        return "index";
    }

    @GetMapping({"/book-preview", "/book-preview/"})
    public String bookPreview(Model model) throws IOException {
        PageModel.addTo(model, properties);
        String headline = "Java’s Enduring Buzz";
        String description = "Read a chapter preview about why Java buzzwords are engineering contracts that help software last.";
        String canonicalUrl = "https://buzzingjava.com/book-preview/";
        model.addAttribute("previewPages", bookPreviewContent.pages());
        model.addAttribute("previewLabel", "SAMPLE CHAPTER / 01");
        model.addAttribute("previewTitle", headline);
        model.addAttribute("previewDescription", "A two-page preview from <em>Buzzing Java</em>. Turn through the opening pages of the chapter.");
        model.addAttribute("previewRobots", "index, follow");
        model.addAttribute("previewSeoTitle", "Buzzing Java: Free Sample Chapter on Why Java Endures");
        model.addAttribute("previewSeoDescription", description);
        model.addAttribute("previewCanonicalUrl", canonicalUrl);
        model.addAttribute("previewOgUrl", canonicalUrl);
        model.addAttribute("articleJson", PageModel.articleJson(properties, canonicalUrl, headline, description));
        return "book-preview";
    }

    @GetMapping({"/book-preview/change-is-the-only-constant", "/book-preview/change-is-the-only-constant/"})
    public String changeIsTheOnlyConstantPreview(Model model) throws IOException {
        PageModel.addTo(model, properties);
        model.addAttribute("previewPages", bookPreviewContent.pages("content/change-is-the-only-constant.md", 22, Integer.MAX_VALUE));
        model.addAttribute("previewLabel", "SAMPLE CHAPTER / 02");
        model.addAttribute("previewTitle", "Change Is the Only Constant");
        model.addAttribute("previewDescription", "A full sample chapter from <em>Buzzing Java</em>. Turn through the pages of the chapter.");
        model.addAttribute("previewRobots", "noindex, nofollow");
        model.addAttribute("previewOgUrl", "https://buzzingjava.com/book-preview/change-is-the-only-constant");
        return "book-preview";
    }

    @GetMapping({"/sample-chapter-2", "/sample-chapter-2/"})
    public String sampleChapterTwoRedirect(Model model) {
        PageModel.addTo(model, properties);
        model.addAttribute("pageTitle", "Opening Sample Chapter 2 | Buzzing Java");
        model.addAttribute("pageDescription", "Open the second free sample chapter from Buzzing Java, a book about durable software and Java engineering principles.");
        model.addAttribute("pageRobots", "noindex, nofollow");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/sample-chapter-2/");
        model.addAttribute("redirectTarget", "/book-preview/change-is-the-only-constant");
        return "sample-chapter-2-redirect";
    }

    @GetMapping({"/privacy-policy", "/privacy-policy/", "/privacypolicy", "/privacypolicy/"})
    public String privacyPolicy(Model model) {
        PageModel.addTo(model, properties);
        model.addAttribute("pageTitle", "Privacy Policy | BuzzingJava");
        model.addAttribute("pageDescription", "Learn what information the Buzzing Java waitlist collects, how it is used and shared, how long it is retained, and how to request correction or deletion.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/privacypolicy/");
        return "privacy-policy";
    }

    @GetMapping({"/terms-of-service", "/terms-of-service/", "/termsofservice", "/termsofservice/"})
    public String termsOfService(Model model) {
        PageModel.addTo(model, properties);
        model.addAttribute("pageTitle", "Terms of Service | BuzzingJava");
        model.addAttribute("pageDescription", "Review the terms for the Buzzing Java website and waitlist, including email consent, early access, site content, and how terms may change before joining.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/termsofservice/");
        return "terms-of-service";
    }

    @GetMapping({"/java-in-30-years", "/java-in-30-years/"})
    public String timeline(Model model) {
        PageModel.addTo(model, properties);
        PageModel.addTimelineMetadata(model, properties);
        model.addAttribute("pageTitle", "Java Timeline: 30 Years of Releases and LTS Versions");
        model.addAttribute("pageDescription", PageModel.timelineDescription(properties));
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/java-in-30-years/");
        model.addAttribute("techArticleJson", PageModel.techArticleJson(properties,
                "https://buzzingjava.com/java-in-30-years/",
                "Java Timeline: 30 Years of Releases and LTS Versions",
                PageModel.JAVA_TIMELINE_ARTICLE_DESCRIPTION,
                properties.timelineLastVerified()));
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/java-in-30-years/", "Home", "Timeline"));
        return "java-in-30-years";
    }

    @GetMapping({"/buzzwords", "/buzzwords/"})
    public String buzzwords(Model model) {
        PageModel.addTo(model, properties);
        model.addAttribute("pageTitle", "Java Buzzwords | BuzzingJava");
        model.addAttribute("pageDescription", "Short explanations of Java buzzwords and their role in durable software.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/buzzwords/");
        model.addAttribute("techArticleJson", PageModel.techArticleJson(properties,
                "https://buzzingjava.com/buzzwords/",
                "Java Buzzwords",
                "Short explanations of Java buzzwords and durable software.",
                "2026-12-08"));
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/buzzwords/", "Home", "Buzzwords"));
        return "buzzwords";
    }

    @GetMapping({"/answers", "/answers/"})
    public String answers(Model model) {
        PageModel.addTo(model, properties);
        model.addAttribute("pageTitle", "Java Answers | BuzzingJava");
        model.addAttribute("pageDescription", "Direct answers about Java, backward compatibility, upgrading safely, and long-lived software.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/answers/");
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/answers/", "Home", "Answers"));
        return "answers";
    }

    @GetMapping({"/book", "/book/"})
    public String book(Model model) {
        PageModel.addTo(model, properties);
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
        model.addAttribute("pageDescription", "Pradeep Gupta writes about Java, financial services software, and engineering judgment.");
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
        model.addAttribute("pageTitle", "Java 8 to 25 Upgrade Guide | BuzzingJava");
        model.addAttribute("pageDescription", "A four-step LTS upgrade guide covering Java 8 to 11, 11 to 17, 17 to 21, and 21 to 25.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/java-8-to-25/");
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/java-8-to-25/", "Home", "Java 8 to 25"));
        return "java-8-to-25";
    }

    @GetMapping({"/notes", "/notes/"})
    public String notes(Model model) {
        PageModel.addTo(model, properties);
        model.addAttribute("pageTitle", "Notes | BuzzingJava");
        model.addAttribute("pageDescription", "Notes and updates from Beyond the Stack Now.");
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
