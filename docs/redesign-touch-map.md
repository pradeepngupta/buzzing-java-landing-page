# Redesign Touch Map

## Paths to edit

- `src/main/resources/application.yml`
- `src/main/resources/content/further-reading.yml`
- `src/main/java/com/buzzingjava/config/SiteProperties.java`
- `src/main/java/com/buzzingjava/web/PageModel.java`
- `src/main/java/com/buzzingjava/web/LandingPageController.java`
- `src/main/java/com/buzzingjava/export/StaticSiteExporter.java`
- `src/main/resources/templates/fragments.html`
- `src/main/resources/templates/index.html`
- `src/main/resources/templates/book-preview.html` (render only when `flags.sampleChapterLive` is true)
- `src/main/resources/templates/sample-chapter-2-redirect.html` (dormant while sample flag is false)
- `src/main/resources/templates/privacy-policy.html`
- `src/main/resources/templates/terms-of-service.html`
- New content templates for `/java-in-30-years`, `/buzzwords`, `/answers`, `/jeps`, `/java-8-to-25`, `/book`, `/author`, `/notes`, and the feature-flagged quiz placeholder
- `src/main/resources/static/css/site.css`
- `src/main/resources/static/js/site.js`
- `src/main/resources/static/sitemap.xml`
- `src/main/resources/static/robots.txt`
- `src/main/resources/static/llms.txt`
- `src/main/resources/static/images/og-image.jpg`
- `src/main/resources/static/feed.xml` or an exporter-generated RSS feed
- `src/main/resources/content/*.yml` or matching simple data files, as needed
- `README.md`
- `docs/redesign-checklist.md`
- `docs/redesign-touch-map.md`
- `src/test/java/com/buzzingjava/LandingPageApplicationTests.java`
- `src/test/java/com/buzzingjava/StaticSiteExporterTests.java`

## Forbidden paths

Do not edit:

- `src/main/java/com/buzzingjava/waitlist/**`
- `src/main/java/com/buzzingjava/config/GoogleSheetsConfig.java`
- `src/main/resources/gsa/**`
- Waitlist markup, field names, IDs, labels, legends, party options, consent copy, button copy, `data-api-base`, validation, submit handlers, or waitlist endpoint usage
- Render/deploy configuration and n8n configuration

If a required change needs either waitlist API/service code or waitlist form markup/code, stop and report it instead of changing it.

## Static export and adding pages

`StaticSiteExporter` runs under the `export` Spring profile. It creates `dist/`, processes named Thymeleaf templates with `TemplateEngine`, and copies classpath resources such as CSS, JavaScript, images, `robots.txt`, `sitemap.xml`, and `llms.txt`.

Newsletter data belongs in `src/main/resources/content/further-reading.yml`. Keep it empty until verified Substack article titles, URLs, and one-line reasons are provided; each article can name one to three relevant page slugs. Sample routes and their static output remain disabled while `flags.sampleChapterLive` is false and must not appear in the sitemap or `llms.txt`.

To add a page:

1. Add its route in `LandingPageController`.
2. Add or update a Thymeleaf template.
3. Add content to `application.yml` or a simple JSON/Markdown data file using the existing Spring resource/content pattern.
4. Add an explicit export write in `StaticSiteExporter`, with a clean directory and `index.html` output.
5. Add the canonical URL to `sitemap.xml` and a summary entry to `llms.txt`.
6. Add tests covering export existence and the absence of gated content.
