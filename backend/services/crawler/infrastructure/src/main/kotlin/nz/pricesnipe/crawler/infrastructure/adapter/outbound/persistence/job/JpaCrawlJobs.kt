package nz.pricesnipe.crawler.infrastructure.adapter.outbound.persistence.job

import nz.pricesnipe.crawler.application.port.outbound.CrawlJobAlreadyExistsException
import nz.pricesnipe.crawler.application.port.outbound.CrawlJobs
import nz.pricesnipe.crawler.domain.job.CrawlJob
import nz.pricesnipe.crawler.domain.job.CrawlJobId
import org.hibernate.exception.ConstraintViolationException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class JpaCrawlJobs(
    private val repository: JpaCrawlJobsRepository,
) : CrawlJobs {
    @Transactional(readOnly = true)
    override fun existsById(id: CrawlJobId): Boolean = repository.existsById(id.value)

    @Transactional
    override fun create(crawlJob: CrawlJob) {
        try {
            // flushed so that a duplicate id fails here rather than at commit
            repository.saveAndFlush(crawlJob.toEntity())
        } catch (e: DataIntegrityViolationException) {
            if (!e.isDuplicateId()) throw e
            throw CrawlJobAlreadyExistsException(crawlJob.id, e)
        }
    }

    private fun DataIntegrityViolationException.isDuplicateId(): Boolean =
        (cause as? ConstraintViolationException)?.constraintName == PRIMARY_KEY

    private companion object {
        const val PRIMARY_KEY = "pk_crawl_job"
    }
}
