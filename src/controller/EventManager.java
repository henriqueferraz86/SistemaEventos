package controller;

import model.Event;
import model.EventCategory;
import model.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class EventManager {
    private final List<Event> events = new ArrayList<>();
    private final List<User> users = new ArrayList<>();
    private final Path dataFile = Paths.get("events.data");
    private int nextEventId = 1;

    public List<Event> getEvents() {
        return new ArrayList<>(events);
    }

    public List<User> getUsers() {
        return new ArrayList<>(users);
    }

    public Event addEvent(String name, String address, EventCategory category, LocalDateTime dateTime, String description) {
        Event event = new Event(nextEventId++, name, address, category, dateTime, description);
        events.add(event);
        return event;
    }

    public User addUser(String name, String email, String city) {
        User user = new User(name, email.toLowerCase(), city);
        users.add(user);
        return user;
    }

    public Optional<User> findUserByEmail(String email) {
        return users.stream().filter(user -> user.getEmail().equalsIgnoreCase(email)).findFirst();
    }

    public Optional<Event> getEventById(int id) {
        return events.stream().filter(event -> event.getId() == id).findFirst();
    }

    public boolean registerParticipation(int eventId, String userEmail) {
        Optional<Event> eventOpt = getEventById(eventId);
        if (eventOpt.isEmpty()) {
            return false;
        }
        return eventOpt.get().addParticipant(userEmail);
    }

    public boolean cancelParticipation(int eventId, String userEmail) {
        Optional<Event> eventOpt = getEventById(eventId);
        if (eventOpt.isEmpty()) {
            return false;
        }
        return eventOpt.get().removeParticipant(userEmail);
    }

    public List<Event> getSortedEvents() {
        return events.stream()
                .sorted(Comparator.comparing(Event::getDateTime))
                .collect(Collectors.toList());
    }

    public List<Event> getCurrentEvents() {
        return events.stream()
                .filter(Event::isOngoing)
                .sorted(Comparator.comparing(Event::getDateTime))
                .collect(Collectors.toList());
    }

    public List<Event> getPastEvents() {
        return events.stream()
                .filter(Event::isPast)
                .sorted(Comparator.comparing(Event::getDateTime))
                .collect(Collectors.toList());
    }

    public List<Event> getEventsWithUserParticipation(String userEmail) {
        return events.stream()
                .filter(event -> event.isUserParticipating(userEmail))
                .sorted(Comparator.comparing(Event::getDateTime))
                .collect(Collectors.toList());
    }

    public void loadEvents() {
        if (!Files.exists(dataFile)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(dataFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    Event event = Event.deserialize(line);
                    events.add(event);
                    if (event.getId() >= nextEventId) {
                        nextEventId = event.getId() + 1;
                    }
                } catch (Exception e) {
                    System.out.println("Falha ao carregar evento: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler events.data: " + e.getMessage());
        }
    }

    public void saveEvents() {
        try (BufferedWriter writer = Files.newBufferedWriter(dataFile, StandardCharsets.UTF_8)) {
            for (Event event : events) {
                writer.write(event.serialize());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Erro ao salvar events.data: " + e.getMessage());
        }
    }
}
