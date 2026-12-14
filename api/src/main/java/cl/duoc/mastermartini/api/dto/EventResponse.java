package cl.duoc.mastermartini.api.dto;

import cl.duoc.mastermartini.api.model.Event;

public record EventResponse(
        Long id,
        String title,
        String eventDate,
        String location,
        String description,
        String availability
) {
    public static EventResponse from(Event event) {
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getEventDate(),
                event.getLocation(),
                event.getDescription(),
                event.getAvailability()
        );
    }
}
