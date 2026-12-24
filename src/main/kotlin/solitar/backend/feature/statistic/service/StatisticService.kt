package solitar.backend.feature.statistic.service

import org.slf4j.LoggerFactory
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.dao.DataAccessException
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import solitar.backend.feature.statistic.dto.GlobalStatistics
import solitar.backend.feature.statistic.repository.StatisticRepository
import tools.jackson.databind.ObjectMapper

@Service
class StatisticService(
    private val repository: StatisticRepository,
    private val redis: StringRedisTemplate,
    private val mapper: ObjectMapper,
) {
    private val logger = LoggerFactory.getLogger(StatisticService::class.java)
    private val key = "solitar:statistics:global"

    fun global(): GlobalStatistics =
        try {
            redis.opsForValue().get(key)?.let { mapper.readValue(it, GlobalStatistics::class.java) }
                ?: GlobalStatistics(0, 0)
        } catch (error: DataAccessException) {
            logger.warn("Cannot read global statistics from Redis", error)
            GlobalStatistics(0, 0)
        }

    @EventListener(ApplicationReadyEvent::class)
    @Scheduled(cron = "0 */10 * * * *")
    fun refresh() {
        try {
            redis.opsForValue().set(key, mapper.writeValueAsString(repository.global()))
        } catch (error: DataAccessException) {
            logger.warn("Cannot refresh global statistics", error)
        }
    }
}
