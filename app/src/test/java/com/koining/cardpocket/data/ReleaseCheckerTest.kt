package com.koining.cardpocket.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseCheckerTest {

    @Test
    fun compareSemVer_ordersVersionsCorrectly() {
        assertTrue(ReleaseChecker.compareSemVer("1.2.58", "1.2.57") > 0)
        assertEquals(0, ReleaseChecker.compareSemVer("1.2.57", "v1.2.57"))
        assertTrue(ReleaseChecker.compareSemVer("1.2.9", "1.2.10") < 0)
    }

    @Test
    fun parseReleaseJson_detectsNewerAndCurrentVersion() {
        val newerJson = """{"name":"CardPocket v1.2.60","body":"update","html_url":"https://example.com/r"}"""
        val res1 = ReleaseChecker.parseReleaseJson(newerJson, "1.2.57")
        assertEquals("1.2.60", res1.latestVersion)
        assertTrue(res1.hasUpdate)
        assertEquals("https://example.com/r", res1.releaseUrl)

        val sameJson = """{"name":"latest-debug","body":"Build for v1.2.57"}"""
        val res2 = ReleaseChecker.parseReleaseJson(sameJson, "1.2.57")
        assertEquals("1.2.57", res2.latestVersion)
        assertFalse(res2.hasUpdate)
    }

    @Test
    fun parseReleaseHtml_extractsVersionFromGitHubTitle() {
        val html = "<html><head><title>Release CardPocket Debug APK (v1.2.69) · KOINING/CardPocket · GitHub</title></head></html>"
        val res = ReleaseChecker.parseReleaseHtml(html, "1.2.66")
        assertEquals("1.2.69", res.latestVersion)
        assertTrue(res.hasUpdate)
    }
}
