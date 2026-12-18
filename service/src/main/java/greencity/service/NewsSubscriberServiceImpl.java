package greencity.service;

import greencity.constant.ErrorMessage;
import greencity.dto.newssubscriber.NewsSubscriberRequestDto;
import greencity.entity.NewsSubscriber;
import greencity.exception.exceptions.BadRequestException;
import greencity.repository.NewsSubscriberRepo;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/**
 * Implementation of {@link NewsSubscriberService}.
 */
@Service
@RequiredArgsConstructor
public class NewsSubscriberServiceImpl implements NewsSubscriberService {
    private final NewsSubscriberRepo newsSubscriberRepo;

    /**
     * {@inheritDoc}
     */
    @Override
    public void subscribe(NewsSubscriberRequestDto dto) {
        String email = dto.getEmail().trim().toLowerCase(Locale.ROOT);
        if (newsSubscriberRepo.existsByEmail(email)) {
            throw new BadRequestException(ErrorMessage.NEWS_SUBSCRIBER_EXIST);
        }
        NewsSubscriber subscriber = NewsSubscriber.builder()
            .email(email)
            .unsubscribeToken(UUID.randomUUID().toString())
            .build();
        try {
            newsSubscriberRepo.save(subscriber);
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException(ErrorMessage.NEWS_SUBSCRIBER_EXIST);
        }
    }
}