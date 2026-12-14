# BuzzingJava website

BuzzingJava is a static-first Java engineering reference and book-in-progress site. It is authored with Java 21, Spring Boot 3, Thymeleaf, semantic HTML, vanilla CSS, and minimal vanilla JavaScript.

## Run locally

Prerequisites: Java 21 and Maven 3.8+.

```powershell
mvn spring-boot:run
```

Open `http://localhost:8080`. Run the tests with:

```powershell
mvn test
```

The application health endpoint is available at `http://localhost:8080/actuator/health` locally and at `https://api.buzzingjava.com/actuator/health` in production. It returns `{"status":"UP"}` when the application is healthy.

## Generate static HTML

Build the application, then run the export profile as a non-web process:

```powershell
mvn package
java -jar target/buzzing-java-landing-page-0.1.0-SNAPSHOT.jar --spring.profiles.active=export --spring.main.web-application-type=none
```

The standalone site is written to `dist/` with `index.html`, `css/`, `js/`, `images/`, `fonts/`, and root-level SEO files including `robots.txt`, `sitemap.xml`, and `llms.txt`. It can be opened from a static host without Spring Boot. The exporter renders the same Thymeleaf template and copies classpath assets.

## CI/CD

GitHub Actions runs `mvn verify` for pushes and pull requests. It exports the standalone site to `dist/`, installs pinned Terser and clean-css versions in the runner's temporary directory, and minifies the exported `js/site.js` and `css/site.css` before uploading it. No Node.js dependencies or minification scripts are added to the project. The source files in `src/main/resources/static/` remain unchanged, and the deployed asset URLs remain the same. Pushes to `main` or `master` deploy `dist/` to GitHub Pages, then trigger a Spring Boot deployment on Render.

To enable the deployments:

1. Set the repository's **Pages** source to **GitHub Actions**.
2. Create a Render Web Service for this project using the Docker deployment option.
3. Connect the repo and use the included `Dockerfile` as the build configuration. Render will expose the app on the `PORT` environment variable automatically.
4. Create a Render deploy hook and save its URL as the GitHub repository secret `RENDER_DEPLOY_HOOK_URL`.

Render supplies the `PORT` environment variable; the application uses it automatically and falls back to port `8080` locally. Dockerized deployment should keep the app listening on `$PORT`, which Spring Boot reads from `application.yml`. Pull requests run CI only and do not deploy.

## Configuration

All page content is in `src/main/resources/application.yml`, bound to the typed `SiteProperties` model. The page does not scatter book details through templates.

- `cta.mode` supports `waitlist` and is structured for a future `buy` mode; all CTA instances use the shared label and link.
- The waitlist counter is loaded from the Google Sheet through the cached waitlist count endpoint.
- `freebie.enabled`, `publisherNamed`, `publicationDateShown`, `buyLinksShown`, `bookTitleRevealed`, and `sampleChapterLive` remain false. Do not expose sample pages, title data, Book JSON-LD, dates, or offers before approved copy and the relevant flag.
- FAQPage JSON-LD must only be emitted on a page that visibly displays the same FAQ entries.
- Person and WebSite JSON-LD use the public name BuzzingJava. Book JSON-LD is conditional on `flags.bookTitleRevealed`.
- Launch event schema is controlled by `launch-event.enabled`; unknown location data is intentionally omitted.
- Local Spring Boot pages use the same-origin API by default. The static export calls the API custom domain when `WAITLIST_API_BASE` is set (the GitHub Actions workflow sets it to `https://api.buzzingjava.com`; Render hosts the service behind that domain).
- Configure Render's `WAITLIST_ALLOWED_ORIGINS` environment variable with a comma-separated list of allowed site origins. The default allows `https://pradeepngupta.github.io`, `https://buzzingjava.com`, and `https://www.buzzingjava.com`.
- Actuator exposes only the health endpoint, with component details hidden. Render's free web service can still spin down after inactivity; an in-process scheduled ping cannot prevent that because the process is suspended. Use an external uptime monitor or Render's always-on instance option when continuous availability is required.

## Redesign structure

- Shared Thymeleaf header, footer, theme toggle, waitlist include, and page-shell styles live under `src/main/resources/templates/fragments.html`.
- Reference pages: Java Timeline (`/java-in-30-years/`), Buzzwords (`/buzzwords/`), FAQs (`/answers/`), JEPs (`/jeps/`), and the Java 8 to 25 guide (`/java-8-to-25/`); project pages include `/book/`, `/author/`, and `/notes/`, plus the privacy and terms URLs.
- `/book-preview/` and its secondary sample routes return 404 when the sample flag is off or the corresponding content file is missing. A renewed, approved sample belongs under `src/main/resources/content/`; the routes are omitted from static export, sitemap, and `llms.txt` while unavailable.
- `src/main/resources/content/notes-curation.yml` maps verified notes to relevant pages using their snapshot subtitles as reasons. A page renders no newsletter section without a matching article; an article can name at most three pages and each page displays at most three.
- The quiz route is present as a noindex placeholder and is omitted from static export while `flags.quizEnabled` is false.
- Content is configured in `buzzing-java` sections in `application.yml` or can be added as resource data following the same typed model pattern.

### Adding a page

1. Add a controller mapping in `LandingPageController`.
2. Add a Thymeleaf template under `src/main/resources/templates/`.
3. Add content to `application.yml`, or add a simple JSON/Markdown resource and bind or read it through a small content class.
4. In `StaticSiteExporter`, call `exportPage(...)` and set the page title, description, canonical URL, and page-specific JSON-LD.
5. Add the canonical URL to `static/sitemap.xml`, a short entry to `static/llms.txt`, and a test that proves export output.

### Adding an Answer

Add an entry to `buzzing-java.answers` in `application.yml` with `slug`, `question`, `answer`, and `expansion`. The `/answers/` template renders the entry. Do not add FAQPage JSON-LD unless the same FAQ is visible on that page.

### Feature flags

All flags default to false in `application.yml`:

- `publisherNamed`
- `publicationDateShown`
- `buyLinksShown`
- `bookTitleRevealed`
- `sampleChapterLive`
- `extraSampleChaptersShown`
- `quizEnabled`

`publisherNamed`, `publicationDateShown`, `buyLinksShown`, `bookTitleRevealed`, and `sampleChapterLive` are false. Public title reveal content must not be added until `bookTitleRevealed` is true. When `sampleChapterLive` is false, sample routes are unavailable and are not exported or indexed.

The existing waitlist form's legacy submit label is intentionally unchanged. It contains old free-chapter/launch-price wording and needs an approved replacement through a separate form-copy decision.

### Landing-slot UTM convention

The existing manuscript landing slot should use `utm_source`, `utm_medium`, and `utm_campaign`:

- `source`: the referring surface, such as `qr`, `linkedin`, `substack`, or `email`
- `medium`: the placement type, such as `qr`, `post`, `newsletter`, or `bio`
- `campaign`: the stable named campaign, such as `book-launch`

Example: `https://buzzingjava.com/book/?utm_source=qr&utm_medium=manuscript&utm_campaign=book-launch`

The waitlist JavaScript already captures these parameters and includes them in the separate waitlist API payload. No redirects or short-link hosts are created in this repository.

## Static export

`StaticSiteExporter` is active under the `export` profile. It creates `dist/`, renders each named Thymeleaf template, and copies CSS, JavaScript, images, sitemap, robots, llms, and RSS resources. Add a clean URL directory and `index.html` export for every new public page. The existing waitlist form markup and API/service code are intentionally outside the redesign boundary.

## Architecture and future work

The current flow is `Spring Boot + Thymeleaf -> responsive landing page -> static dist/ export`. Further-reading entries are loaded from `content/notes-curation.yml`; use the exact title and subtitle from the committed notes snapshot and no more than three relevant page slugs per article.

The waitlist validates the request, checks the configured Google Sheet email column for duplicates, and appends new signups to the sheet.

The waitlist API is available at `GET /api/waitlist/count`, which returns the real non-empty email-row count with a 60-second in-memory cache, and `POST /api/waitlist`, which returns `{ "message": "You are on the list!" }` for both new and duplicate signups.
