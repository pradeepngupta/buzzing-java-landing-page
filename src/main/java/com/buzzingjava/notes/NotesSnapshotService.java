package com.buzzingjava.notes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

@Service
public class NotesSnapshotService {
    private static final Logger LOGGER = LoggerFactory.getLogger(NotesSnapshotService.class);
    private static final Path SNAPSHOT_PATH = Path.of("src/main/resources/content/notes-snapshot.yml");
    private static final int MAX_NOTES = 20;
    private final NotesFeedClient feedClient;

    public NotesSnapshotService(NotesFeedClient feedClient) {
        this.feedClient = feedClient;
    }

    public List<NoteEntry> refreshForExport() throws IOException {
        List<NoteEntry> entries;
        boolean fetched = false;
        try {
            entries = feedClient.fetch();
            fetched = true;
        } catch (IOException exception) {
            LOGGER.warn("Substack feed fetch failed; using the committed notes snapshot.", exception);
            entries = readSnapshot();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            LOGGER.warn("Substack feed fetch was interrupted; using the committed notes snapshot.", exception);
            entries = readSnapshot();
        }
        List<NoteEntry> newest = newestFirst(entries);
        if (fetched) {
            writeSnapshot(newest);
        }
        return newest;
    }

    public List<NoteEntry> readSnapshot() throws IOException {
        try (var input = new ClassPathResource("content/notes-snapshot.yml").getInputStream()) {
            Object document = new Yaml(new SafeConstructor(new LoaderOptions())).load(input);
            if (!(document instanceof Map<?, ?> root) || !(root.get("notes") instanceof List<?> rows)) {
                throw new IOException("The committed notes snapshot must contain a notes list");
            }
            List<NoteEntry> entries = new ArrayList<>();
            for (Object row : rows) {
                if (!(row instanceof Map<?, ?> fields)) {
                    throw new IOException("A notes snapshot entry must be a mapping");
                }
                String title = requiredString(fields, "title");
                String link = NotesFeedClient.validateLink(requiredString(fields, "link"));
                LocalDate date;
                try {
                    date = LocalDate.parse(requiredString(fields, "date"));
                } catch (java.time.format.DateTimeParseException exception) {
                    throw new IOException("A notes snapshot entry has an invalid date", exception);
                }
                String subtitle = optionalString(fields, "subtitle");
                entries.add(new NoteEntry(title, link, date, subtitle));
            }
            return newestFirst(entries);
        } catch (org.yaml.snakeyaml.error.YAMLException exception) {
            throw new IOException("Unable to parse the committed notes snapshot", exception);
        }
    }

    private void writeSnapshot(List<NoteEntry> entries) throws IOException {
        StringBuilder yaml = new StringBuilder("notes:\n");
        for (NoteEntry entry : entries) {
            yaml.append("  - title: ").append(quote(entry.title())).append('\n')
                    .append("    link: ").append(quote(entry.link())).append('\n')
                    .append("    date: ").append(quote(entry.date().toString())).append('\n')
                    .append("    subtitle: ").append(quote(entry.subtitle())).append('\n');
        }
        Files.createDirectories(SNAPSHOT_PATH.getParent());
        Files.writeString(SNAPSHOT_PATH, yaml, StandardCharsets.UTF_8);
    }

    private List<NoteEntry> newestFirst(List<NoteEntry> entries) {
        return entries.stream()
                .sorted(Comparator.comparing(NoteEntry::date).reversed())
                .limit(MAX_NOTES)
                .toList();
    }

    private String requiredString(Map<?, ?> values, String key) throws IOException {
        Object value = values.get(key);
        if (!(value instanceof String text) || text.isBlank()) {
            throw new IOException("The notes snapshot entry is missing " + key);
        }
        return text;
    }

    private String optionalString(Map<?, ?> values, String key) throws IOException {
        Object value = values.get(key);
        if (value == null) {
            return "";
        }
        if (!(value instanceof String text)) {
            throw new IOException("The notes snapshot entry has an invalid " + key);
        }
        return text;
    }

    private String quote(String value) {
        return "\"" + value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n") + "\"";
    }
}
