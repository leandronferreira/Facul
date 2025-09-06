package app.model;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class Event {
    private String id;
    private String name;
    private String address;
    private String city;
    private Category category;
    private LocalDateTime start;
    private LocalDateTime end;
    private String description;
    private Set<String> participants = new LinkedHashSet<>(); // e-mails

    public Event() {}

    public Event(String id, String name, String address, String city, Category category, LocalDateTime start, LocalDateTime end, String description) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.city = city;
        this.category = category;
        this.start = start;
        this.end = end;
        this.description = description;
    }

    public boolean isOngoing() {
        LocalDateTime now = LocalDateTime.now();
        return (now.isEqual(start) || now.isAfter(start)) && now.isBefore(end);
    }

    public boolean isPast() {
        return LocalDateTime.now().isAfter(end);
    }

    // Getters/Setters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public Category getCategory() { return category; }
    public LocalDateTime getStart() { return start; }
    public LocalDateTime getEnd() { return end; }
    public String getDescription() { return description; }
    public Set<String> getParticipants() { return participants; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setCity(String city) { this.city = city; }
    public void setCategory(Category category) { this.category = category; }
    public void setStart(LocalDateTime start) { this.start = start; }
    public void setEnd(LocalDateTime end) { this.end = end; }
    public void setDescription(String description) { this.description = description; }
    public void setParticipants(Set<String> participants) { this.participants = participants; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Event event = (Event) o;
        return java.util.Objects.equals(id, event.id);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id);
    }
}
