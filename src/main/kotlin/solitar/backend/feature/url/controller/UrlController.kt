package solitar.backend.feature.url.controller

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.hibernate.validator.constraints.CodePointLength
import org.springframework.http.CacheControl
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import solitar.backend.common.constants.UrlConstants
import solitar.backend.feature.url.dto.CreateUrlRequest
import solitar.backend.feature.url.dto.CreateUrlResponse
import solitar.backend.feature.url.dto.ForwardPasswordRequest
import solitar.backend.feature.url.dto.ForwardUrlRequest
import solitar.backend.feature.url.dto.ForwardUrlResponse
import solitar.backend.feature.url.service.UrlCreationService
import solitar.backend.feature.url.service.UrlForwardingService

@RestController
@RequestMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
class UrlController(
    private val creation: UrlCreationService,
    private val forwarding: UrlForwardingService,
) {
    @PostMapping("/create")
    fun create(@Valid @RequestBody input: CreateUrlRequest): CreateUrlResponse =
        creation.create(input)

    @GetMapping("/forward/{shortCode}")
    fun forward(
        @PathVariable("shortCode")
        @NotBlank(message = "{REQUIRED}")
        @CodePointLength(max = UrlConstants.SHORT_CODE_MAX_LENGTH, message = "{TOO_LONG}")
        shortCode: String,
    ): ResponseEntity<ForwardUrlResponse> =
        ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(forwarding.forward(ForwardUrlRequest(shortCode, null)))

    @PostMapping("/forward/{shortCode}")
    fun forwardWithPassword(
        @PathVariable("shortCode")
        @NotBlank(message = "{REQUIRED}")
        @CodePointLength(max = UrlConstants.SHORT_CODE_MAX_LENGTH, message = "{TOO_LONG}")
        shortCode: String,
        @Valid @RequestBody input: ForwardPasswordRequest,
    ): ResponseEntity<ForwardUrlResponse> =
        ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(forwarding.forward(ForwardUrlRequest(shortCode, input.password)))
}
