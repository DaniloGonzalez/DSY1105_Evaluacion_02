package cl.duoc.mastermartini.api.repository;

import cl.duoc.mastermartini.api.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}
