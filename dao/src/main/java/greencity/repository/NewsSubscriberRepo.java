package greencity.repository;

import greencity.entity.NewsSubscriber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NewsSubscriberRepo extends JpaRepository<NewsSubscriber, Long> {
    /**
     * Checks whether a subscriber with the given email already exists.
     *
     * @param email subscriber's email.
     * @return {@code true} if such subscriber exists.
     */
    boolean existsByEmail(String email);
}