package solitar.backend.feature.url.persistence

import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.LongEntity
import org.jetbrains.exposed.v1.dao.LongEntityClass

class UrlEntity(id: EntityID<Long>) : LongEntity(id) {

    companion object : LongEntityClass<UrlEntity>(UrlsTable)

    var shortCode by UrlsTable.shortCode
    var hasAlias by UrlsTable.hasAlias
    var originalUrl by UrlsTable.originalUrl
    var password by UrlsTable.password
    var clickCount by UrlsTable.clickCount
    var isDisabled by UrlsTable.isDisabled
    var expiresAt by UrlsTable.expiresAt
    var createdAt by UrlsTable.createdAt
}
