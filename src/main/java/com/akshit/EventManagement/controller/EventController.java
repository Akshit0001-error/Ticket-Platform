package com.akshit.EventManagement.controller;

import com.akshit.EventManagement.domain.CreateEventRequest;
import com.akshit.EventManagement.domain.UpdateEventRequest;
import com.akshit.EventManagement.domain.dto.create.CreateEventDto;
import com.akshit.EventManagement.domain.dto.create.CreateEventResponseDto;
import com.akshit.EventManagement.domain.dto.details.GetEventDetailsResponseDto;
import com.akshit.EventManagement.domain.dto.list.ListEventResponseDto;
import com.akshit.EventManagement.domain.dto.update.UpdateEventDto;
import com.akshit.EventManagement.domain.dto.update.UpdateEventResponseDto;
import com.akshit.EventManagement.domain.entity.Event;
import com.akshit.EventManagement.mapper.EventMapper;
import com.akshit.EventManagement.services.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static com.akshit.EventManagement.Utils.JwtUtil.parseUserId;

@RestController
@RequestMapping(path = "/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    // Maps between DTOs and domain models
    private final EventMapper eventMapper;

    // Business logic for event operations
    private final EventService eventService;

    /**
     * Create a new event for the authenticated organizer
     */
    @PostMapping
    public ResponseEntity<CreateEventResponseDto> createEvent(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateEventDto createEventDto
    ) {
        // Convert incoming DTO to domain request
        CreateEventRequest createEventRequest = eventMapper.fromDto(createEventDto);

        // Extract userId from JWT
        UUID userId = parseUserId(jwt);

        // Delegate creation to service layer
        Event createdEvent = eventService.createEvent(userId, createEventRequest);

        // Convert domain entity to response DTO
        CreateEventResponseDto responseDto = eventMapper.toDto(createdEvent);

        // Return HTTP 201 Created
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    /**
     * Update an existing event owned by the organizer
     */
    @PutMapping(path = "/{eventId}")
    public ResponseEntity<UpdateEventResponseDto> updateEvent(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID eventId,
            @Valid @RequestBody UpdateEventDto updateEventDto
    ) {
        // Map DTO to domain request
        UpdateEventRequest updateEventRequest = eventMapper.fromDto(updateEventDto);

        // Extract organizer ID
        UUID userId = parseUserId(jwt);

        // Update event
        Event updatedEvent = eventService.updateEventOrganizer(userId, eventId, updateEventRequest);

        // Map result to response DTO
        UpdateEventResponseDto responseDto =
                eventMapper.toUpdateEventResponseDto(updatedEvent);

        return ResponseEntity.ok(responseDto);
    }

    /**
     * List all events for the authenticated organizer (paginated)
     */
    @GetMapping
    public ResponseEntity<Page<ListEventResponseDto>> listEvent(
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable
    ) {
        UUID userId = parseUserId(jwt);

        // Fetch events
        Page<Event> events = eventService.listEventForOrganizer(userId, pageable);

        // Convert Event -> ListEventResponseDto
        return ResponseEntity.ok(
                events.map(eventMapper::toListEventResponseDto)
        );
    }

    /**
     * Get full details of a specific event
     */
    @GetMapping(path = "/{eventId}")
    public ResponseEntity<GetEventDetailsResponseDto> getEvent(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID eventId
    ) {
        UUID userId = parseUserId(jwt);

        return eventService.getEventForOrganizer(userId, eventId)
                .map(eventMapper::toGetEventDetailsResponseDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Delete an event owned by the organizer
     */
    @DeleteMapping(path = "/{eventId}")
    public ResponseEntity<Void> deleteEvent(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID eventId
    ) {
        UUID userId = parseUserId(jwt);

        eventService.deleteEventForOrganizer(userId, eventId);

        return ResponseEntity.noContent().build(); // HTTP 204
    }
}
