package fr.coppernic.lib.utils.io

import android.content.ContentResolver
import android.content.Context
import android.net.Uri


fun Int.toResUri(context: Context): Uri {
    return Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE + "://" +
            context.resources.getResourcePackageName(this) + '/' +
            context.resources.getResourceTypeName(this) + '/' +
            context.resources.getResourceEntryName(this))
}

fun Context.getMyColor(resId: Int): Int {
    return resources.getColor(resId, theme)
}
