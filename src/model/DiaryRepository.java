package model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class DiaryRepository {
    private static final Path ROOT = Paths.get("entries");
    private static final String EXT = ".json";

    private final ObservableList<DiaryEntry> entries = FXCollections.observableArrayList();

    public DiaryRepository() throws IOException {
        if (!Files.exists(ROOT)) Files.createDirectories(ROOT);
    }

    public ObservableList<DiaryEntry> getEntries() {
        return entries;
    }

    public void loadAll() throws IOException {
        entries.clear();
        if (!Files.exists(ROOT)) return;
        try (var stream = Files.list(ROOT)) {
            for (Path p : stream.filter(f -> f.toString().endsWith(EXT)).collect(Collectors.toList())) {
                entries.add(readEntry(p));
            }
        }
        entries.sort(Comparator.comparing(DiaryEntry::getUpdatedAt).reversed());
    }

    public DiaryEntry createNew(String title) throws IOException {
        DiaryEntry e = new DiaryEntry();
        e.setTitle(title == null || title.isBlank() ? "Untitled" : title.trim());
        save(e);
        entries.add(0, e);
        return e;
    }

    public void save(DiaryEntry entry) throws IOException {
        Path file = ROOT.resolve(entry.getId() + EXT);
        String json = toJson(entry);
        Files.writeString(file, json, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    public void delete(DiaryEntry entry) throws IOException {
        Path file = ROOT.resolve(entry.getId() + EXT);
        if (Files.exists(file)) Files.delete(file);
        entries.remove(entry);
    }

    public void rename(DiaryEntry entry, String newTitle) throws IOException {
        entry.setTitle(newTitle);
        save(entry);
    }

    public List<DiaryEntry> search(String query) {
        if (query == null || query.isBlank()) return new ArrayList<>(entries);
        String q = query.toLowerCase();
        return entries.stream()
                .filter(e -> e.getTitle().toLowerCase().contains(q) || e.getHtmlContent().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    private String toJson(DiaryEntry e) {
        String tags = String.join(",", e.getTags());
        return "{"
                + "\"id\":\"" + escape(e.getId()) + "\","
                + "\"title\":\"" + escape(e.getTitle()) + "\","
                + "\"html\":\"" + escape(e.getHtmlContent()) + "\","
                + "\"createdAt\":\"" + e.getCreatedAt() + "\","
                + "\"updatedAt\":\"" + e.getUpdatedAt() + "\","
                + "\"tags\":\"" + escape(tags) + "\""
                + "}";
    }

    private DiaryEntry readEntry(Path p) throws IOException {
        String s = Files.readString(p, StandardCharsets.UTF_8).trim();
        Map<String, String> m = parseJsonVerySimple(s);
        Set<String> tags = Arrays.stream(m.getOrDefault("tags", "").split(","))
                .filter(t -> !t.isBlank()).collect(Collectors.toSet());
        return new DiaryEntry(
                m.getOrDefault("id", UUID.randomUUID().toString()),
                m.getOrDefault("title", "Untitled"),
                m.getOrDefault("html", ""),
                LocalDateTime.parse(m.getOrDefault("createdAt", LocalDateTime.now().toString())),
                LocalDateTime.parse(m.getOrDefault("updatedAt", LocalDateTime.now().toString())),
                tags
        );
    }

    private String escape(String v) {
        return v.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    private Map<String, String> parseJsonVerySimple(String s) {
        // Minimal naive JSON parser for the controlled format above
        Map<String, String> map = new HashMap<>();
        s = s.replaceAll("^[\\{\\}\\s]+|[\\{\\}\\s]+$", "");
        for (String part : s.split(",\"")) {
            String[] kv = part.replaceFirst("^\"", "").split("\":");
            if (kv.length == 2) {
                String key = kv[0].trim();
                String val = kv[1].trim();
                if (val.startsWith("\"") && val.endsWith("\"")) {
                    val = val.substring(1, val.length() - 1);
                }
                val = val.replace("\\n", "\n").replace("\\\"", "\"").replace("\\\\", "\\");
                map.put(key, val);
            }
        }
        return map;
    }
}
