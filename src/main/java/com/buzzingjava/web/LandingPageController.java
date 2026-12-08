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
        String description = "Read the free sample chapter of Buzzing Java: why Java's 11 buzzwords are engineering contracts that make software last. Coming Soon.";
        String canonicalUrl = "https://buzzingjava.com/book-preview/";
        model.addAttribute("previewPages", bookPreviewContent.pages());
        model.addAttribute("previewLabel", "SAMPLE CHAPTER / 01");
        model.addAttribute("previewTitle", headline);
        model.addAttribute("previewDescription", "A two-page preview from <em>Buzzing Java</em>. Turn through the opening pages of the chapter.");
        model.addAttribute("previewRobots", "noindex, nofollow");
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
        model.addAttribute("redirectTarget", "/book-preview/change-is-the-only-constant");
        return "sample-chapter-2-redirect";
    }

    @GetMapping({"/privacy-policy", "/privacy-policy/", "/privacypolicy", "/privacypolicy/"})
    public String privacyPolicy(Model model) {
        PageModel.addTo(model, properties);
        model.addAttribute("pageTitle", "Privacy Policy | BuzzingJava");
        model.addAttribute("pageDescription", "Learn what information the BuzzingJava waitlist collects and how it is used.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/privacypolicy/");
        return "privacy-policy";
    }

    @GetMapping({"/terms-of-service", "/terms-of-service/", "/termsofservice", "/termsofservice/"})
    public String termsOfService(Model model) {
        PageModel.addTo(model, properties);
        model.addAttribute("pageTitle", "Terms of Service | BuzzingJava");
        model.addAttribute("pageDescription", "Review the terms for the BuzzingJava website and waitlist.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/termsofservice/");
        return "terms-of-service";
    }

    @GetMapping({"/java-in-30-years", "/java-in-30-years/"})
    public String timeline(Model model) {
        PageModel.addTo(model, properties);
        model.addAttribute("pageTitle", "Java in 30 Years | BuzzingJava");
        model.addAttribute("pageDescription", "A concise timeline of Java inflection points and why they matter for long-lived software.");
        model.addAttribute("canonicalUrl", "https://buzzingjava.com/java-in-30-years/");
        model.addAttribute("techArticleJson", PageModel.techArticleJson(properties,
                "https://buzzingjava.com/java-in-30-years/",
                "Java in 30 Years",
                "A timeline of Java inflection points and their significance for long-lived software.",
                "2026-12-08"));
        model.addAttribute("breadcrumbJson", PageModel.breadcrumbJson(
                "https://buzzingjava.com/java-in-30-years/", "Home", "Java in 30 Years"));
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
