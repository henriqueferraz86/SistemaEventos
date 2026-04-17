package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class Event {
    private final int id;
    private final String name;
    private final String address;
    private final EventCategory category;
    private final LocalDateTime dateTime;
    private final String description;
    private final Set<String> participantEmails = new LinkedHashSet<>();
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Event(int id, String name, String address, EventCategory category, LocalDateTime dateTime, String description) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.category = category;
        this.dateTime = dateTime;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public EventCategory getCategory() {
        return category;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getDescription() {
        return description;
    }

    public boolean addParticipant(String email) {
        return participantEmails.add(email.toLowerCase());
    }

    public boolean removeParticipant(String email) {
        return participantEmails.remove(email.toLowerCase());
    }

    public boolean isUserParticipating(String email) {
        return participantEmails.contains(email.toLowerCase());
    }

    public int getParticipantCount() {
        return participantEmails.size();
    }

    public String getParticipantSummary() {
        if (participantEmails.isEmpty()) {
            return "Nenhum";
        }
        return String.join(", ", participantEmails);
    }

    public boolean isOngoing() {
        LocalDateTime now = LocalDateTime.now();
        return !now.isBefore(dateTime) && now.isBefore(dateTime.plusHours(4));
    }

    public boolean isPast() {
        return LocalDateTime.now().isAfter(dateTime.plusHours(4));
    }

    public String serialize() {
        String participants = participantEmails.stream().collect(Collectors.joining(";"));
        return id + "|" + escape(name) + "|" + escape(address) + "|" + category.name() + "|" + dateTime.format(formatter) + "|" + escape(description) + "|" + escape(participants);
    }

    public static Event deserialize(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 7) {
            throw new IllegalArgumentException("Formato inválido do evento: " + line);
        }

        int id = Integer.parseInt(parts[0]);
        String name = unescape(parts[1]);
        String address = unescape(parts[2]);
        EventCategory category = EventCategory.valueOf(parts[3]);
        LocalDateTime dateTime = LocalDateTime.parse(parts[4], formatter);
        String description = unescape(parts[5]);
        Event event = new Event(id, name, address, category, dateTime, description);
        String participantsRaw = unescape(parts[6]);
        if (!participantsRaw.isBlank()) {
            for (String email : participantsRaw.split(";")) {
                if (!email.isBlank()) {
                    event.addParticipant(email.trim());
                }
            }
        }
        return event;
    }

    private static String escape(String value) {
        return value.replace("|", "\\|").replace(";", "\\;");
    }

    private static String unescape(String value) {
        return value.replace("\\|", "|").replace("\\;", ";");
    }
}
