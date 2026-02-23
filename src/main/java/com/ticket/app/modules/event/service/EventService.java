package com.ticket.app.modules.event.service;

import com.ticket.app.infraestructure.s3.FileUploadService;
import com.ticket.app.modules.event.api.request.CreateEventRequest;
import com.ticket.app.modules.event.api.response.CreateEventResponse;
import com.ticket.app.modules.event.api.response.EventDetailsDTO;
import com.ticket.app.modules.event.api.response.EventViewDTO;
import com.ticket.app.modules.event.exceptions.EventException;
import com.ticket.app.modules.event.exceptions.EventNotFoundException;
import com.ticket.app.modules.event.exceptions.UnauthorizedEventException;
import com.ticket.app.modules.event.mapper.EventMapper;
import com.ticket.app.modules.event.model.Event;
import com.ticket.app.modules.event.model.EventStatus;
import com.ticket.app.modules.event.repository.EventRepository;
import com.ticket.app.modules.organizer.model.OrganizerProfile;
import com.ticket.app.modules.promotion.mapper.PromotionMapper;
import com.ticket.app.modules.promotion.model.Promotion;
import com.ticket.app.modules.promotion.repository.PromotionRepository;
import com.ticket.app.modules.ticketType.api.response.TicketTypeWithPromotionsDTO;
import com.ticket.app.modules.ticketType.model.TicketType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService implements IEventService {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private final FileUploadService fileUploadService;
    private final PromotionMapper promotionMapper;
    private final PromotionRepository promotionRepository;

    @Value("${aws.s3.events.bucket}")
    private String eventBucket;

    private static final int PAGE_SIZE = 10;

    public CreateEventResponse createEvent(CreateEventRequest request, MultipartFile coverImageFile, Long organizerId) throws IOException {
        Instant start = request.startAt();
        Instant end = request.endAt();

        if (start.isBefore(Instant.now())){
            throw new EventException("El evento no puede comenzar en una fecha pasada.");
        }

        if (end.isBefore(start)) {
            throw new EventException("El evento no puede finalizar en una fecha previa al comienzo.");
        }

        Duration duration = Duration.between(start, end);
        if (duration.toDays() > 3){
            throw new EventException("El evento no puede tener una duración mayor a 3 dias.");
        }

        String coverImageUrl = this.fileUploadService.uploadFile(coverImageFile, this.eventBucket);

        OrganizerProfile organizerProfile = OrganizerProfile.builder()
                .id(organizerId)
                .build();

        Event event = Event.builder()
                .title(request.title())
                .description(request.description())
                .startAt(request.startAt())
                .endAt(request.endAt())
                .address(request.address())
                .city(request.city())
                .organizer(organizerProfile)
                .country(request.country())
                .status(EventStatus.DRAFT)
                .coverImageUrl(coverImageUrl)
                .build();

        Event savedEvent = this.eventRepository.save(event);

        return this.eventMapper.toResponse(savedEvent);

    }

    @Transactional
    public void publishEvent(Long id, Long organizerId){
        Event event = this.eventRepository.findById(id)
                .orElseThrow(EventNotFoundException::new);

        Long eventOrganizerId = event.getOrganizer().getId();

        if (!eventOrganizerId.equals(organizerId)) {
            throw new UnauthorizedEventException("No puedes publicar un evento que no creaste");
        }

        event.publish();
    }

    @Override
    public Page<EventViewDTO> getActiveEvents(int page) {

        Pageable pageable = PageRequest.of(
                page,
                PAGE_SIZE,
                Sort.by("startAt").ascending()
        );

        Instant now = Instant.now();

        return this.eventRepository.findAllActives(now, EventStatus.PUBLISHED, pageable)
                .map(e -> new EventViewDTO(
                        e.getTitle(),
                        e.getStartAt(),
                        e.getEndAt(),
                        e.getCoverImageUrl(),
                        e.getAddress(),
                        e.getCity()
                ));
    }

    @Override
    public EventDetailsDTO getEventWithDetails(Long id) {

        Instant now = Instant.now();

        Event event = this.eventRepository.findByIdWithTicketTypes(id)
                .orElseThrow(EventNotFoundException::new);

        List<Long> ticketTypeIds = event.getTicketTypes()
                .stream()
                .map(TicketType::getId)
                .toList();

        List<Promotion> promotions = ticketTypeIds.isEmpty()
                ? List.of()
                : this.promotionRepository.findValidPromotions(ticketTypeIds, now);

       Map<Long, List<Promotion>> promotionsByTicket = promotions.stream()
               .collect(Collectors.groupingBy(
                       p -> p.getTicketType().getId()
               ));

       List<TicketTypeWithPromotionsDTO> ticketTypes = event.getTicketTypes()
               .stream()
               .map( t -> new TicketTypeWithPromotionsDTO(
                       t.getId(),
                       t.getName(),
                       t.getPrice(),
                       t.getAvailableStock(),
                       promotionsByTicket
                               .getOrDefault(t.getId(), List.of())
                               .stream()
                               .map(promotionMapper::toDto)
                               .toList()
               )).toList();

        return new EventDetailsDTO(
                event.getTitle(),
                event.getDescription(),
                event.getStartAt(),
                event.getEndAt(),
                event.getAddress(),
                event.getCity(),
                event.getCountry(),
                event.getCoverImageUrl(),
                ticketTypes
        );
    }

}
