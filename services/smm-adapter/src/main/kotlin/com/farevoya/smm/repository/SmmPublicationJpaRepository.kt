package com.farevoya.smm.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import jakarta.persistence.LockModeType

interface SmmPublicationJpaRepository : JpaRepository<SmmPublicationEntity, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    fun findByIdempotencyKey(idempotencyKey: String): SmmPublicationEntity?
}
