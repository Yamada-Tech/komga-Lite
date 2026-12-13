package org.gotson.komga.interfaces.api.rest.dto

import com.fasterxml.jackson.annotation.JsonInclude

@JsonInclude(JsonInclude.Include.NON_NULL)
data class SettingsDto(
  val deleteEmptyCollections: Boolean? = null,
  val deleteEmptyReadLists: Boolean? = null,
  val rememberMeDurationDays: Long? = null,
  val thumbnailSize: ThumbnailSizeDto? = null,
  val taskPoolSize: Int? = null,
  val serverPort: SettingMultiSource<Int>? = null,
  val serverContextPath: SettingMultiSource<String>? = null,
  // fork divergence: kobo proxy is read-only in this fork (DB flag only, not updatable via API)
  val koboProxy: Boolean? = null,
  val koboPort: Int? = null,
  val kepubifyPath: SettingMultiSource<String>? = null,
  val maxUploadFileSizeBytes: Long? = null,
  // fork divergence: next-ui was removed, so nextUiAsDefault is always false and no longer exposed
  val siteName: String? = null,
  val logoImage: String? = null,
  val webdavEnabled: Boolean? = null,
)

fun SettingsDto.public() =
  SettingsDto(
    maxUploadFileSizeBytes = this.maxUploadFileSizeBytes,
    siteName = this.siteName,
    logoImage = this.logoImage,
  )

data class SettingMultiSource<T>(
  val configurationSource: T?,
  val databaseSource: T?,
  val effectiveValue: T?,
)

// moved out of SettingsDto.kt so every DTO lives in its own file
// (kept identical on the wire: GET /api/v1/settings/branding)
