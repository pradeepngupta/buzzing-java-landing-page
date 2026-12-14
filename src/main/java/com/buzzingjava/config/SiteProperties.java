package com.buzzingjava.config;

import java.util.List;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "buzzing-java")
public record SiteProperties(
        Book book,
        Cta cta,
        Flags flags,
        Waitlist waitlist,
        Freebie freebie,
        Credibility credibility,
        List<Perk> perks,
        Seo seo,
        Organization organization,
        LaunchEvent launchEvent,
        String apiBase,
        Author author,
        String timelineLastVerified,
        String upgradeGuideLastVerified,
        Map<String, String> pageLastModified,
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

    public record Perk(String title, String description) {}

    public record Seo(String title, String description, String canonicalUrl, String ogUrl, String basePath, String ogImage, String ogSiteName, String ogImageType, String ogImageAlt, int ogImageWidth, int ogImageHeight, String xName) {}

    public record Organization(List<String> sameAs) {}

    public record Author(String name, String bio, String fullBio, String photo, Social social,
                         String newsletterUrl, List<Speaking> speaking) {
        public record Social(String linkedin, String x, String github, String substack) {}
    }

    public record Speaking(String group, String topic, String host, String date,
                           String dateLabel, String venue, String city, String videoUrl) {}

    public record TimelineItem(String year, String title, String description, String verification) {}

    public record TimelineSection(String title, List<TimelineEntry> entries, String dividerBefore) {}

    public record TimelineEntry(String anchor, String year, String version, String lts,
                                String happened, String impact, String verification,
                                String dividerBefore, String codename,
                                String marker, String markerLink, String title, String footnote) {}

    public record LtsRelease(String version, String releaseDate, String notable, String status) {}

    public record JavaEeRelease(String version, String releaseDate, String minimumJavaSe, String notable) {}

    public record JavaMeRelease(String specification, String finalDate, String notable) {}

    public record TimelineSource(String label, String url, String category) {}

    public record Buzzword(String slug, String title, String shortAnswer, String answerSlug) {}

    public record Answer(String slug, String buzzwordSlug, String buzzwordTitle,
                         String question, String answer, String expansion,
                         String relatedUrl, String relatedLabel,
                         String relatedUrlSecondary, String relatedLabelSecondary) {}

    public record JepGroup(String buzzword, String slug, List<Jep> entries) {}

    public record Jep(String number, String name, String jdkVersion, String status,
                      String stable, String change, String verify) {}

    public record Chapter(String number, String part, String appendix, String title) {}

    public record FurtherReading(String title, String url, String reason, List<String> pages) {}

    public record LandingSlots(boolean shortLinksEnabled, boolean quizPlaceholderEnabled) {}
    
    public record LaunchEvent(boolean enabled, String name, String startDate, String endDate,
                              String eventStatus, String eventAttendanceMode, String location) {}
}
