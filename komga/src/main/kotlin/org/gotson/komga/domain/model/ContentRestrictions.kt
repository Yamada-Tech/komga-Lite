package org.gotson.komga.domain.model

import java.io.Serial
import java.io.Serializable

/**
 * Fork note: content restrictions (age rating, sharing labels) are removed in this fork because
 * the series-side metadata they applied to (AGE_RATING, SERIES_METADATA_SHARING) was dropped by
 * V99991110000000, and the user-side storage was dropped by V99991110000001.
 * The type is kept as an empty shell so search contexts and DAO plumbing compile unchanged;
 * [isRestricted] is always false.
 */
class ContentRestrictions : Serializable {
  val isRestricted: Boolean
    get() = false

  override fun toString(): String = "ContentRestrictions()"

  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    return other is ContentRestrictions
  }

  override fun hashCode(): Int = javaClass.hashCode()

  companion object {
    @Serial
    private const val serialVersionUID: Long = -6674967573322990355L
  }
}
