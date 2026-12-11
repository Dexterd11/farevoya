package com.farevoya.affiliate.service

import com.farevoya.affiliate.model.AffiliateLinkRequest
import com.farevoya.affiliate.model.AffiliateLinkResponse
import com.farevoya.affiliate.provider.AffiliateLinkProvider
import org.springframework.stereotype.Service

@Service
class AffiliateLinkService(providers: List<AffiliateLinkProvider>) {
    private val providersByName = providers.associateBy { it.provider }

    fun getLink(request: AffiliateLinkRequest): AffiliateLinkResponse {
        val provider = providersByName[request.provider]
            ?: error("Affiliate provider is not configured: ${request.provider}")
        return AffiliateLinkResponse(request.provider, provider.buildLink(request))
    }
}
