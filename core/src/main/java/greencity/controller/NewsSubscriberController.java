package greencity.controller;

import greencity.constant.HttpStatuses;
import greencity.dto.newssubscriber.NewsSubscriberRequestDto;
import greencity.service.NewsSubscriberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/newsSubscriber")
@AllArgsConstructor
public class NewsSubscriberController {
    private final NewsSubscriberService newsSubscriberService;

    /**
     * Subscribes the given email to the eco-news newsletter.
     *
     * @param dto {@link NewsSubscriberRequestDto} with subscriber's email.
     * @return empty response with status 201.
     */
    @Operation(summary = "Subscribe to the eco-news newsletter")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = HttpStatuses.CREATED),
        @ApiResponse(responseCode = "400", description = HttpStatuses.BAD_REQUEST)
    })
    @PostMapping
    public ResponseEntity<Object> subscribe(@Valid @RequestBody NewsSubscriberRequestDto dto) {
        newsSubscriberService.subscribe(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}