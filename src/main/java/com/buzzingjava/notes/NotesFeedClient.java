package com.buzzingjava.notes;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

@Component
public class NotesFeedClient {
    private static final URI FEED_URI = URI.create("https://beyondthestacknow.substack.com/feed");
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);
    private final HttpClient httpClient;

    public NotesFeedClient() {
        this(HttpClient.newBuilder().connectTimeout(REQUEST_TIMEOUT).build());
    }

    NotesFeedClient(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public List<NoteEntry> fetch() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(FEED_URI)
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", "application/rss+xml, application/xml")
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Substack feed returned HTTP " + response.statusCode());
        }
        return parse(response.body());
    }

    static List<NoteEntry> parse(String xml) throws IOException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            var builder = factory.newDocumentBuilder();
            var document = builder.parse(new InputSource(new StringReader(xml)));
            NodeList items = document.getElementsByTagName("item");
            List<NoteEntry> entries = new ArrayList<>();
            for (int index = 0; index < items.getLength(); index++) {
                Element item = (Element) items.item(index);
                String title = childText(item, "title");
                String link = validateLink(childText(item, "link"));
                LocalDate date = ZonedDateTime.parse(childText(item, "pubDate"),
                        DateTimeFormatter.RFC_1123_DATE_TIME).toLocalDate();
                String subtitle = childTextOrEmpty(item, "itunes:subtitle");
                entries.add(new NoteEntry(title, link, date, plainText(subtitle)));
            }
            return entries;
        } catch (javax.xml.parsers.ParserConfigurationException | SAXException
                 | java.time.format.DateTimeParseException exception) {
            throw new IOException("Unable to parse the Substack RSS metadata", exception);
        }
    }

    static String validateLink(String value) throws IOException {
        try {
            URI link = URI.create(value);
            if (!"https".equalsIgnoreCase(link.getScheme())
                    || !"beyondthestacknow.substack.com".equalsIgnoreCase(link.getHost())) {
                throw new IOException("Substack feed item uses an unexpected link host");
            }
            return link.toString();
        } catch (IllegalArgumentException exception) {
            throw new IOException("Substack feed item has an invalid link", exception);
        }
    }

    private static String childText(Element parent, String tagName) throws IOException {
        String value = childTextOrEmpty(parent, tagName);
        if (value.isBlank()) {
            throw new IOException("Substack feed item is missing " + tagName);
        }
        return value;
    }

    private static String childTextOrEmpty(Element parent, String tagName) {
        NodeList matches = parent.getElementsByTagName(tagName);
        return matches.getLength() == 0 ? "" : matches.item(0).getTextContent().trim();
    }

    private static String plainText(String value) {
        return HtmlUtils.htmlUnescape(value.replaceAll("(?s)<[^>]*>", " "))
                .replaceAll("\\s+", " ")
                .trim();
    }
}
