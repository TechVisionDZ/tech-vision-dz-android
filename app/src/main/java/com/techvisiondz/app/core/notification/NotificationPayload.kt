package com.techvisiondz.app.core.notification

/**
 * Normalised content of an FCM message.
 *
 * FCM can deliver:
 *  - a **notification + data** message (foreground: [TechVisionMessagingService]
 *    renders it; background: Android renders it with the manifest defaults), or
 *  - a **data-only** message (always routed through
 *    [TechVisionMessagingService.onMessageReceived]).
 *
 * This parser keeps both paths consistent and guarantees an unknown channel id
 * falls back to the news channel instead of dropping the notification.
 */
data class NotificationPayload(
    val title: String,
    val body: String,
    val channelId: String,
    val articleSlug: String?,
    val targetRoute: String?,
) {
    companion object {
        fun from(
            data: Map<String, String>,
            notificationTitle: String?,
            notificationBody: String?,
            notificationChannelId: String?,
        ): NotificationPayload? {
            val title = notificationTitle?.takeIf { it.isNotBlank() }
                ?: data["title"]?.takeIf { it.isNotBlank() }
                ?: data["article_title"]?.takeIf { it.isNotBlank() }
                ?: data["headline"]?.takeIf { it.isNotBlank() }
                ?: data["subject"]?.takeIf { it.isNotBlank() }
                ?: return null
            val body = notificationBody?.takeIf { it.isNotBlank() }
                ?: data["body"]?.takeIf { it.isNotBlank() }
                ?: data["article_body"]?.takeIf { it.isNotBlank() }
                ?: data["content"]?.takeIf { it.isNotBlank() }
                ?: data["description"]?.takeIf { it.isNotBlank() }
                ?: return null

            val requestedChannelId = data["channel_id"]?.takeIf { it.isNotBlank() }
                ?: data["type"]?.takeIf { it.isNotBlank() }
                ?: notificationChannelId

            return NotificationPayload(
                title = title,
                body = body,
                channelId = NotificationHelper.normalizeChannelId(requestedChannelId),
                articleSlug = data["article_slug"] ?: data["slug"] ?: data["article_id"],
                targetRoute = data["target_route"] ?: data["route"] ?: data["url"],
            )
        }
    }
}
