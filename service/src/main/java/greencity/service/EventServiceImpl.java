package greencity.service;

import greencity.constant.AppConstant;
import greencity.constant.ErrorMessage;
import greencity.constant.ServiceValidationConstants;
import greencity.dto.event.AddEventDateLocationDto;
import greencity.dto.event.AddEventDtoRequest;
import greencity.dto.event.AddEventDtoResponse;
import greencity.dto.user.UserVO;
import greencity.entity.Event;
import greencity.entity.EventDateLocation;
import greencity.entity.EventImage;
import greencity.entity.Tag;
import greencity.enums.TagType;
import greencity.exception.exceptions.BadRequestException;
import greencity.repository.EventRepo;
import greencity.repository.TagsRepo;
import greencity.repository.UserRepo;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Implementation of {@link EventService}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {
    private static final long START_TIME_TOLERANCE_MINUTES = 5;
    private static final List<String> ALLOWED_IMAGE_TYPES = List.of("image/jpeg", "image/jpg", "image/png");

    private final EventRepo eventRepo;
    private final TagsRepo tagsRepo;
    private final UserRepo userRepo;
    private final FileService fileService;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public AddEventDtoResponse save(AddEventDtoRequest request, MultipartFile[] images, UserVO user) {
        request.getDates().forEach(this::validateDay);
        List<MultipartFile> files = validateImages(images, request.getMainImageIndex());
        List<Tag> tags = findEventTags(request.getTagIds());

        List<String> uploadedLinks = new ArrayList<>();
        try {
            files.forEach(file -> uploadedLinks.add(fileService.upload(file)));

            Event event = Event.builder()
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .organizer(userRepo.getReferenceById(user.getId()))
                .open(request.isOpen())
                .creationDate(ZonedDateTime.now())
                .tags(tags)
                .build();
            request.getDates().forEach(day -> event.getDates().add(toDateLocation(day, event)));
            addImages(event, uploadedLinks, request.getMainImageIndex());

            return toResponse(eventRepo.save(event));
        } catch (RuntimeException e) {
            uploadedLinks.forEach(this::deleteQuietly);
            throw e;
        }
    }

    private void validateDay(AddEventDateLocationDto day) {
        ZonedDateTime earliestAllowedStart = ZonedDateTime.now().minusMinutes(START_TIME_TOLERANCE_MINUTES);
        if (day.getStartDate().isBefore(earliestAllowedStart)) {
            throw new BadRequestException(ErrorMessage.EVENT_START_IN_PAST);
        }
        if (!day.getFinishDate().isAfter(day.getStartDate())) {
            throw new BadRequestException(ErrorMessage.EVENT_FINISH_BEFORE_START);
        }
        boolean hasPlace = day.getAddress() != null && !day.getAddress().isBlank();
        boolean hasLink = day.getOnlineLink() != null && !day.getOnlineLink().isBlank();
        if (!hasPlace && !hasLink) {
            throw new BadRequestException(ErrorMessage.EVENT_PLACE_OR_LINK_REQUIRED);
        }
    }

    private List<MultipartFile> validateImages(MultipartFile[] images, int mainImageIndex) {
        List<MultipartFile> files = images == null
            ? List.of()
            : Arrays.stream(images).filter(file -> file != null && !file.isEmpty()).toList();
        if (files.size() > ServiceValidationConstants.EVENT_MAX_IMAGES) {
            throw new BadRequestException(ErrorMessage.EVENT_TOO_MANY_IMAGES);
        }
        if (files.stream().anyMatch(file -> !ALLOWED_IMAGE_TYPES.contains(file.getContentType()))) {
            throw new BadRequestException(ErrorMessage.EVENT_IMAGE_WRONG_TYPE);
        }
        if (!files.isEmpty() && mainImageIndex >= files.size()) {
            throw new BadRequestException(ErrorMessage.EVENT_INVALID_MAIN_IMAGE);
        }
        return files;
    }

    private List<Tag> findEventTags(List<Long> tagIds) {
        Set<Long> uniqueIds = new HashSet<>(tagIds);
        List<Tag> tags = tagsRepo.findAllById(uniqueIds);
        boolean valid = tags.size() == uniqueIds.size()
            && tags.stream().allMatch(tag -> tag.getType() == TagType.EVENT);
        if (!valid) {
            throw new BadRequestException(ErrorMessage.EVENT_INVALID_TAGS);
        }
        return tags;
    }

    private EventDateLocation toDateLocation(AddEventDateLocationDto day, Event event) {
        return EventDateLocation.builder()
            .event(event)
            .startDate(day.getStartDate())
            .finishDate(day.getFinishDate())
            .allDay(day.isAllDay())
            .onlineLink(day.getOnlineLink())
            .address(day.getAddress())
            .latitude(day.getLatitude())
            .longitude(day.getLongitude())
            .build();
    }

    private void addImages(Event event, List<String> links, int mainImageIndex) {
        if (links.isEmpty()) {
            event.getImages().add(EventImage.builder()
                .event(event)
                .link(AppConstant.DEFAULT_EVENT_IMAGE)
                .main(true)
                .build());
            return;
        }
        for (int i = 0; i < links.size(); i++) {
            event.getImages().add(EventImage.builder()
                .event(event)
                .link(links.get(i))
                .main(i == mainImageIndex)
                .build());
        }
    }

    private AddEventDtoResponse toResponse(Event saved) {
        String mainImage = saved.getImages().stream()
            .filter(EventImage::isMain)
            .map(EventImage::getLink)
            .findFirst()
            .orElse(null);
        return AddEventDtoResponse.builder()
            .id(saved.getId())
            .title(saved.getTitle())
            .open(saved.isOpen())
            .creationDate(saved.getCreationDate())
            .mainImage(mainImage)
            .build();
    }

    private void deleteQuietly(String link) {
        try {
            fileService.delete(link);
        } catch (RuntimeException e) {
            log.warn("Could not delete uploaded image {}", link, e);
        }
    }
}