package org.gotson.komga.interfaces.api.rest.dto

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonInclude
import org.gotson.komga.domain.model.KomgaUser
import org.gotson.komga.infrastructure.security.KomgaPrincipal
import org.gotson.komga.language.toUTC
import java.time.LocalDateTime

// fork note: content restriction fields (labelsAllow/labelsExclude/ageRestriction) were removed
// together with their storage (V99991110000001).
@JsonInclude(JsonInclude.Include.NON_NULL)
data class UserDto(
  val id: String,
  val email: String,
  val roles: Set<String>,
  val sharedAllLibraries: Boolean,
  val sharedLibrariesIds: Set<String>,
  @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
  val lastLoginDate: LocalDateTime? = null,
)

fun KomgaUser.toDto() =
  UserDto(
    id = id,
    email = email,
    roles = roles.map { it.name }.toSet() + "USER",
    sharedAllLibraries = sharedAllLibraries,
    sharedLibrariesIds = sharedLibrariesIds,
    lastLoginDate = lastLoginDate?.toUTC(),
  )

fun KomgaPrincipal.toDto() = user.toDto()
