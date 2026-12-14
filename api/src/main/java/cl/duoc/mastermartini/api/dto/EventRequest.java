package cl.duoc.mastermartini.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EventRequest(
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 80) String eventDate,
        @NotBlank @Size(max = 150) String location,
        @NotBlank @Size(max = 1000) String description,
        @NotBlank @Size(max = 80) String availability
) {
}
