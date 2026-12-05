package db.migration.sqlite

import io.github.oshai.kotlinlogging.KotlinLogging
import org.flywaydb.core.api.migration.BaseJavaMigration
import org.flywaydb.core.api.migration.Context
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.SingleConnectionDataSource

private val logger = KotlinLogging.logger {}

/**
 * Fork-only migration: removes the per-user content restriction storage
 * (age restriction columns and the sharing label table).
 *
 * The content restriction feature is effectively disabled in this fork since
 * V99991110000000 removed the series-side metadata (AGE_RATING, SERIES_METADATA_SHARING),
 * so the user-side columns/tables were dead weight. This migration performs the
 * corresponding schema shrinkage.
 *
 * Version 99991110000001 follows V99991110000000 (already applied to live databases,
 * so it cannot be appended to that file). Statements are idempotent (PRAGMA-guarded
 * column drops, DROP TABLE IF EXISTS).
 */
class V99991110000001__remove_user_restrictions : BaseJavaMigration() {
  override fun migrate(context: Context) {
    val jdbcTemplate = JdbcTemplate(SingleConnectionDataSource(context.connection, true))

    jdbcTemplate.execute("DROP TABLE IF EXISTS USER_SHARING")
    dropColumn(jdbcTemplate, "USER", "AGE_RESTRICTION")
    dropColumn(jdbcTemplate, "USER", "AGE_RESTRICTION_ALLOW_ONLY")
  }

  private fun columns(
    jdbcTemplate: JdbcTemplate,
    table: String,
  ): Set<String> =
    jdbcTemplate.queryForList("PRAGMA table_info($table)")
      .mapNotNull { it["name"] as? String }
      .map { it.uppercase() }
      .toSet()

  private fun dropColumn(
    jdbcTemplate: JdbcTemplate,
    table: String,
    column: String,
  ) {
    if (column in columns(jdbcTemplate, table)) {
      logger.info { "Dropping $table.$column column" }
      jdbcTemplate.execute("ALTER TABLE $table DROP COLUMN $column")
    }
  }
}
