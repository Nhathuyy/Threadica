package com.example

import com.example.contracts.EntityType
import com.example.contracts.Marketplace
import com.example.contracts.RepoResult
import com.example.contracts.ResearchFilter
import com.example.contracts.TrendSource
import com.example.services.mock.MockThreadicaRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun discoveryFeed_containsAllMarketplacesNewsAndVideoCards() = runBlocking {
        val repo = MockThreadicaRepository()
        val result = repo.getFeed(entityFilter = null, filter = ResearchFilter())
        val cards = (result as RepoResult.Success).data

        val marketplaces = cards.mapNotNull { it.marketplace }.toSet()
        assertTrue(marketplaces.containsAll(listOf(Marketplace.ETSY, Marketplace.EBAY, Marketplace.TIKTOK, Marketplace.AMAZON)))

        val newsCards = cards.filter { it.entityType == EntityType.NEWS }
        assertTrue(newsCards.isNotEmpty())
        assertTrue(newsCards.any { it.newsTrendMeta != null && TrendSource.GOOGLE in it.newsTrendMeta!!.sourceBadges && TrendSource.X in it.newsTrendMeta!!.sourceBadges })
        assertTrue(cards.any { (it.videoDurationSec ?: 0) > 0 })
    }
}
