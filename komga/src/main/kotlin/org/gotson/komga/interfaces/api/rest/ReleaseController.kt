package org.gotson.komga.interfaces.api.rest

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.gotson.komga.infrastructure.openapi.OpenApiConfiguration
import org.gotson.komga.interfaces.api.rest.dto.ReleaseDto
import org.springframework.http.MediaType
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * Fork divergence: the upstream controller fetched `api.github.com/repos/gotson/komga/releases`.
 * This fork no longer reaches any external host, so the endpoint keeps its shape but returns an
 * empty list to keep external clients (and the legacy webui updates screen) from breaking.
 */
@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("api/v1/releases", produces = [MediaType.APPLICATION_JSON_VALUE])
@Tag(name = OpenApiConfiguration.TagNames.RELEASES)
class ReleaseController {
  @GetMapping
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "List releases", description = "Always returns an empty list in this fork.")
  fun getReleases(): List<ReleaseDto> = emptyList()
}
