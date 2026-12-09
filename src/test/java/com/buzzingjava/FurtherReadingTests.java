package com.buzzingjava;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
    "buzzing-java.further-reading[0].title=Verified test article one",
    "buzzing-java.further-reading[0].url=https://newsletter.example/p/one?ref=mail#java",
    "buzzing-java.further-reading[0].reason=Relevant to delivered JEPs.",
    "buzzing-java.further-reading[0].pages[0]=jeps",
    "buzzing-java.further-reading[1].title=Verified test article two",
    "buzzing-java.further-reading[1].url=https://newsletter.example/p/two",
    "buzzing-java.further-reading[1].reason=Relevant to JDK release changes.",
    "buzzing-java.further-reading[1].pages[0]=jeps",
    "buzzing-java.further-reading[2].title=Verified test article three",
    "buzzing-java.further-reading[2].url=https://newsletter.example/p/three",
    "buzzing-java.further-reading[2].reason=Relevant to the JEP review.",
    "buzzing-java.further-reading[2].pages[0]=jeps",
    "buzzing-java.further-reading[3].title=Verified test article four",
    "buzzing-java.further-reading[3].url=https://newsletter.example/p/four",
    "buzzing-java.further-reading[3].reason=Not shown after the page limit.",
    "buzzing-java.further-reading[3].pages[0]=jeps"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FurtherReadingTests {
    @Autowired MockMvc mockMvc;

    @Test
    void rendersAtMostThreeRelevantArticlesWithTrackedLinks() throws Exception {
        String jeps = mockMvc.perform(get("/jeps/"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        assertThat(jeps)
            .contains("From the newsletter", "Verified test article one",
                "Verified test article two", "Verified test article three",
                "https://newsletter.example/p/one?ref=mail&amp;utm_source=buzzingjava"
                    + "&amp;utm_medium=site&amp;utm_campaign=further-reading#java",
                "target=\"_blank\" rel=\"noopener\"")
            .doesNotContain("Verified test article four");
        assertThat(countOccurrences(jeps, "class=\"newsletter-reading\"")).isEqualTo(1);

        String author = mockMvc.perform(get("/author/"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        assertThat(author).doesNotContain("Verified test article one", "From the newsletter");
    }

    private int countOccurrences(String value, String target) {
        return (value.length() - value.replace(target, "").length()) / target.length();
    }
}
