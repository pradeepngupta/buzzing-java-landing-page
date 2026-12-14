# Redesign Touch Map

## Files changed for the redesign

- `src/main/resources/application.yml` — page copy and metadata, reference URLs, configured dates, answer-related links, author credibility, book outline, timeline, and the sole allowed form-related value `buzzing-java.cta.label`.
- `src/main/java/com/buzzingjava/config/SiteProperties.java`
- `src/main/java/com/buzzingjava/web/PageModel.java`
- `src/main/java/com/buzzingjava/web/LandingPageController.java`
- `src/main/java/com/buzzingjava/web/FurtherReadingHelper.java`
- `src/main/java/com/buzzingjava/export/StaticSiteExporter.java`
- `src/main/java/com/buzzingjava/notes/NoteEntry.java`
- `src/main/java/com/buzzingjava/notes/NotesFeedClient.java`
- `src/main/java/com/buzzingjava/notes/NotesSnapshotService.java`
- `src/main/resources/templates/` — home, book, author, answers, timeline, buzzwords, JEPs, upgrade guide, Java editions, notes, shared fragments, privacy, and terms pages.
- `src/main/resources/static/css/site.css`
- `src/main/resources/static/js/site.js`
- `src/main/resources/static/sitemap.xml`
- `src/main/resources/static/llms.txt`
- `src/main/resources/content/notes-snapshot.yml` — committed RSS snapshot used when fetching is unavailable.
- `src/main/resources/content/notes-curation.yml` — note-to-page mappings using the snapshot titles and subtitles.
- `src/test/java/com/buzzingjava/LandingPageApplicationTests.java`
- `src/test/java/com/buzzingjava/StaticSiteExporterTests.java`
- `src/test/java/com/buzzingjava/notes/NotesFeedClientTests.java`
- `docs/redesign-checklist.md`
- `docs/redesign-touch-map.md`

## Forbidden paths

Do not edit:

- `src/main/java/com/buzzingjava/waitlist/**`
- `src/main/java/com/buzzingjava/config/GoogleSheetsConfig.java`
- `src/main/resources/gsa/**`
- Waitlist form markup, fields, IDs, labels, legends, party options, consent copy, button copy, `data-api-base`, validation, submit handlers, or endpoint usage.
- Render/deploy configuration or n8n configuration.

The only allowed form-related change is the `buzzing-java.cta.label` value in `src/main/resources/application.yml`, set to `Join the waitlist`. If another requested change requires a forbidden path, stop and report it.

## Static export and page additions

`StaticSiteExporter` runs under the `export` Spring profile. It writes named Thymeleaf pages to `dist/`, copies classpath assets, and generates `feed.xml` from the same note entries used by `/notes/`.

The export also writes `404.html` and redirects the retired `/book-preview/`, `/book-preview/change-is-the-only-constant/`, and `/sample-chapter-2/` URLs to `/book/`. The preview route retains its existing feature gate if sample content is restored. Redirects and the 404 page are excluded from the sitemap. Their standalone header and footer mirror the shared site fragments and use root-relative links and assets.

The `/java-editions/` page has its own controller route, template, exporter write, sitemap entry, `llms.txt` entry, breadcrumb, and TechArticle JSON-LD. It contains the Java EE, Jakarta EE, and Java ME release-history tables moved from the timeline.

The notes importer uses `java.net.http.HttpClient` to fetch the Substack RSS feed with a 10-second timeout. It reads title, link, publication date, and subtitle only. On fetch failure, export logs a warning and uses `content/notes-snapshot.yml`; tests mock the feed source and run offline. `content/notes-curation.yml` maps the exact snapshot titles to pages and uses each snapshot subtitle as its one-line reason.

To add another static page:

1. Add its route in `LandingPageController`.
2. Add or update a Thymeleaf template.
3. Add page content or metadata to `application.yml` or a suitable resource.
4. Add an explicit exporter write with a clean output directory and `index.html`.
5. Add its canonical URL and `lastmod` to `sitemap.xml`, and a summary to `llms.txt`.
6. Add tests for route and export behavior, including gated-content assertions where relevant.
