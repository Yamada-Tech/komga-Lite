package org.gotson.komga.infrastructure.jooq.main

import org.gotson.komga.domain.model.ApiKey
import org.gotson.komga.domain.model.ContentRestrictions
import org.gotson.komga.domain.model.KomgaUser
import org.gotson.komga.domain.model.UserRoles
import org.gotson.komga.domain.persistence.KomgaUserRepository
import org.gotson.komga.infrastructure.jooq.SplitDslDaoBase
import org.gotson.komga.jooq.main.Tables
import org.gotson.komga.jooq.main.tables.records.UserApiKeyRecord
import org.gotson.komga.language.toCurrentTimeZone
import org.jooq.DSLContext
import org.jooq.Record
import org.jooq.ResultQuery
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.time.ZoneId

@Component
class KomgaUserDao(
  dslRW: DSLContext,
  @Qualifier("dslContextRO") dslRO: DSLContext,
) : SplitDslDaoBase(dslRW, dslRO),
  KomgaUserRepository {
  private val u = Tables.USER
  private val ur = Tables.USER_ROLE
  private val ul = Tables.USER_LIBRARY_SHARING
  private val ar = Tables.ANNOUNCEMENTS_READ
  private val uak = Tables.USER_API_KEY

  override fun count(): Long = dslRO.fetchCount(u).toLong()

  override fun findAll(): Collection<KomgaUser> =
    dslRO
      .selectBase()
      .fetchAndMap(dslRO)

  override fun findApiKeyByUserId(userId: String): Collection<ApiKey> =
    dslRO
      .selectFrom(uak)
      .where(uak.USER_ID.eq(userId))
      .fetchInto(uak)
      .map {
        it.toDomain()
      }

  override fun findByIdOrNull(id: String): KomgaUser? =
    dslRO
      .selectBase()
      .where(u.ID.equal(id))
      .fetchAndMap(dslRO)
      .firstOrNull()

  private fun DSLContext.selectBase() =
    select(*u.fields())
      .select(ul.LIBRARY_ID)
      .from(u)
      .leftJoin(ul)
      .onKey()

  private fun ResultQuery<Record>.fetchAndMap(dsl: DSLContext) =
    this
      .fetchGroups({ it.into(u) }, { it.into(ul) })
      .map { (userRecord, ulr) ->
        val roles =
          dsl
            .select(ur.ROLE)
            .from(ur)
            .where(ur.USER_ID.eq(userRecord.id))
            .fetch(ur.ROLE)
        KomgaUser(
          email = userRecord.email,
          password = userRecord.password,
          roles = UserRoles.valuesOf(roles),
          sharedLibrariesIds = ulr.mapNotNull { it.libraryId }.toSet(),
          sharedAllLibraries = userRecord.sharedAllLibraries,
          restrictions = ContentRestrictions(),
          id = userRecord.id,
          createdDate = userRecord.createdDate.toCurrentTimeZone(),
          lastModifiedDate = userRecord.lastModifiedDate.toCurrentTimeZone(),
          lastLoginDate = userRecord.lastLoginDate?.toCurrentTimeZone(),
        )
      }

  @Transactional
  override fun insert(user: KomgaUser) {
    dslRW
      .insertInto(u)
      .set(u.ID, user.id)
      .set(u.EMAIL, user.email)
      .set(u.PASSWORD, user.password)
      .set(u.SHARED_ALL_LIBRARIES, user.sharedAllLibraries)
      .execute()

    dslRW.insertRoles(user)
    dslRW.insertSharedLibraries(user)
  }

  override fun insert(apiKey: ApiKey) {
    dslRW
      .insertInto(uak)
      .set(uak.ID, apiKey.id)
      .set(uak.USER_ID, apiKey.userId)
      .set(uak.API_KEY, apiKey.key)
      .set(uak.COMMENT, apiKey.comment)
      .execute()
  }

  @Transactional
  override fun update(user: KomgaUser) {
    dslRW
      .update(u)
      .set(u.EMAIL, user.email)
      .set(u.PASSWORD, user.password)
      .set(u.SHARED_ALL_LIBRARIES, user.sharedAllLibraries)
      .set(u.LAST_MODIFIED_DATE, LocalDateTime.now(ZoneId.of("Z")))
      .where(u.ID.eq(user.id))
      .execute()

    dslRW
      .deleteFrom(ur)
      .where(ur.USER_ID.eq(user.id))
      .execute()

    dslRW
      .deleteFrom(ul)
      .where(ul.USER_ID.eq(user.id))
      .execute()

    dslRW.insertRoles(user)
    dslRW.insertSharedLibraries(user)
  }

  override fun updateLastLoginDate(userId: String) {
    dslRW
      .update(u)
      .set(u.LAST_LOGIN_DATE, LocalDateTime.now(ZoneId.of("Z")))
      .where(u.ID.eq(userId))
      .execute()
  }

  override fun saveAnnouncementIdsRead(
    user: KomgaUser,
    announcementIds: Set<String>,
  ) {
    dslRW
      .batch(
        announcementIds.map {
          dslRW.insertInto(ar).values(user.id, it).onDuplicateKeyIgnore()
        },
      ).execute()
  }

  private fun DSLContext.insertRoles(user: KomgaUser) {
    user.roles.forEach {
      this
        .insertInto(ur)
        .columns(ur.USER_ID, ur.ROLE)
        .values(user.id, it.name)
        .execute()
    }
  }

  private fun DSLContext.insertSharedLibraries(user: KomgaUser) {
    user.sharedLibrariesIds.forEach {
      this
        .insertInto(ul)
        .columns(ul.USER_ID, ul.LIBRARY_ID)
        .values(user.id, it)
        .execute()
    }
  }

  @Transactional
  override fun delete(userId: String) {
    dslRW.deleteFrom(uak).where(uak.USER_ID.equal(userId)).execute()
    dslRW.deleteFrom(ar).where(ar.USER_ID.equal(userId)).execute()
    dslRW.deleteFrom(ul).where(ul.USER_ID.equal(userId)).execute()
    dslRW.deleteFrom(ur).where(ur.USER_ID.equal(userId)).execute()
    dslRW.deleteFrom(u).where(u.ID.equal(userId)).execute()
  }

  @Transactional
  override fun deleteAll() {
    dslRW.deleteFrom(uak).execute()
    dslRW.deleteFrom(ar).execute()
    dslRW.deleteFrom(ul).execute()
    dslRW.deleteFrom(ur).execute()
    dslRW.deleteFrom(u).execute()
  }

  override fun deleteApiKeyByIdAndUserId(
    apiKeyId: String,
    userId: String,
  ) {
    dslRW
      .deleteFrom(uak)
      .where(uak.ID.eq(apiKeyId))
      .and(uak.USER_ID.eq(userId))
      .execute()
  }

  override fun deleteApiKeyByUserId(userId: String) {
    dslRW.deleteFrom(uak).where(uak.USER_ID.eq(userId)).execute()
  }

  override fun findAnnouncementIdsReadByUserId(userId: String): Set<String> =
    dslRO
      .select(ar.ANNOUNCEMENT_ID)
      .from(ar)
      .where(ar.USER_ID.eq(userId))
      .fetchSet(ar.ANNOUNCEMENT_ID)

  override fun existsByEmailIgnoreCase(email: String): Boolean =
    dslRO.fetchExists(
      dslRO
        .selectFrom(u)
        .where(u.EMAIL.equalIgnoreCase(email)),
    )

  override fun existsApiKeyByIdAndUserId(
    apiKeyId: String,
    userId: String,
  ): Boolean = dslRO.fetchExists(uak, uak.ID.eq(apiKeyId).and(uak.USER_ID.eq(userId)))

  override fun existsApiKeyByCommentAndUserId(
    comment: String,
    userId: String,
  ): Boolean = dslRO.fetchExists(uak, uak.COMMENT.equalIgnoreCase(comment).and(uak.USER_ID.eq(userId)))

  override fun findByEmailIgnoreCaseOrNull(email: String): KomgaUser? =
    dslRO
      .selectBase()
      .where(u.EMAIL.equalIgnoreCase(email))
      .fetchAndMap(dslRO)
      .firstOrNull()

  override fun findByApiKeyOrNull(apiKey: String): Pair<KomgaUser, ApiKey>? {
    val user =
      dslRO
        .selectBase()
        .leftJoin(uak)
        .on(u.ID.eq(uak.USER_ID))
        .where(uak.API_KEY.eq(apiKey))
        .fetchAndMap(dslRO)
        .firstOrNull() ?: return null

    val key =
      dslRO
        .selectFrom(uak)
        .where(uak.API_KEY.eq(apiKey))
        .fetchInto(uak)
        .map { it.toDomain() }
        .firstOrNull() ?: return null

    return Pair(user, key)
  }

  private fun UserApiKeyRecord.toDomain() =
    ApiKey(
      id = id,
      userId = userId,
      key = apiKey,
      comment = comment,
      createdDate = createdDate.toCurrentTimeZone(),
      lastModifiedDate = lastModifiedDate.toCurrentTimeZone(),
    )
}
