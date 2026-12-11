package com.farevoya.smm.repository

import com.fasterxml.jackson.databind.ObjectMapper
import com.farevoya.smm.model.PublicationRecord
import com.farevoya.smm.model.PublishRequest
import org.springframework.stereotype.Component

@Component
class JpaPublicationStore(
    private val repository: SmmPublicationJpaRepository,
    private val objectMapper: ObjectMapper
) : PublicationStore {
    override fun find(idempotencyKey: String): PublicationRecord? = repository.findByIdempotencyKey(idempotencyKey)?.toRecord()

    override fun createPending(request: PublishRequest): PublicationRecord = repository.saveAndFlush(
        SmmPublicationEntity(
            idempotencyKey = request.idempotencyKey,
            requestJson = objectMapper.writeValueAsString(request),
            status = "PENDING",
            publicationsJson = objectMapper.writeValueAsString(emptyList<Any>())
        )
    ).toRecord()

    override fun save(record: PublicationRecord): PublicationRecord {
        val entity = repository.findByIdempotencyKey(record.idempotencyKey)
            ?: throw IllegalStateException("Publication record not found: ${record.idempotencyKey}")
        entity.status = record.status.name
        entity.publicationsJson = objectMapper.writeValueAsString(record.publications)
        return repository.save(entity).toRecord()
    }

    private fun SmmPublicationEntity.toRecord(): PublicationRecord = PublicationRecord(
        idempotencyKey = idempotencyKey,
        request = objectMapper.readValue(requestJson, PublishRequest::class.java),
        status = com.farevoya.smm.model.PublicationStatus.valueOf(status),
        publications = objectMapper.readValue(publicationsJson, objectMapper.typeFactory.constructCollectionType(List::class.java, com.farevoya.smm.model.PlatformPublication::class.java))
    )
}
