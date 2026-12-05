package org.gotson.komga.interfaces.api.rest.dto

import kotlin.properties.Delegates

// fork note: ageRestriction/labelsAllow/labelsExclude were removed together with the
// content restriction storage (V99991110000001).
class UserUpdateDto {
  private val isSet = mutableMapOf<String, Boolean>()

  fun isSet(prop: String) = isSet.getOrDefault(prop, false)

  var roles: Set<String>?
    by Delegates.observable(null) { prop, _, _ ->
      isSet[prop.name] = true
    }

  var sharedLibraries: SharedLibrariesUpdateDto?
    by Delegates.observable(null) { prop, _, _ ->
      isSet[prop.name] = true
    }
}

data class SharedLibrariesUpdateDto(
  val all: Boolean,
  val libraryIds: Set<String>,
)
