package com.buzzingjava.notes;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class NotesFeedClientTests {
    @Test
    void parsesOnlyPostMetadataAndSubtitle() throws Exception {
        String feed = """
                <rss xmlns:itunes="http://www.itunes.com/dtds/podcast-1.0.dtd"
                     xmlns:content="http://purl.org/rss/1.0/modules/content/" version="2.0">
                  <channel>
                    <item>
                      <title>Java release notes</title>
                      <link>https://beyondthestacknow.substack.com/p/java-release-notes</link>
                      <pubDate>Tue, 08 Dec 2026 10:00:00 GMT</pubDate>
                      <itunes:subtitle>A short summary.</itunes:subtitle>
                      <description>Long article text is not used.</description>
                      <content:encoded><![CDATA[Full article body is not used.]]></content:encoded>
                    </item>
                    <item>
                      <title>Metadata only</title>
                      <link>https://beyondthestacknow.substack.com/p/metadata-only</link>
                      <pubDate>Mon, 07 Dec 2026 10:00:00 GMT</pubDate>
                      <description>Description is not treated as a subtitle.</description>
                    </item>
                  </channel>
                </rss>
                """;

        assertThat(NotesFeedClient.parse(feed))
                .containsExactly(
                        new NoteEntry("Java release notes",
                                "https://beyondthestacknow.substack.com/p/java-release-notes",
                                LocalDate.of(2026, 12, 8), "A short summary."),
                        new NoteEntry("Metadata only",
                                "https://beyondthestacknow.substack.com/p/metadata-only",
                                LocalDate.of(2026, 12, 7), ""));
    }

    @Test
    void rejectsExternalPostLinks() {
        String feed = """
                <rss version="2.0">
                  <channel>
                    <item>
                      <title>Java release notes</title>
                      <link>https://example.com/post</link>
                      <pubDate>Tue, 08 Dec 2026 10:00:00 GMT</pubDate>
                    </item>
                  </channel>
                </rss>
                """;

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> NotesFeedClient.parse(feed))
                .isInstanceOf(java.io.IOException.class)
                .hasMessageContaining("unexpected link host");
    }
}
