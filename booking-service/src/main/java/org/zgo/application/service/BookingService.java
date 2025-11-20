package org.zgo.application.service;

import lombok.extern.slf4j.Slf4j;
import org.zgo.application.dto.mapper.BookingMapper;
import org.zgo.application.port.BookingUseCase;

import org.zgo.common.exception.BookingException;
import org.zgo.domain.entity.Booking;
import org.zgo.common.dto.BookingRequestDTO;
import org.zgo.common.dto.BookingResponseDTO;
import org.zgo.common.events.BookingCreatedEvent;
import org.zgo.infrastructure.messaging.BookingEventProducer;
import org.zgo.infrastructure.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de BookingUseCase
 * Clean Architecture: Application Layer - Service/Interactor
 */
@Service
@Slf4j
@Transactional
public class BookingService implements BookingUseCase {

    private final BookingRepository bookingRepository;
    private final BookingEventProducer bookingEventProducer;
    private final BookingMapper bookingMapper;

    public BookingService(BookingRepository bookingRepository,
                          BookingEventProducer bookingEventProducer,
                          BookingMapper bookingMapper) {
        this.bookingRepository = bookingRepository;
        this.bookingEventProducer = bookingEventProducer;
        this.bookingMapper = bookingMapper;
    }

    @Override
    public BookingResponseDTO bookSeats(BookingRequestDTO requestDTO) {
        log.info("Creating booking for user {} for show {}", requestDTO.getUserId(), requestDTO.getShowId());

        // Validar que no exista una reserva previa duplicada
        // Esta validación puede ampliarse según reglas de negocio

        // Mapear DTO a entidad
        Booking booking = bookingMapper.toDomain(requestDTO);

        // Persistir
        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking saved with code: {}", savedBooking.getBookingCode());

        // Publicar evento para iniciar saga
        BookingCreatedEvent event = new BookingCreatedEvent(
                savedBooking.getBookingCode(),
                savedBooking.getUserId(),
                savedBooking.getShowId(),
                savedBooking.getSeatIds(),
                savedBooking.getAmount()
        );
        bookingEventProducer.publishBookingCreated(event);
        log.info("BookingCreatedEvent published for booking: {}", savedBooking.getBookingCode());

        return bookingMapper.toResponse(savedBooking);
    }

    @Override
    public void confirmBooking(String bookingCode) {
        log.info("Confirming booking with code: {}", bookingCode);

        Booking booking = bookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> BookingException.notFound(bookingCode));

        booking.confirm();
        bookingRepository.save(booking);

        log.info("Booking {} confirmed", bookingCode);
    }

    @Override
    public void cancelBooking(String bookingCode, String reason) {
        log.info("Cancelling booking with code: {} - Reason: {}", bookingCode, reason);

        Booking booking = bookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> BookingException.notFound(bookingCode));

        booking.cancel(reason);
        bookingRepository.save(booking);

        log.warn("Booking {} cancelled. Reason: {}", bookingCode, reason);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponseDTO getBookingDetails(String bookingCode) {
        log.info("Fetching booking details for code: {}", bookingCode);

        Booking booking = bookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> BookingException.notFound(bookingCode));

        return bookingMapper.toResponse(booking);
    }

    /**
     * Marca una reserva como fallida (uso interno para saga)
     */
    public void markBookingAsFailed(String bookingCode, String reason) {
        log.warn("Marking booking {} as FAILED - Reason: {}", bookingCode, reason);

        Booking booking = bookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> BookingException.notFound(bookingCode));

        booking.fail(reason);
        bookingRepository.save(booking);
    }
}
