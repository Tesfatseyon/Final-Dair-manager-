package model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class DiaryEntry {
    private final String id;
    private String title;
    private String htmlContent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Set<String> tags = new HashSet<>();

    public DiaryEntry() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.title = "Untitled";
        this.htmlContent = "";
    }

    public DiaryEntry(String id, String title, String htmlContent,
                      LocalDateTime createdAt, LocalDateTime updatedAt, Set<String> tags) {
        this.id = id;
        this.title = title;
        this.htmlContent = htmlContent;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.tags = (tags == null ? new HashSet<>() : new HashSet<>(tags));
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; touch(); }
    public String getHtmlContent() { return htmlContent; }
    public void setHtmlContent(String htmlContent) { this.htmlContent = htmlContent; touch(); }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) { this.tags = tags; touch(); }

    public void touch() { this.updatedAt = LocalDateTime.now(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DiaryEntry)) return false;
        DiaryEntry that = (DiaryEntry) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return title; }
}
