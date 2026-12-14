package cl.duoc.mastermartini.api.service;

import cl.duoc.mastermartini.api.dto.EventRequest;
import cl.duoc.mastermartini.api.model.Event;
import cl.duoc.mastermartini.api.repository.EventRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional(readOnly = true)
    public List<Event> findAll() {
        return eventRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Event findById(Long id) {
        return requireEvent(id);
    }

    public Event create(EventRequest request) {
        return eventRepository.save(new Event(
                request.title().trim(),
                request.eventDate().trim(),
                request.location().trim(),
                request.description().trim(),
                request.availability().trim()
        ));
    }

    public Event update(Long id, EventRequest request) {
        Event event = requireEvent(id);
        event.setTitle(request.title().trim());
        event.setEventDate(request.eventDate().trim());
        event.setLocation(request.location().trim());
        event.setDescription(request.description().trim());
        event.setAvailability(request.availability().trim());
        return eventRepository.save(event);
    }

    public void delete(Long id) {
        eventRepository.delete(requireEvent(id));
    }

    private Event requireEvent(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe un evento con id " + id
                ));
    }
}
