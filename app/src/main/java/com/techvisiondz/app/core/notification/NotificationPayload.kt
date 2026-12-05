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
 *
 * Update messages are a distinct type (`type = "update"`): they reuse the
 * existing announcements channel, always deep-link to the Update Center and
 * carry the release `version_code` for per-release dedupe. Article payloads are
 * unchanged.
 */
data class NotificationPayload(
    val title: String,
    val body: String,
    val channelId: String,
    val articleSlug: String?,
    val targetRoute: String?,
    val isUpdate: Boolean = false,
    val updateVersionCode: Int? = null,
    val mandatoryHint: Boolean = false,
) {
    companion object {
        private val UPDATE_TYPES = setOf("update", "app_update", "update_available")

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

            val isUpdate = data["type"]?.trim()?.lowercase() in UPDATE_TYPES

            val requestedChannelId = data["channel_id"]?.takeIf { it.isNotBlank() }
                ?: if (isUpdate) {
                    // Update pushes share the existing announcements channel so
                    // no new Firebase channel/project is introduced.
                    NotificationHelper.CHANNEL_ANNOUNCEMENTS_ID
                } else {
                    data["type"]?.takeIf { it.isNotBlank() }
                }
                ?: notificationChannelId

            return NotificationPayload(
                title = title,
                body = body,
                channelId = NotificationHelper.normalizeChannelId(requestedChannelId),
                articleSlug = if (isUpdate) {
                    null
                } else {
                    data["article_slug"] ?: data["slug"] ?: data["article_id"]
                },
                targetRoute = data["target_route"] ?: data["route"] ?: data["url"]
                    ?: if (isUpdate) NotificationHelper.ROUTE_UPDATE_CENTER else null,
                isUpdate = isUpdate,
                updateVersionCode = data["version_code"]?.trim()?.toIntOrNull()
                    ?.takeIf { it > 0 },
                // Only affects message wording; mandatory enforcement always
                // comes from validated GitHub release metadata, never from a
                // push payload.
                mandatoryHint = data["mandatory"]?.equals("true", ignoreCase = true) == true,
            )
        }
    }
}
