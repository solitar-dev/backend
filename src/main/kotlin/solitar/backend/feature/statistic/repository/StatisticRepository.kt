package solitar.backend.feature.statistic.repository

import org.jetbrains.exposed.v1.core.count
import org.jetbrains.exposed.v1.core.sum
import org.jetbrains.exposed.v1.jdbc.select
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import solitar.backend.feature.statistic.dto.GlobalStatistics
import solitar.backend.feature.url.persistence.UrlsTable

@Repository
@Transactional(readOnly = true)
class StatisticRepository {
    fun global(): GlobalStatistics {
        val links = UrlsTable.id.count()
        val clicks = UrlsTable.clickCount.sum()
        val row = UrlsTable.select(links, clicks).single()
        return GlobalStatistics(row[links], row[clicks] ?: 0L)
    }
}
