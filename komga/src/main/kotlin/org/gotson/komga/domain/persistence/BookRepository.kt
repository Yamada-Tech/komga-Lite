package org.gotson.komga.domain.persistence

import org.gotson.komga.domain.model.Book
import org.gotson.komga.domain.model.SearchCondition
import org.gotson.komga.domain.model.SearchContext
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.math.BigDecimal
import java.net.URL

interface BookRepository {
  fun findByIdOrNull(bookId: String): Book?

  fun findNotDeletedByLibraryIdAndUrlOrNull(
    libraryId: String,
    url: URL,
  ): Book?

  fun findAll(): Collection<Book>

  fun findAllBySeriesId(seriesId: String): Collection<Book>

  fun findAllBySeriesIds(seriesIds: Collection<String>): Collection<Book>

  /**
   * Books of the oneshot series of a library, used by the read-only WebDAV endpoints to avoid
   * per-request fan-out over every oneshot series.
   */
  fun findByLibraryIdAndOneshotSeriesIds(libraryId: String, seriesIds: Collection<String>): Collection<Book>

  /**
   * Filename lookup scoped to a single series, used by the read-only WebDAV GET path to avoid
   * scanning the whole series for one file name.
   */
  fun findBySeriesIdAndName(seriesId: String, fileName: String): Collection<Book>

  fun findAllNotDeletedByLibraryIdAndUrlNotIn(
    libraryId: String,
    urls: Collection<URL>,
  ): Collection<Book>

  fun findAll(
    searchCondition: SearchCondition.Book?,
    searchContext: SearchContext,
    pageable: Pageable,
  ): Page<Book>

  fun findAllDeletedByFileSize(fileSize: Long): Collection<Book>

  fun findAllByLibraryIdAndWithEmptyHash(libraryId: String): Collection<Book>

  fun findAllByLibraryIdAndWithEmptyHashKoreader(libraryId: String): Collection<Book>

  fun findAllByHashKoreader(hashKoreader: String): Collection<Book>

  fun findAllByLibraryIdAndMediaTypes(
    libraryId: String,
    mediaTypes: Collection<String>,
  ): Collection<Book>

  fun findAllByLibraryIdAndMismatchedExtension(
    libraryId: String,
    mediaType: String,
    extension: String,
  ): Collection<Book>

  fun getLibraryIdOrNull(bookId: String): String?

  fun getSeriesIdOrNull(bookId: String): String?

  fun findFirstIdInSeriesOrNull(seriesId: String): String?

  fun findLastIdInSeriesOrNull(seriesId: String): String?

  fun findFirstUnreadIdInSeriesOrNull(
    seriesId: String,
    userId: String,
  ): String?

  fun findAllIdsBySeriesId(seriesId: String): Collection<String>

  fun findAllIdsByLibraryId(libraryId: String): Collection<String>

  fun existsById(bookId: String): Boolean

  fun insert(book: Book)

  fun insert(books: Collection<Book>)

  fun update(book: Book)

  fun update(books: Collection<Book>)

  fun delete(bookId: String)

  fun delete(bookIds: Collection<String>)

  fun deleteAll()

  fun count(): Long

  fun countGroupedByLibraryId(): Map<String, Int>

  fun getFilesizeGroupedByLibraryId(): Map<String, BigDecimal>
}
