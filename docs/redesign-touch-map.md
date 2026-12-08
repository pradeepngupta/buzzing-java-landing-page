# Redesign Touch Map

## Paths to edit

- `src/main/resources/application.yml`
- `src/main/java/com/buzzingjava/config/SiteProperties.java`
- `src/main/java/com/buzzingjava/web/PageModel.java`
- `src/main/java/com/buzzingjava/web/LandingPageController.java`
- `src/main/java/com/buzzingjava/export/StaticSiteExporter.java`
- `src/main/resources/templates/index.html`
- `src/main/resources/templates/book-preview.html` (primary `/book-preview/` page is indexable; later/secondary previews may remain noindex)
- `src/main/resources/templates/sample-chapter-2-redirect.html` (unlink/remove from generated output)
- `src/main/resources/templates/privacy-policy.html`
- `src/main/resources/templates/terms-of-service.html`
- New content templates for `/java-in-30-years`, `/buzzwords`, `/answers`, `/book`, `/notes`, and the feature-flagged quiz placeholder
- `src/main/resources/static/css/site.css`
- `src/main/resources/static/js/site.js`
- `src/main/resources/static/sitemap.xml`
- `src/main/resources/static/robots.txt`
- `src/main/resources/static/llms.txt`
- `src/main/resources/static/images/og-image.jpg`
- `src/main/resources/static/feed.xml` or an exporter-generated RSS feed
- `src/main/resources/content/*.json` or matching simple data files, as needed
- `README.md`
- `docs/redesign-touch-map.md`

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

To add a page:

1. Add its route in `LandingPageController`.
2. Add or update a Thymeleaf template.
3. Add content to `application.yml` or a simple JSON/Markdown data file using the existing Spring resource/content pattern.
4. Add an explicit export write in `StaticSiteExporter`, with a clean directory and `index.html` output.
5. Add the canonical URL to `sitemap.xml` and a summary entry to `llms.txt`.
6. Add tests covering export existence and the absence of gated content.
