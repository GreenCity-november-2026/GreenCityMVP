package greencity.dto.event;

import java.time.ZonedDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddEventDtoResponse {
    private Long id;
    private String title;
    private boolean open;
    private ZonedDateTime creationDate;
    private String mainImage;
}