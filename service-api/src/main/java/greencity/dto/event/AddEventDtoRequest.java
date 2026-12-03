package greencity.dto.event;

import greencity.constant.ErrorMessage;
import greencity.constant.ServiceValidationConstants;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddEventDtoRequest {
    @NotBlank(message = ErrorMessage.EVENT_TITLE_REQUIRED)
    @Size(max = ServiceValidationConstants.EVENT_TITLE_MAX_LENGTH,
        message = ErrorMessage.EVENT_TITLE_TOO_LONG)
    private String title;

    @NotBlank(message = ErrorMessage.EVENT_DESCRIPTION_LENGTH)
    @Size(min = ServiceValidationConstants.EVENT_DESCRIPTION_MIN_LENGTH,
        max = ServiceValidationConstants.EVENT_DESCRIPTION_MAX_LENGTH,
        message = ErrorMessage.EVENT_DESCRIPTION_LENGTH)
    private String description;

    @Builder.Default
    private boolean open = true;

    @NotEmpty(message = ErrorMessage.EVENT_TAGS_REQUIRED)
    private List<Long> tagIds;

    @NotEmpty(message = ErrorMessage.EVENT_DAYS_COUNT)
    @Size(max = ServiceValidationConstants.EVENT_MAX_DAYS, message = ErrorMessage.EVENT_DAYS_COUNT)
    @Valid
    private List<AddEventDateLocationDto> dates;

    @Min(0)
    @Builder.Default
    private int mainImageIndex = 0;
}