package com.farevoya.smm.repository

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "smm_publications")
open class SmmPublicationEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    open var id: Long? = null,
    @Column(name = "idempotency_key", nullable = false, unique = true)
    open var idempotencyKey: String = "",
    @Column(name = "request_json", nullable = false, columnDefinition = "TEXT")
    open var requestJson: String = "",
    @Column(nullable = false)
    open var status: String = "PENDING",
    @Column(name = "publications_json", nullable = false, columnDefinition = "TEXT")
    open var publicationsJson: String = ""
)
