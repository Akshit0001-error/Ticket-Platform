package com.akshit.EventManagement.services.impl;

import com.akshit.EventManagement.domain.entity.Ticket;
import com.akshit.EventManagement.domain.entity.TicketType;
import com.akshit.EventManagement.domain.entity.User;
import com.akshit.EventManagement.domain.enums.TicketStatusEnum;
import com.akshit.EventManagement.exceptions.TicketTypeNotFoundException;
import com.akshit.EventManagement.exceptions.TicketsSoldOutException;
import com.akshit.EventManagement.exceptions.UserNotFoundException;
import com.akshit.EventManagement.repositories.TicketRepository;
import com.akshit.EventManagement.repositories.TicketTypeRepository;
import com.akshit.EventManagement.repositories.UserRepository;
import com.akshit.EventManagement.services.QrCodeService;
import com.akshit.EventManagement.services.TicketTypeService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketTypeServiceImpl implements TicketTypeService {
    private final UserRepository userRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final TicketRepository ticketRepository;
    private final QrCodeService qrCodeService;

    @Override
    @Transactional
    public Ticket purchaseTicket(UUID userId, UUID ticketTypeId) {
        // Look up the user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(
                        String.format("User with ID %s was not found", userId)
                ));

        // Get ticket type with pessimistic lock
        TicketType ticketType = ticketTypeRepository.findByIdWithLock(ticketTypeId)
                .orElseThrow(() -> new TicketTypeNotFoundException(
                        String.format("Ticket type with ID %s was not found", ticketTypeId)
                ));

        // Check ticket availability
        int purchasedTickets = ticketRepository.countByTicketTypeId(ticketType.getId());
        Integer totalAvailable = ticketType.getTotalAvailable();

        if (purchasedTickets + 1 > totalAvailable) {
            throw new TicketsSoldOutException();
        }

        // Create new ticket
        Ticket ticket = new Ticket();
        ticket.setStatus(TicketStatusEnum.PURCHASED);
        ticket.setTicketType(ticketType);
        ticket.setPurchaser(user);
        // Save and generate QR code
        Ticket savedTicket = ticketRepository.save(ticket);
        qrCodeService.generateQrCode(savedTicket);
        return ticketRepository.save(savedTicket);
    }
}
