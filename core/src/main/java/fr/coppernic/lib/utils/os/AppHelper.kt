package fr.coppernic.lib.utils.os

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Looper
import android.os.PowerManager
import fr.coppernic.lib.utils.BuildConfig
import fr.coppernic.lib.utils.core.HashHelpers
import fr.coppernic.lib.utils.io.BytesHelper
import fr.coppernic.lib.utils.log.LogDefines.LOG
import fr.coppernic.lib.utils.result.RESULT
import java.io.ByteArrayOutputStream
import java.io.IOException

const val UID_SYSTEM = 1000

@Suppress("MemberVisibilityCanBePrivate", "unused")
object AppHelper {
    private val DEBUG = BuildConfig.DEBUG

    /**
     * Return the unique id of the context's package
     *
     * @param context Context
     * @return UID
     */
    fun getPackageUid(context: Context): Int {
        var ret = 0
        val packageName = context.packageName
        val pm = context.packageManager
        try {
            val pi = pm.getPackageInfo(packageName, PackageManager.GET_GIDS)
            // Same fallback as an unknown package: 0
            ret = pi.applicationInfo?.uid ?: 0
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }

        return ret
    }

    /**
     * Return true if the app is a system one
     *
     * @param context Context
     * @return true if system, false otherwise
     */
    fun isSharingSystemUid(context: Context): Boolean {
        return UID_SYSTEM == getPackageUid(context)
    }

    /**
     * @return true if the current thread is the UI one
     */
    fun isUiThread(): Boolean {
        return Looper.getMainLooper() == Looper.myLooper()
    }

    /**
     * Tell is an app is installed
     *
     * @param ctx         Context
     * @param packageName app's package name
     * @return true if app is installed, false otherwise
     */
    fun isPackageInstalled(ctx: Context, packageName: String): Boolean {
        val pm = ctx.packageManager
        return try {
            val info = pm.getPackageInfo(packageName, 0)
            info != null
        } catch (e: PackageManager.NameNotFoundException) {
            LOG.trace(e.toString())
            false
        }
    }

    /**
     * Get first package found according to regex provided in input
     *
     * @param ctx     Context
     * @param pattern Regex pattern of the package to find
     * @return Package name found of empty string
     */
    fun getFirstInstalledPackageWithPattern(ctx: Context, pattern: String): String {
        val pm = ctx.packageManager
        val packages = pm.getInstalledPackages(PackageManager.GET_META_DATA)
        for (info in packages) {
            if (info.packageName.matches(pattern.toRegex())) {
                return info.packageName
            }
        }
        return ""
    }

    /**
     * Return the application's version name.
     *
     * @param packageName The name of the package.
     * @return the application's version name
     */
    fun getAppVersionName(context: Context, packageName: String = context.packageName): String {
        if (packageName.trim().isEmpty()) return ""
        return try {
            context.packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            ""
        }

    }

    /**
     * Return the application's version code.
     *
     * @param packageName The name of the package.
     * @return the application's version code
     */
    fun getAppVersionCode(context: Context, packageName: String = context.packageName): Int {
        if (packageName.trim().isEmpty()) return -1
        return try {
            // Lower 32 bits: same value as the deprecated versionCode field
            context.packageManager.getPackageInfo(packageName, 0).longVersionCode.toInt()
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            -1
        }

    }

    /**
     * Return the application's signature.
     *
     * @param packageName The name of the package.
     * @return the application's signature
     */
    @SuppressLint("PackageManagerGetSignatures")
    fun getAppSignatures(context: Context, packageName: String = context.packageName): List<Signature> {
        if (packageName.trim().isEmpty()) return emptyList()
        return try {
            val signingInfo = context.packageManager
                .getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                .signingInfo ?: return emptyList()
            legacySignatures(
                signingInfo.hasMultipleSigners(),
                signingInfo.apkContentsSigners,
                signingInfo.signingCertificateHistory
            )
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun getAppSignaturesHash(context: Context, packageName: String, algorithm: String): String {
        if (packageName.trim().isEmpty()) return ""

        return try {
            val outputStream = ByteArrayOutputStream()
            getAppSignatures(context, packageName).forEach { outputStream.write(it.toByteArray()) }
            val hash = HashHelpers.hashTemplate(outputStream.toByteArray(), algorithm)

            BytesHelper.byteArrayToString(hash)
        } catch (e: IOException) {
            ""
        }
    }

    /**
     * Return the application's signature for SHA1 value.
     *
     * @param packageName The name of the package.
     * @return the application's signature for SHA1 value
     */
    fun getAppSignaturesSHA1(context: Context, packageName: String = context.packageName): String {
        return getAppSignaturesHash(context, packageName, "SHA1")
    }

    /**
     * Return the application's signature for SHA256 value.
     *
     * @param packageName The name of the package.
     * @return the application's signature for SHA256 value
     */
    fun getAppSignaturesSHA256(context: Context, packageName: String = context.packageName): String {
        return getAppSignaturesHash(context, packageName, "SHA256")
    }

    /**
     * Return the application's signature for MD5 value.
     *
     * @param packageName The name of the package.
     * @return the application's signature for MD5 value
     */
    fun getAppSignaturesMD5(context: Context, packageName: String = context.packageName): String {
        return getAppSignaturesHash(context, packageName, "MD5")
    }

    /**
     * Reboot device
     *
     * @param ctx Context
     */
    @SuppressLint("MissingPermission")
    fun reboot(ctx: Context) {
        val pm = ctx.getSystemService(Context.POWER_SERVICE) as PowerManager?
        pm?.reboot(null)
    }

    /**
     * Shutdown device
     *
     * @param ctx Context
     */
    fun shutdown(ctx: Context) {
        ctx.startActivity(IntentHelper.getShutdownIntent())
    }

    /**
     * Tell if a service is currently running
     *
     * @param context      Context
     * @param serviceClass Service class
     * @return true if the service is running
     */
    @Deprecated(message = "As of {@link android.os.Build.VERSION_CODES#O}, this method\n" +
            "is no longer available to third party applications.  For backwards compatibility,\n" +
            "it will still return the caller's own services.")
    fun isServiceRunning(context: Context, serviceClass: Class<*>): Boolean {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
    }

    /**
     * Kill background process
     *
     * Needs KILL_BACKGROUND_PROCESSES permission
     *
     * @param context Android context
     * @param pack    App package to kill
     * @return RESULT.OK or RESULT.NOT_FOUND
     */
    @SuppressLint("MissingPermission")
    fun killApp(context: Context, pack: String): RESULT {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val processes = am.runningAppProcesses
        for (info in processes) {
            if (DEBUG) {
                LOG.trace("$pack vs ${info.processName}")
            }
            if (info.processName == pack) {
                LOG.info("Killing {}", info.processName)
                am.killBackgroundProcesses(info.processName)
                return RESULT.OK
            }
        }
        return RESULT.NOT_FOUND
    }

    /**
     * Get an activity info of a launchable activity from app's name
     *
     * @param context Android context
     * @param appName Application's name
     * @return Activity info or null if not found
     */
    fun appNameToLaunchAbleActivityInfo(context: Context, appName: String): ActivityInfo? {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = pm.queryIntentActivities(intent, 0)
        for (info in resolveInfos) {
            if (info != null && info.loadLabel(pm) == appName) {
                return info.activityInfo
            }
        }
        return null
    }

    /**
     * Helper to send a broadcast when app can be system.
     *
     * Main goal is to suppress a warning in logcat
     *
     * @param context Android context
     * @param intent  Intent to broadcast
     */
    @SuppressLint("MissingPermission")
    fun sendBroadcast(context: Context, intent: Intent) {
        if (isSharingSystemUid(context)) {
            // Permissions android.permission.INTERACT_ACROSS_USERS shall be hold by app
            context.sendBroadcastAsUser(intent, android.os.Process.myUserHandle())
        } else {
            context.sendBroadcast(intent)
        }
    }

    /**
     * Helper to send a broadcast when app can be system.
     *
     *
     * Main goal is to suppress a warning in logcat
     *
     * @param context Android context
     * @param intent  Intent to broadcast
     */
    @SuppressLint("MissingPermission")
    fun sendBroadcast(context: Context, intent: Intent, permission: String?) {
        if (isSharingSystemUid(context)) {
            // Permissions android.permission.INTERACT_ACROSS_USERS shall be hold by app
            context.sendBroadcastAsUser(intent, android.os.Process.myUserHandle(), permission)
        } else {
            context.sendBroadcast(intent, permission)
        }
    }
}

/**
 * Selects the certificates the deprecated `GET_SIGNATURES` flag returned, so that hashes stay
 * the same: all signers for a multi-signer APK, otherwise the oldest certificate of the
 * rotation lineage (the current one when the key was never rotated).
 *
 * @param history signing certificate history, oldest first
 */
internal fun legacySignatures(
    hasMultipleSigners: Boolean,
    contentsSigners: Array<Signature>?,
    history: Array<Signature>?
): List<Signature> = if (hasMultipleSigners) {
    contentsSigners?.toList().orEmpty()
} else {
    listOfNotNull(history?.firstOrNull())
}
