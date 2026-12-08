# Redesign Checklist

## Done now

- Neutral, premium, responsive white/black/gray design.
- Shared header, footer, theme toggle, and content templates.
- Java timeline, buzzword reference, answers, book, and notes pages.
- Flagged countdown, buy, reveal, sample, and quiz behavior.
- Neutral Open Graph image and updated sitemap, robots, llms, and RSS resources.
- Existing waitlist form markup and API/service code left unchanged.
- Primary `/book-preview/` route is indexable and included in sitemap and llms.txt.
- Secondary old sample routes remain unlinked and noindex; they are not exported.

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
- Replace placeholder notes entries with real posts and publication dates

# NEEDS YOUR DECISION

- Old `site.cta.label` remains `"Get the Free Chapter + Launch Price"` because it is also the in-form submit label. Confirm whether you want to replace this old in-form copy, and confirm new copy first.
- The existing in-form "Launch party interest" field and consent wording remain unchanged. Decide whether they should stay or be changed through a separate approved form change.
- Confirm whether the Breakpoints of a Career link should remain `https://breakpoints-of-a-career.vercel.app`.
- Confirm exact LinkedIn follower value and whether `3,800+` is current.

# VERIFY

- `Spoke at Bengaluru Java User Group — Java compact object headers` — past event details and date.
- `3,800+ LinkedIn followers` — current follower count.
- `Java 1.3 → 25` — journey label uses no year count.

# Assumptions

- Java 30-year timeline dates and descriptions use widely known platform milestones.
- `2026-12-08` is used only as a review/update date; no publication or launch date is inferred.
- The first-page and second-page employer placements are plain text only.
- The existing privacy and terms URLs/content remain at `/privacypolicy/` and `/termsofservice/`.
- Placeholder note entries point to the Substack profile until exact posts and dates are approved.
