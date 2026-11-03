package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.helper

import android.content.Context
import android.content.res.XmlResourceParser
import android.util.TypedValue
import dev.samandar.walletapp.R
import org.xmlpull.v1.XmlPullParser

fun getSafeIconId(context: Context, iconResId: Int): Int {
    val defaultIcon = R.drawable.default_category

    // Agar ID 0 yoki manfiy bo'lsa, tekshirib o'tirmaymiz
    if (iconResId <= 0) return defaultIcon

    return runCatching {
        val resources = context.resources
        val type = resources.getResourceTypeName(iconResId)
        if (type != "drawable" && type != "mipmap") return defaultIcon

        val value = TypedValue()
        resources.getValue(iconResId, value, true)
        val path = value.string?.toString()?.lowercase().orEmpty()

        when {
            path.endsWith(".png") || path.endsWith(".jpg") ||
                path.endsWith(".jpeg") || path.endsWith(".webp") -> iconResId
            path.endsWith(".xml") && resources.getXml(iconResId).use { it.isVectorDrawableXml() } -> iconResId
            else -> defaultIcon
        }
    }.getOrDefault(defaultIcon)
}

private fun XmlResourceParser.isVectorDrawableXml(): Boolean {
    while (eventType != XmlPullParser.START_TAG && eventType != XmlPullParser.END_DOCUMENT) {
        next()
    }
    return eventType == XmlPullParser.START_TAG && name == "vector"
}
