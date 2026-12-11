package com.farevoya.affiliate.provider

import com.farevoya.affiliate.model.AffiliateLinkRequest
import com.farevoya.affiliate.model.AffiliateProvider

interface AffiliateLinkProvider {
    val provider: AffiliateProvider

    fun buildLink(request: AffiliateLinkRequest): String
}
