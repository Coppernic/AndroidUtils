package fr.coppernic.lib.utils.pm

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import fr.coppernic.lib.utils.install.BuildConfig
import fr.coppernic.lib.utils.io.Closeables
import fr.coppernic.lib.utils.io.Disposable
import fr.coppernic.lib.utils.os.AppHelper
import timber.log.Timber
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.atomic.AtomicBoolean

private const val EXTRA_PACKAGE_NAME = "android.content.pm.extra.PACKAGE_NAME"
private const val STATUS_FAILURE = 1

class PackageManagerHelper constructor(private val context: Context) : Disposable {

    private val registered = AtomicBoolean(false)

    var packageObserver = object : PackageObserver {
        override fun onPackageDeleted(packageName: String, returnCode: Int) {
        }

        override fun onPackageInstalled(packageName: String, returnCode: Int) {
        }
    }

    private val broadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action ?: ""
            val returnCode = intent.getIntExtra(EXTRA_LEGACY_STATUS, STATUS_FAILURE)
            val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: ""

            if (BuildConfig.DEBUG) {
                Timber.v("package $packageName, code $returnCode")
                Timber.v("Intent $intent, ${bundleToString(intent.extras)}")
            }

            when (action) {
                BROADCAST_ACTION_INSTALL -> packageObserver.onPackageInstalled(packageName, returnCode)
                BROADCAST_ACTION_UNINSTALL -> packageObserver.onPackageDeleted(packageName, returnCode)
                else -> {
                    Timber.w("Intent received but not handled : $intent, ${bundleToString(intent.extras)}")
                }
            }
        }
    }

    override fun isDisposed(): Boolean {
        return !registered.get()
    }

    override fun dispose() {
        unregister()
    }

    /**
     * Uninstall package
     *
     * @param packageName Name of the package to uninstall
     * @param flags Not used since Android 7, kept for compatibility
     * @throws PackageException
     */
    @Suppress("UNUSED_PARAMETER")
    @Throws(PackageException::class)
    fun uninstallPackage(packageName: String, flags: Int = 0) {
        if (!AppHelper.isPackageInstalled(context, packageName)) {
            packageObserver.onPackageDeleted(packageName, DELETE_SUCCEEDED)
        } else {
            uninstallPackageStage(packageName)
        }
    }

    /**
     * Install an application
     *
     * @param apkFile Path to the apk file
     * @throws IllegalArgumentException
     * @throws PackageException
     */
    @Throws(IllegalArgumentException::class, PackageException::class)
    fun installPackage(apkFile: String) {
        installPackage(File(apkFile))
    }

    /**
     * Install an application
     *
     * @param apkFile File to the apk to install
     * @throws IllegalArgumentException
     * @throws PackageException
     */
    @Throws(IllegalArgumentException::class, PackageException::class)
    fun installPackage(apkFile: File) {
        if (!apkFile.exists()) {
            throw IllegalArgumentException()
        }
        //FIXME use fileProvider on resent Android OS
        val packageURI = Uri.fromFile(apkFile)
        installPackage(packageURI)
    }

    /**
     * Install an application
     *
     * @param packageUri Uri to the apk to install
     * @param flags Not used since Android 7, kept for compatibility
     * @param installerPackageName Not used since Android 7, kept for compatibility
     * @throws PackageException
     */
    @Suppress("UNUSED_PARAMETER")
    @Throws(PackageException::class)
    fun installPackage(packageUri: Uri, flags: Int = INSTALL_REPLACE_EXISTING, installerPackageName: String? = null) {
        doPackageStage(packageUri)
    }

    private fun register() {
        if (!registered.get()) {
            val intentFilter = IntentFilter()
            intentFilter.addAction(BROADCAST_ACTION_INSTALL)
            intentFilter.addAction(BROADCAST_ACTION_UNINSTALL)
            // Status broadcasts come from our own PendingIntent: no other app needs to reach the receiver
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.applicationContext.registerReceiver(broadcastReceiver, intentFilter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                context.applicationContext.registerReceiver(broadcastReceiver, intentFilter)
            }
            registered.set(true)
        }
    }

    private fun unregister() {
        try {
            context.applicationContext.unregisterReceiver(broadcastReceiver)
        } catch (ignore: Exception) {
        } finally {
            registered.set(false)
        }
    }

    /**
     * Below function is copied mostly as-is from
     * https://android.googlesource.com/platform/packages/apps/PackageInstaller/+/06163dec5a23bb3f17f7e6279f6d46e1851b7d16
     */
    private fun doPackageStage(packageURI: Uri) {
        try {
            val inputStream = context.contentResolver.openInputStream(packageURI)
            if (inputStream != null) {
                doPackageStage(inputStream)
            }
        } catch (e: IOException) {
            Timber.d(e, "Failure")
        }
    }

    private fun doPackageStage(inputStream: InputStream) {
        register()

        val pm = context.packageManager
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
        val packageInstaller = pm.packageInstaller
        var session: PackageInstaller.Session? = null
        try {
            val sessionId = packageInstaller.createSession(params)
            val buffer = ByteArray(65536)
            session = packageInstaller.openSession(sessionId)
            val out = session.openWrite("PackageInstaller", 0, -1 /* sizeBytes, unknown */)
            try {
                var c = inputStream.read(buffer)
                while (c != -1) {
                    out.write(buffer, 0, c)
                    c = inputStream.read(buffer)
                }
                session.fsync(out)
            } finally {
                Closeables.closeQuietly(inputStream)
                Closeables.closeQuietly(out)
            }
            val pendingIntent = createStatusPendingIntent(context, BROADCAST_ACTION_INSTALL, sessionId)
            session.commit(pendingIntent.intentSender)
        } catch (e: IOException) {
            Timber.d(e, "Failure")
        } finally {
            Closeables.closeQuietly(session)
        }
    }


    private fun uninstallPackageStage(packageName: String) {
        register()

        val pm = context.packageManager
        val packageInstaller = pm.packageInstaller

        /*
         * The client app used to set this to F-Droid, but we need it to be set to
         * this package's package name to be able to uninstall from here.
         */
        pm.setInstallerPackageName(packageName, context.packageName)
        val pendingIntent = createStatusPendingIntent(context, BROADCAST_ACTION_UNINSTALL, 0)
        packageInstaller.uninstall(packageName, pendingIntent.intentSender)
    }

    private fun hasPrivilegedPermissionsImpl(): Boolean {
        val hasInstallPermission = context.packageManager.checkPermission(Manifest.permission.INSTALL_PACKAGES,
                context.packageName) == PackageManager.PERMISSION_GRANTED
        val hasDeletePermission = context.packageManager.checkPermission(Manifest.permission.DELETE_PACKAGES,
                context.packageName) == PackageManager.PERMISSION_GRANTED

        return hasInstallPermission && hasDeletePermission
    }

    private fun bundleToString(bundle: Bundle?): String {
        val sb = StringBuilder()
        sb.append("Bundle{\n")
        if (bundle != null) {
            for (key in bundle.keySet()) {
                sb.append(key).append(": \"").append(bundle.get(key)).append("\"\n")
            }
        }
        sb.append("}")
        return sb.toString()
    }
}

private enum class State {
    INSTALLING,
    UNINSTALLING,
    IDLE
}

/**
 * PendingIntent that PackageInstaller fires with the result of an install or uninstall.
 *
 * It must be mutable because PackageInstaller adds the status extras to it, and explicit because Android 14
 * refuses mutable PendingIntents with an implicit intent.
 */
internal fun createStatusPendingIntent(context: Context, action: String, requestCode: Int): PendingIntent {
    val intent = Intent(action).setPackage(context.packageName)
    return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE)
}
