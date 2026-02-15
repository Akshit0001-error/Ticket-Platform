package com.akshit.EventManagement.services;

import com.akshit.EventManagement.domain.entity.QrCode;
import com.akshit.EventManagement.domain.entity.Ticket;

public interface QrCodeService {

    QrCode generateQrCode(Ticket ticket);
}
