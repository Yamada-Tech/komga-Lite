package org.gotson.komga.domain.persistence

import org.gotson.komga.domain.model.Media
import org.gotson.komga.domain.model.MediaExtension

interface MediaRepository {
  fun findById(bookId: String): Media

  fun findByIdOrNull(bookId: String): Media?

  /**
   * Bulk lookup of media types, to avoid N single queries in listing endpoints (WebDAV PROPFIND).
   * Books without a media row are simply absent from the result.
   */
  fun getMediaTypesByBookIds(bookIds: Collection<String>): Map<String, String>

  fun getPagesSizes(bookIds: Collection<String>): Collection<Pair<String, Int>>

  fun findExtensionByIdOrNull(bookId: String): MediaExtension?

  fun insert(media: Media)

  fun insert(medias: Collection<Media>)

  fun update(media: Media)

  /**
   * Performs a full copy of a Media, including MediaExtension, pages, and files.
   */
  fun copy(
    fromBookId: String,
    toBookId: String,
  )

  fun delete(bookId: String)

  fun delete(bookIds: Collection<String>)

  fun count(): Long
}
