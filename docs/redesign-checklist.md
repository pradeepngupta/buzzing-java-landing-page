# Redesign Checklist

## Completed

- Applied a monochrome responsive design with a light/dark toggle, accessible navigation, and a CSS-grid footer.
- Reordered the home and book pages; kept the existing waitlist form markup and behavior unchanged.
- Named the page FAQs in visible navigation and metadata, and limited FAQPage JSON-LD to the 14 visible answers on `/answers/`.
- Added configured page dates, source URLs, and sitemap `lastmod` values.
- Kept page dates and sitemap `lastmod` values manual in `application.yml`; the rendered main-content hash baseline is `docs/site_export/page-hashes.json`. Bump a page date and refresh its hash when its main content changes; maintain “Last verified” separately.
- Added the Java editions release-history page at `/java-editions/` and linked it from the timeline and Reference menu.
- Added the notes feed importer, committed snapshot, offline fallback, curated article mappings, UTM-tracked links, and generated RSS feed.
- Added the author photo when present, plain-text professional experience, and revised credibility copy.
- Kept new book title, publisher name, publication date, buy links, and sample chapter content unpublished while the corresponding flags are false.
- Kept the waitlist form unchanged; `STAY IN TOUCH` remains outside the form.
- Updated static export tests and documentation for the new page, notes import, and configured metadata.

## NEEDS YOUR DECISION

- Review the unchanged in-form wording: “Launch party interest,” “Three quick details and one tap,” “as launch gets closer,” and “Buzzing Java” in the consent text. The privacy policy correctly refers to the launch-party field while it remains in the form.
- Approve or revise the outline part names “The Buzzwords, Reclaimed” and “The Next Era.”
- Decide whether the ten buzzwords map to specific book chapters; the site only says this reference groups related ideas into ten.
- Confirm that the timeline and upgrade guide do not overlap improperly with book Appendices A and D.
- Approve showing IBM, Cisco, and JPMorgan Chase under “Professional experience.”
- Confirm the meetup venue retained in configuration; the public author page shows only “Bengaluru.”
- Review privacy details with legal counsel: retention period, cross-border processing, and consent wording.

## VERIFY

- Confirm the author's Java 1.3-to-Java 25 experience range and the listed credential names against the author's records.
- Confirm that the author's LinkedIn audience remains at least 3,800 before publishing that figure.
- Recheck future Java release forecasts against the current Oracle roadmap before publication.
- Confirm the exact versions and dependency set relevant to the Spring Boot and removed Java EE/CORBA migration notes.

## Gated content

- Do not publish a new book title, publisher name, publication date, buy link, or Book JSON-LD while its flag is false.
- Do not publish sample-chapter content or links while `sampleChapterLive` is false.
- Keep quiz functionality disabled until its content and behavior are approved.
- Keep each `content/notes-curation.yml` title and reason aligned with the committed notes snapshot.
