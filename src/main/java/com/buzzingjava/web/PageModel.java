package com.buzzingjava.web;

import com.buzzingjava.config.SiteProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.ui.Model;

public final class PageModel {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final FurtherReadingHelper FURTHER_READING_HELPER = new FurtherReadingHelper();
    private static final String ORGANIZATION_ID = "https://buzzingjava.com/#organization";
    private static final String ORGANIZATION_LOGO = "https://buzzingjava.com/assets/web-app-manifest-512x512.png";
    public static final String JAVA_TIMELINE_ARTICLE_DESCRIPTION =
            "Java 8, 11, 17, 21, and 25 are Oracle-designated LTS releases; JEPs 320, 403, and 504 document platform removals and encapsulation.";

    private PageModel() {}

    public static void addTo(Model model, SiteProperties site) {
        model.addAttribute("site", site);
        model.addAttribute("furtherReadingHelper", FURTHER_READING_HELPER);
        model.addAttribute("assetBasePath", site.seo().basePath());
        model.addAttribute("organizationJson", organizationJson(site));
        model.addAttribute("bookJson", bookJson(site));
        model.addAttribute("eventJson", eventJson(site));
        model.addAttribute("personJson", personJson(site));
        model.addAttribute("websiteJson", websiteJson(site));
    }

    public static void addTimelineMetadata(Model model, SiteProperties site) {
        String ltsVersionsSummary = timelineLtsVersionsSummary(site);
        LocalDate lastVerified = LocalDate.parse(site.timelineLastVerified());
        model.addAttribute("ltsVersionsSummary", ltsVersionsSummary);
        model.addAttribute("lastVerifiedDisplay",
                lastVerified.format(DateTimeFormatter.ofPattern("MMMM d, uuuu", Locale.ENGLISH)));
    }

    public static void addLastModified(Model model, SiteProperties site, String pageKey) {
        addLastModified(model, site, pageKey, null);
    }

    public static void addLastModified(Model model, SiteProperties site, String pageKey, String lastModifiedValue) {
        String configuredDate = site.pageLastModified().get(pageKey);
        LocalDate lastModified = LocalDate.parse(
                lastModifiedValue == null || lastModifiedValue.isBlank() ? configuredDate : lastModifiedValue);
        model.addAttribute("lastUpdatedIso", lastModified.toString());
        model.addAttribute("lastUpdatedDisplay",
                lastModified.format(DateTimeFormatter.ofPattern("MMMM d, uuuu", Locale.ENGLISH)));
    }

    public static void addUpgradeGuideMetadata(Model model, SiteProperties site) {
        LocalDate lastVerified = LocalDate.parse(site.upgradeGuideLastVerified());
        model.addAttribute("upgradeGuideLastVerified", lastVerified.toString());
        model.addAttribute("upgradeGuideLastVerifiedDisplay",
                lastVerified.format(DateTimeFormatter.ofPattern("MMMM d, uuuu", Locale.ENGLISH)));
    }

    public static String timelineDescription(SiteProperties site) {
        return "Oracle's roadmap lists Java LTS releases " + timelineLtsVersionsSummary(site)
                + ". The timeline tracks APIs added, deprecated, and removed in their JDK releases.";
    }

    private static String timelineLtsVersionsSummary(SiteProperties site) {
        String summary = site.ltsReleases().stream()
                .map(release -> release.version() + ("Expected".equals(release.status()) ? " (planned)" : ""))
                .collect(Collectors.joining(", "));
        int lastComma = summary.lastIndexOf(", ");
        if (lastComma >= 0) {
            summary = summary.substring(0, lastComma) + ", and" + summary.substring(lastComma + 1);
        }
        return summary;
    }

    private static String organizationJson(SiteProperties site) {
        return "";
    }

    private static String personJson(SiteProperties site) {
        var person = new HashMap<String, Object>();
        person.put("@context", "https://schema.org");
        person.put("@type", "Person");
        person.put("@id", "https://buzzingjava.com/#author");
        person.put("name", site.author().name());
        person.put("description", site.author().bio());
        person.put("url", "https://buzzingjava.com/author/");
        person.put("sameAs", java.util.Arrays.asList(
                site.author().social().linkedin(),
                site.author().social().x(),
                site.author().social().github(),
                site.author().social().substack()));
        person.put("knowsAbout", java.util.List.of("Java", "JVM", "long-lived software", "system design"));
        return writeJson(person);
    }

    private static String websiteJson(SiteProperties site) {
        var website = new HashMap<String, Object>();
        website.put("@context", "https://schema.org");
        website.put("@type", "WebSite");
        website.put("@id", "https://buzzingjava.com/#website");
        website.put("name", "BuzzingJava");
        website.put("url", "https://buzzingjava.com/");
        website.put("inLanguage", "en");
        website.put("publisher", Map.of("@type", "Person", "@id", "https://buzzingjava.com/#author", "name", site.author().name()));
        return writeJson(website);
    }

    private static String bookJson(SiteProperties site) {
        if (!site.flags().bookTitleRevealed()) return "";
        var book = new java.util.HashMap<String, Object>();
        book.put("@context", "https://schema.org");
        book.put("@type", "Book");
        book.put("name", site.book().title());
        book.put("alternateName", site.book().subtitle());
        book.put("description", site.book().description());
        if (!site.book().launchDateIso().isBlank()) book.put("datePublished", site.book().launchDateIso());
        book.put("author", Map.of("@type", "Person", "name", site.book().author()));
        book.put("inLanguage", site.book().language());
        book.put("genre", site.book().genre());
        return writeJson(book);
    }

    public static String articleJson(SiteProperties site, String canonicalUrl, String headline, String description) {
        var article = new HashMap<String, Object>();
        article.put("@context", "https://schema.org");
        article.put("@type", "Article");
        article.put("@id", canonicalUrl + "#article");
        article.put("mainEntityOfPage", canonicalUrl);
        article.put("headline", headline);
        article.put("description", description);
        article.put("image", "https://buzzingjava.com/images/og-image.jpg");
        article.put("author", Map.of("@type", "Person", "name", site.book().author()));
        return writeJson(article);
    }

    public static String techArticleJson(SiteProperties site, String canonicalUrl, String headline, String description,
                                         String dateModified) {
        var article = new HashMap<String, Object>();
        article.put("@context", "https://schema.org");
        article.put("@type", "TechArticle");
        article.put("@id", canonicalUrl + "#article");
        article.put("mainEntityOfPage", canonicalUrl);
        article.put("headline", headline);
        article.put("description", description);
        article.put("author", Map.of("@type", "Person", "@id", "https://buzzingjava.com/#author", "name", site.author().name()));
        if (!dateModified.isBlank()) article.put("dateModified", dateModified);
        return writeJson(article);
    }

    public static String breadcrumbJson(String canonicalUrl, String... labels) {
        var itemList = new java.util.ArrayList<Object>();
        for (int i = 0; i < labels.length; i++) {
            itemList.add(Map.of("@type", "ListItem", "position", i + 1,
                    "name", labels[i],
                    "item", i == labels.length - 1 ? canonicalUrl : "https://buzzingjava.com/"));
        }
        return writeJson(Map.of("@context", "https://schema.org",
                "@type", "BreadcrumbList", "itemListElement", itemList));
    }

    private static String eventJson(SiteProperties site) {
        if (!site.launchEvent().enabled()) return "";
        var event = new java.util.HashMap<String, Object>();
        event.put("@context", "https://schema.org");
        event.put("@type", "Event");
        event.put("name", site.launchEvent().name());
        event.put("startDate", site.launchEvent().startDate());
        event.put("eventStatus", "https://schema.org/" + site.launchEvent().eventStatus());
        event.put("eventAttendanceMode", "https://schema.org/" + site.launchEvent().eventAttendanceMode());
        event.put("description", site.book().description());
        if (!site.launchEvent().endDate().isBlank()) event.put("endDate", site.launchEvent().endDate());
        if (!site.launchEvent().location().isBlank()) {
            event.put("location", Map.of("@type", "Place", "name", site.launchEvent().location()));
        }
        return writeJson(event);
    }

    public static String faqJson(SiteProperties site) {
        return writeJson(Map.of("@context", "https://schema.org", "@type", "FAQPage", "mainEntity",
                site.answers().stream().map(item -> Map.of(
                        "@type", "Question", "name", item.question(),
                        "acceptedAnswer", Map.of("@type", "Answer", "text", item.answer())))
                        .toList()));
    }

    private static String writeJson(Object value) {
        try {
            return OBJECT_MAPPER.writeValueAsString(value)
                    .replace("<", "\\u003c")
                    .replace(">", "\\u003e")
                    .replace("&", "\\u0026");
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to create structured data", exception);
        }
    }
}
