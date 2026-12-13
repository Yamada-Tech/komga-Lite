package org.gotson.komga.interfaces.api.rest.dto

import com.fasterxml.jackson.annotation.JsonInclude

@JsonInclude(JsonInclude.Include.NON_NULL)
data class BrandingDto(
  val siteName: String? = null,
  val logoAvailable: Boolean = false,
)