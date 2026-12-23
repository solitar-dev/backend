package solitar.backend.feature.url.persistence

import java.time.OffsetDateTime
import java.time.ZoneOffset
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.Sequence
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IdTable
import org.jetbrains.exposed.v1.datetime.timestampWithTimeZone
import solitar.backend.common.constants.UrlConstants

object UrlsTable : IdTable<Long>("urls") {
    val idSequence = Sequence("url_seq")

    override val id: Column<EntityID<Long>> = long("id").autoIncrement(idSequence).entityId()

    val shortCode = varchar("short_code", UrlConstants.SHORT_CODE_MAX_LENGTH).uniqueIndex()

    val hasAlias = bool("has_alias").default(false)

    val originalUrl = text("original_url")

    val password = text("password").nullable()

    val clickCount = long("click_count").default(0L)

    val isDisabled = bool("is_disabled").default(false)

    val expiresAt = timestampWithTimeZone("expires_at").nullable()

    val createdAt =
        timestampWithTimeZone("created_at").clientDefault { OffsetDateTime.now(ZoneOffset.UTC) }

    override val primaryKey: PrimaryKey = PrimaryKey(id)
}
