package com.techvisiondz.app.core.notification

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM coverage of the FCM payload normaliser used by
 * [TechVisionMessagingService] for foreground and data-only messages.
 */
class NotificationPayloadTest {

    @Test
    fun notificationAndDataPayloadPrefersNotificationContent() {
        val payload = NotificationPayload.from(
            data = mapOf(
                "title" to "data title",
                "body" to "data body",
                "channel_id" to NotificationHelper.CHANNEL_ALERTS_ID,
                "article_slug" to "ai-breakthrough",
                "target_route" to "article/ai-breakthrough",
            ),
            notificationTitle = "notification title",
            notificationBody = "notification body",
            notificationChannelId = NotificationHelper.CHANNEL_NEWS_ID,
        )

        requireNotNull(payload)
        assertEquals("notification title", payload.title)
        assertEquals("notification body", payload.body)
        // data.channel_id wins over notification.channelId
        assertEquals(NotificationHelper.CHANNEL_ALERTS_ID, payload.channelId)
        assertEquals("ai-breakthrough", payload.articleSlug)
        assertEquals("article/ai-breakthrough", payload.targetRoute)
    }

    @Test
    fun dataOnlyPayloadUsesDataKeysAndDefaultsToNews() {
        val payload = NotificationPayload.from(
            data = mapOf(
                "title" to "New article",
                "body" to "A fresh tech story",
                "slug" to "fresh-story",
                "route" to "article/fresh-story",
            ),
            notificationTitle = null,
            notificationBody = null,
            notificationChannelId = null,
        )

        requireNotNull(payload)
        assertEquals("New article", payload.title)
        assertEquals("A fresh tech story", payload.body)
        assertEquals(NotificationHelper.CHANNEL_NEWS_ID, payload.channelId)
        assertEquals("fresh-story", payload.articleSlug)
        assertEquals("article/fresh-story", payload.targetRoute)
    }

    @Test
    fun invalidChannelIdFallsBackToNews() {
        val payload = NotificationPayload.from(
            data = mapOf(
                "title" to "Title",
                "body" to "Body",
                "channel_id" to "not_a_real_channel",
            ),
            notificationTitle = null,
            notificationBody = null,
            notificationChannelId = null,
        )

        requireNotNull(payload)
        assertEquals(NotificationHelper.CHANNEL_NEWS_ID, payload.channelId)
    }

    @Test
    fun missingTitleReturnsNull() {
        val payload = NotificationPayload.from(
            data = mapOf("body" to "Body only"),
            notificationTitle = null,
            notificationBody = null,
            notificationChannelId = null,
        )

        assertNull(payload)
    }

    @Test
    fun missingBodyReturnsNull() {
        val payload = NotificationPayload.from(
            data = mapOf("title" to "Title only"),
            notificationTitle = null,
            notificationBody = null,
            notificationChannelId = null,
        )

        assertNull(payload)
    }

    @Test
    fun blankValuesAreTreatedAsMissing() {
        val payload = NotificationPayload.from(
            data = mapOf("title" to "   ", "body" to ""),
            notificationTitle = "  ",
            notificationBody = " ",
            notificationChannelId = null,
        )

        assertNull(payload)
    }

    @Test
    fun notificationChannelIdUsedWhenDataHasNoChannel() {
        val payload = NotificationPayload.from(
            data = mapOf("title" to "Title", "body" to "Body"),
            notificationTitle = null,
            notificationBody = null,
            notificationChannelId = NotificationHelper.CHANNEL_ANNOUNCEMENTS_ID,
        )

        requireNotNull(payload)
        assertEquals(NotificationHelper.CHANNEL_ANNOUNCEMENTS_ID, payload.channelId)
    }

    @Test
    fun alternativePayloadKeysAreParsedCorrectly() {
        val payload = NotificationPayload.from(
            data = mapOf(
                "article_title" to "Alternative Title",
                "article_body" to "Alternative Body",
                "type" to NotificationHelper.CHANNEL_ALERTS_ID,
                "slug" to "alt-slug",
                "url" to "alt-route",
            ),
            notificationTitle = null,
            notificationBody = null,
            notificationChannelId = null,
        )

        requireNotNull(payload)
        assertEquals("Alternative Title", payload.title)
        assertEquals("Alternative Body", payload.body)
        assertEquals(NotificationHelper.CHANNEL_ALERTS_ID, payload.channelId)
        assertEquals("alt-slug", payload.articleSlug)
        assertEquals("alt-route", payload.targetRoute)
    }

    @Test
    fun updatePayloadUsesAnnouncementsChannelAndUpdateRoute() {
        val payload = NotificationPayload.from(
            data = mapOf(
                "type" to "update",
                "title" to "Update available",
                "body" to "Version 1.3.0 is ready",
                "version_code" to "30",
                "mandatory" to "true",
            ),
            notificationTitle = null,
            notificationBody = null,
            notificationChannelId = null,
        )

        requireNotNull(payload)
        assertEquals(NotificationHelper.CHANNEL_ANNOUNCEMENTS_ID, payload.channelId)
        assertEquals(NotificationHelper.ROUTE_UPDATE_CENTER, payload.targetRoute)
        assertTrue(payload.isUpdate)
        assertEquals(30, payload.updateVersionCode)
        assertTrue(payload.mandatoryHint)
        assertNull(payload.articleSlug)
    }

    @Test
    fun updatePayloadRejectsInvalidVersionCodeAndKeepsExplicitRoute() {
        val payload = NotificationPayload.from(
            data = mapOf(
                "type" to "app_update",
                "title" to "Update available",
                "body" to "Body",
                "version_code" to "not-a-number",
                "target_route" to "update_center",
            ),
            notificationTitle = null,
            notificationBody = null,
            notificationChannelId = null,
        )

        requireNotNull(payload)
        assertTrue(payload.isUpdate)
        assertNull(payload.updateVersionCode)
        assertEquals("update_center", payload.targetRoute)
    }

    @Test
    fun articlePayloadsAreNeverMarkedAsUpdates() {
        val payload = NotificationPayload.from(
            data = mapOf(
                "title" to "Article",
                "body" to "Body",
                "type" to "news",
                "slug" to "slug",
            ),
            notificationTitle = null,
            notificationBody = null,
            notificationChannelId = null,
        )

        requireNotNull(payload)
        assertFalse(payload.isUpdate)
        assertNull(payload.updateVersionCode)
        assertEquals(NotificationHelper.CHANNEL_NEWS_ID, payload.channelId)
    }
}
