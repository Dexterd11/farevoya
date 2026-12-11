package com.farevoya.smm.repository

import com.farevoya.smm.model.PublicationRecord
import com.farevoya.smm.model.PublishRequest

interface PublicationStore {
    fun find(idempotencyKey: String): PublicationRecord?
    fun createPending(request: PublishRequest): PublicationRecord
    fun save(record: PublicationRecord): PublicationRecord
}
