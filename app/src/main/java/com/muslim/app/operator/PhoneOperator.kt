package com.muslim.app.operator

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

data class OperatorApp(val packageName: String, val label: String)

/**
 * Permission-light phone operator built only on documented Android intents and PackageManager
 * queries. It never reads other apps' screens and never performs hidden accessibility actions.
 */
object PhoneOperator {
    const val OPEN_APP = "OPEN_APP"
    const val WEB_SEARCH = "WEB_SEARCH"
    const val MAPS = "MAPS"
    const val DIAL = "DIAL"
    const val SMS = "SMS"
    const val EMAIL = "EMAIL"

    val quickActions = listOf(
        Triple(WEB_SEARCH, "بحث في الويب", "Web search"),
        Triple(MAPS, "بحث في الخرائط", "Search maps"),
        Triple(DIAL, "فتح لوحة الاتصال", "Open dialer"),
        Triple(SMS, "كتابة رسالة نصية", "Compose SMS"),
        Triple(EMAIL, "كتابة بريد إلكتروني", "Compose email")
    )

    fun installedApps(context: Context): List<OperatorApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return runCatching {
            pm.queryIntentActivities(intent, 0)
                .map { OperatorApp(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
                .filter { it.packageName != context.packageName }
                .distinctBy { it.packageName }
                .sortedBy { it.label.lowercase() }
        }.getOrDefault(emptyList())
    }

    fun launch(context: Context, type: String, target: String, detail: String = ""): Result<String> {
        val cleanTarget = target.trim()
        val intent: Intent = when (type) {
            OPEN_APP -> {
                if (cleanTarget.isBlank()) return Result.failure(IllegalArgumentException("Package name is required"))
                context.packageManager.getLaunchIntentForPackage(cleanTarget)
                    ?: return Result.failure(IllegalStateException("App is not available"))
            }
            WEB_SEARCH -> {
                if (cleanTarget.isBlank()) return Result.failure(IllegalArgumentException("Search text is required"))
                Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(cleanTarget)))
            }
            MAPS -> {
                if (cleanTarget.isBlank()) return Result.failure(IllegalArgumentException("Place is required"))
                Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(cleanTarget)))
            }
            DIAL -> {
                if (cleanTarget.isBlank()) return Result.failure(IllegalArgumentException("Phone number is required"))
                Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(cleanTarget)))
            }
            SMS -> {
                if (cleanTarget.isBlank()) return Result.failure(IllegalArgumentException("Phone number is required"))
                Intent(Intent.ACTION_SENDTO, Uri.parse("sms:" + Uri.encode(cleanTarget))).apply {
                    if (detail.isNotBlank()) putExtra("sms_body", detail.trim())
                }
            }
            EMAIL -> {
                if (cleanTarget.isBlank()) return Result.failure(IllegalArgumentException("Email address is required"))
                Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + Uri.encode(cleanTarget))).apply {
                    putExtra(Intent.EXTRA_SUBJECT, "MUSLIM")
                    if (detail.isNotBlank()) putExtra(Intent.EXTRA_TEXT, detail.trim())
                }
            }
            else -> return Result.failure(IllegalArgumentException("Unsupported operator action"))
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            Result.success(intent.toUri(Intent.URI_INTENT_SCHEME) ?: type)
        } catch (error: ActivityNotFoundException) {
            Result.failure(IllegalStateException("No app can handle this action", error))
        } catch (error: SecurityException) {
            Result.failure(IllegalStateException("Permission denied for this action", error))
        }
    }
}
