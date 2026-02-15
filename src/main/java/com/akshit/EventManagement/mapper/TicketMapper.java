package com.akshit.EventManagement.mapper;

import com.akshit.EventManagement.domain.dto.list.ListTicketResponseDto;
import com.akshit.EventManagement.domain.dto.list.ListTicketTicketTypeResponseDto;
import com.akshit.EventManagement.domain.entity.Ticket;
import com.akshit.EventManagement.domain.entity.TicketType;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct mapper for converting Ticket and TicketType
 * domain entities into list response DTOs.
 *
 * componentModel = "spring"
 *  → allows Spring to detect this mapper as a bean.
 *
 * unmappedTargetPolicy = IGNORE
 *  → prevents build errors if some fields are not mapped.
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface TicketMapper {

    /**
     * Maps TicketType entity to its list response DTO.
     */
    ListTicketTicketTypeResponseDto toListTicketTicketTypeResponseDto(TicketType ticketType);

    /**
     * Maps Ticket entity to its list response DTO.
     */
    ListTicketResponseDto toListTicketResponseDto(Ticket ticket);
}