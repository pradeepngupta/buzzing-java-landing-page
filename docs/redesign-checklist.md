# Redesign Checklist

## Done now

- Neutral, premium, responsive white/black/gray design.
- Shared header, footer, mobile menu, theme toggle, and content templates.
- Java timeline, buzzword reference, answers, JEPs, Java 8-to-25 upgrade guide, book, author, and notes pages.
- Publisher, publication-date, buy, title-reveal, sample, and quiz behavior remains gated.
- Neutral Open Graph image and updated sitemap, robots, llms, and RSS resources.
- Existing waitlist form markup and API/service code left unchanged.
- `/book-preview/` and secondary sample routes return 404 and are not exported or indexed while `sampleChapterLive` is false.
- Newsletter further-reading data is an empty structure until verified article titles, URLs, and reasons are supplied.
- Header navigation uses a right-aligned hamburger; desktop page content scrolls between the header and footer, while mobile keeps only the header sticky.
- Footer links are grouped into four table columns; the homepage hero image slot has been removed.
- Author speaking details now identify the November 28, 2026 meetup talk and link to its YouTube recording; Substack points to the author profile.
- Privacy and terms pages show the December 10, 2026 revision date.

## Dormant until flags flip

- Publisher name (`publisherNamed`)
- Publication date/countdown (`publicationDateShown`)
- Buy or pre-order links (`buyLinksShown`)
- New public title and Book JSON-LD (`bookTitleRevealed`)
- Public sample link and reader (`sampleChapterLive`)
- Extra samples (`extraSampleChaptersShown`)
- Java quiz (`quizEnabled`)

## Waiting on editor wording approval

- Final waitlist explanation outside the existing form
- Final author and book premise copy
- Final chapter outline wording

## Waiting on employer approval

- Confirmation that the employer credibility block is approved
- Confirmation that the views-are-my-own wording is acceptable

## After the book is live

- Enable buy links only after approved public offers exist
- Enable and add the Java quiz
- Add a live sample chapter
- Add verified newsletter posts with relevant page slugs and one-line reasons

# NEEDS YOUR DECISION

- Provide verified Substack article titles, URLs, one-line reasons, and the pages where each is relevant; `further-reading.yml` is empty until then.
- Resolve the old “eleven vs ten” discrepancy. The current config and Q&A set contain ten buzzwords; no claim of eleven is published.
- Old `site.cta.label` remains `"Get the Free Chapter + Launch Price"` because it is also the in-form submit label. Confirm whether you want to replace this old in-form copy, and confirm new copy first.
- The existing in-form "Launch party interest" field and consent wording remain unchanged. Decide whether they should stay or be changed through a separate approved form change.
- Confirm whether the Breakpoints of a Career link should remain `https://breakpoints-of-a-career.vercel.app`.
- Confirm the current LinkedIn follower count if it should be published; no count is currently displayed.

# VERIFY

- Confirm the author credential's Java release range (`1.3 → 25`).
- Confirm JDK 28/29 forecast details and the flagged timeline milestones before publication.
- Confirm Jakarta EE 11's release date and Java SE baseline against the platform specification.
- Confirm Spring Boot 3's Java 17 baseline and framework migration compatibility for the actual versions in use.
- Confirm which removed Java EE/CORBA modules affect the target dependency set.

# Assumptions

- Java 30-year timeline dates and descriptions use widely known platform milestones.
- `2026-12-08` remains the Java timeline verification date; no publication or launch date is inferred.
- Employer names remain hidden unless `credibility.showEmployers` is enabled and approved.
- The existing privacy and terms URLs/content remain at `/privacypolicy/` and `/termsofservice/`.
- FAQ structured data is emitted only on a page displaying the corresponding FAQ content.
