package src.model;

import java.util.ArrayList;

public class EventCatalog {
    private final ArrayList<Event> events = new ArrayList<>();

    public void addEvent(Event event) {
        if (event == null || findByCode(event.getEventCode()) != null)
            throw new IllegalArgumentException("Missing event or duplicate code");
        events.add(event);
    }

    public Event findByCode(String code) {
        for (Event event : events)
            if (event.getEventCode().equals(code)) return event;
        return null;
    }
}
