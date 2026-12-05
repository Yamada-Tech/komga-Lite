package org.gotson.komga.interfaces.api.rest

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.gotson.komga.domain.persistence.KomgaUserRepository
import org.gotson.komga.infrastructure.openapi.OpenApiConfiguration
import org.gotson.komga.infrastructure.security.KomgaPrincipal
import org.gotson.komga.interfaces.api.rest.dto.JsonFeedDto
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

/**
 * Fork divergence: the upstream controller fetched `https://komga.org/blog/feed.json`.
 * This fork no longer reaches any external host. The endpoint keeps its shape and returns an
 * empty feed so external clients (and the legacy webui announcements screen) keep working.
 */
@RestController
@RequestMapping("api/v1/announcements", produces = [MediaType.APPLICATION_JSON_VALUE])
@Tag(name = OpenApiConfiguration.TagNames.ANNOUNCEMENTS)
class AnnouncementController(
  private val userRepository: KomgaUserRepository,
) {
  @GetMapping
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Retrieve announcements", description = "Always returns an empty feed in this fork.")
  fun getAnnouncements(
    @AuthenticationPrincipal principal: KomgaPrincipal,
  ): JsonFeedDto =
    JsonFeedDto(
      version = "https://jsonfeed.org/version/1",
      title = "Announcements",
      homePageUrl = null,
      description = null,
      items = emptyList(),
    )

  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Mark announcements as read")
  fun markAnnouncementsRead(
    @AuthenticationPrincipal principal: KomgaPrincipal,
    @RequestBody announcementIds: Set<String>,
  ) {
    userRepository.saveAnnouncementIdsRead(principal.user, announcementIds)
  }
}
