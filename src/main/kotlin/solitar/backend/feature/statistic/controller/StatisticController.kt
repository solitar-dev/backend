package solitar.backend.feature.statistic.controller

import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import solitar.backend.feature.statistic.dto.GlobalStatistics
import solitar.backend.feature.statistic.service.StatisticService

@RestController
@RequestMapping("/statistics", produces = [MediaType.APPLICATION_JSON_VALUE])
class StatisticController(private val service: StatisticService) {
    @GetMapping fun global(): GlobalStatistics = service.global()
}
