package com.akshit.EventManagement.domain.dto.update;

import com.akshit.EventManagement.domain.dto.create.CreateTicketTypeDto;
import com.akshit.EventManagement.domain.enums.EventStatusEnum;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateEventDto {

    @NotNull(message = "Event Id is required")
    private UUID id;

    @NotBlank(message = "Event name is required")
    private String name;
    private LocalDateTime start;
    private LocalDateTime end;

    @NotBlank(message = "Venue details are required")
    private String venue;
    private LocalDateTime salesStart;
    private LocalDateTime salesEnd;

    @NotNull(message = "Status is required")
    private EventStatusEnum status;

    @NotEmpty(message = "Please provide a ticket type")
    @Valid
    private List<CreateTicketTypeDto> ticketTypes;
}
