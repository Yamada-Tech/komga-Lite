package org.gotson.komga.interfaces.api.rest.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class UserCreationDto(
  @get:Email(regexp = ".+@.+\\..+") val email: String,
  @get:NotBlank val password: String,
  val roles: List<String> = emptyList(),
  // fork note: ageRestriction/labelsAllow/labelsExclude are no longer supported (restrictions removed).
  val sharedLibraries: SharedLibrariesUpdateDto?,
)
