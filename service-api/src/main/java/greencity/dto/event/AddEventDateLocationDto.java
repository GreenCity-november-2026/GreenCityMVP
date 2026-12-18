package greencity.dto.event;

import greencity.constant.ErrorMessage;
import greencity.constant.ServiceValidationConstants;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.ZonedDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddEventDateLocationDto {
    @NotNull(message = ErrorMessage.EVENT_DATE_REQUIRED)
    private ZonedDateTime startDate;

    @NotNull(message = ErrorMessage.EVENT_DATE_REQUIRED)
    private ZonedDateTime finishDate;

    private boolean allDay;

    @Size(max = 2048)
    @Pattern(regexp = ServiceValidationConstants.URL_REGEXP, message = ErrorMessage.EVENT_INVALID_LINK)
    private String onlineLink;

    @Size(max = 255)
    private String address;

    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    private Double latitude;

    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    private Double longitude;
}