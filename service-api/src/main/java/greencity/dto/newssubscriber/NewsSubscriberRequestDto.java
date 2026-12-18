package greencity.dto.newssubscriber;

import greencity.constant.ServiceValidationConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsSubscriberRequestDto {
    @NotBlank(message = ServiceValidationConstants.INVALID_EMAIL)
    @Pattern(regexp = ServiceValidationConstants.EMAIL_REGEXP,
        message = ServiceValidationConstants.INVALID_EMAIL)
    private String email;
}