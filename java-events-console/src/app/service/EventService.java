package app.service;

import app.model.Event;
import app.repository.EventRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class EventService {
    private final EventRepository repo = new EventRepository();

    public void loadFromDisk(){ repo.load(); }
    public void saveToDisk(){ repo.save(); }

    public void addEvent(Event e){ repo.getData().put(e.getId(), e); }

    public List<Event> listAllSorted() {
        return repo.getData().values().stream()
                .sorted(Comparator.comparing(Event::getStart))
                .collect(Collectors.toList());
    }

    public List<Event> listOngoing() {
        return repo.getData().values().stream().filter(Event::isOngoing)
                .sorted(Comparator.comparing(Event::getStart))
                .collect(Collectors.toList());
    }

    public List<Event> listOngoingInCity(String city) {
        return repo.getData().values().stream()
                .filter(Event::isOngoing)
                .filter(e -> e.getCity() != null && e.getCity().equalsIgnoreCase(city))
                .sorted(Comparator.comparing(Event::getStart))
                .collect(Collectors.toList());
    }

    public List<Event> listUpcomingHours(int hours) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime limit = now.plusHours(hours);
        return repo.getData().values().stream()
                .filter(e -> e.getStart().isAfter(now) && e.getStart().isBefore(limit))
                .sorted(Comparator.comparing(Event::getStart))
                .collect(Collectors.toList());
    }

    public List<Event> listPast() {
        return repo.getData().values().stream().filter(Event::isPast)
                .sorted(Comparator.comparing(Event::getStart))
                .collect(Collectors.toList());
    }

    public Optional<Event> findById(String id) {
        return Optional.ofNullable(repo.getData().get(id));
    }

    public void confirmParticipation(Event event, String email) {
        event.getParticipants().add(email);
    }

    public void cancelParticipation(Event event, String email) {
        event.getParticipants().remove(email);
    }

    public List<Event> listByParticipant(String email) {
        List<Event> result = new ArrayList<>();
        for (Event e : repo.getData().values()) {
            if (e.getParticipants().contains(email)) result.add(e);
        }
        result.sort(Comparator.comparing(Event::getStart));
        return result;
    }
}
