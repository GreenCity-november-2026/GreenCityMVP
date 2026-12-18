package greencity.service;

import greencity.dto.newssubscriber.NewsSubscriberRequestDto;

/**
 * Service for managing eco-news subscribers.
 */
public interface NewsSubscriberService {
    /**
     * Saves email of a new eco-news subscriber.
     *
     * @param dto {@link NewsSubscriberRequestDto} with subscriber's email.
     * @throws greencity.exception.exceptions.BadRequestException if the email is
     *                                                            already
     *                                                            subscribed.
     */
    void subscribe(NewsSubscriberRequestDto dto);
}