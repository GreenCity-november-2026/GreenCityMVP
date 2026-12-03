package greencity.service;

import greencity.dto.event.AddEventDtoRequest;
import greencity.dto.event.AddEventDtoResponse;
import greencity.dto.user.UserVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service for managing events.
 */
public interface EventService {
    /**
     * Creates a new event; the current user becomes its organizer.
     *
     * @param request {@link AddEventDtoRequest} with event data.
     * @param images  up to 5 JPG/PNG images (optional).
     * @param user    {@link UserVO} the organizer.
     * @return {@link AddEventDtoResponse} with data of the created event.
     */
    AddEventDtoResponse save(AddEventDtoRequest request, MultipartFile[] images, UserVO user);
}