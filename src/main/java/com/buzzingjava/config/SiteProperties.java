package com.buzzingjava.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "buzzing-java")
public record SiteProperties(
        Book book,
        Cta cta,
        Flags flags,
        Waitlist waitlist,
        Freebie freebie,
        Credibility credibility,
        List<Teaser> teasers,
        List<Perk> perks,
        Seo seo,
        Organization organization,
        List<Faq> faq,
        LaunchEvent launchEvent,
        String apiBase,
        Author author,
        String timelineLastVerified,
        List<TimelineItem> timeline,
        List<TimelineSection> timelineSections,
        List<LtsRelease> ltsReleases,
        List<JavaEeRelease> javaEeReleases,
        List<JavaMeRelease> javaMeReleases,
        List<TimelineSource> timelineSources,
        List<Buzzword> buzzwords,
        List<Answer> answers,
        List<JepGroup> jepGroups,
        List<FurtherReading> furtherReading,
        List<Chapter> chapters,
        LandingSlots landingSlots) {

    public record Book(String title, String subtitle, String author, String launchDate,
                       String launchDateIso, String description, String genre, String language) {}

    public record Cta(String label, String nonFormLabel, String mode, String link) {}

    public record Flags(boolean publisherNamed, boolean publicationDateShown, boolean buyLinksShown,
                        boolean bookTitleRevealed, boolean sampleChapterLive,
                        boolean extraSampleChaptersShown, boolean quizEnabled) {}

    public record Waitlist(Counter counter, List<String> partyOptions, List<String> expectations) {
        public record Counter(boolean enabled, int threshold) {}
    }

    public record Freebie(boolean enabled, int quantity, String title, String description) {}

    public record Credibility(boolean showEmployers, List<String> employers, List<Credential> items) {}

    public record Credential(String value, String label, boolean show, String date,
                             String url, String linkedinFollowers, String anchor) {}

    public record Teaser(String number, String title, String description) {}

    public record Perk(String title, String description) {}

    public record Seo(String title, String description, String canonicalUrl, String ogUrl, String basePath, String ogImage, String ogSiteName, String ogImageType, String ogImageAlt, int ogImageWidth, int ogImageHeight, String xName) {}

    public record Organization(List<String> sameAs) {}

    public record Faq(String question, String answer) {}

    public record Author(String name, String bio, String photo, Social social, List<Speaking> speaking) {
        public record Social(String linkedin, String x, String github, String substack) {}
    }

    public record Speaking(String group, String topic, String host, String date,
                           String dateLabel, String venue) {}

    public record TimelineItem(String year, String title, String description, String verification) {}

    public record TimelineSection(String title, List<TimelineEntry> entries) {}

    public record TimelineEntry(String anchor, String year, String version, String lts,
                                String happened, String impact, String verification,
                                String dividerBefore, String codename,
                                String marker, String markerLink, String title) {}

    public record LtsRelease(String version, String releaseDate, String notable, String status) {}

    public record JavaEeRelease(String version, String releaseDate, String minimumJavaSe, String notable) {}

    public record JavaMeRelease(String specification, String finalDate, String notable) {}

    public record TimelineSource(String label, String url) {}

    public record Buzzword(String slug, String title, String shortAnswer, String answerSlug) {}

    public record Answer(String slug, String buzzwordSlug, String buzzwordTitle,
                         String question, String answer, String expansion) {}

    public record JepGroup(String buzzword, String slug, List<Jep> entries) {}

    public record Jep(String number, String name, String jdkVersion, String status,
                      String stable, String change, String verify) {}

    public record Chapter(String title, String part) {}

    public record FurtherReading(String title, String url, String reason, List<String> pages) {}

    public record LandingSlots(boolean shortLinksEnabled, boolean quizPlaceholderEnabled) {}
    
    public record LaunchEvent(boolean enabled, String name, String startDate, String endDate,
                              String eventStatus, String eventAttendanceMode, String location) {}
}
