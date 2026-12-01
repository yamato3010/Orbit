package com.yamato3010.vrchattools.ui

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.net.toUri
import com.yamato3010.vrchattools.BuildConfig
import com.yamato3010.vrchattools.data.AppUpdate
import com.yamato3010.vrchattools.data.AppUpdateException
import com.yamato3010.vrchattools.data.AppUpdatePreferences
import com.yamato3010.vrchattools.data.AppUpdates
import java.io.File
import kotlinx.coroutines.CancellationException

@Stable
internal class AppUpdateState(context: Context) {
    val preferences = AppUpdatePreferences(context)
    private val installed = AppUpdates.installedPackage(context)
    val versionName: String = installed.versionName.orEmpty()
    private val versionCode = PackageInfoCompat.getLongVersionCode(installed)
    var update by mutableStateOf<AppUpdate?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var showPrompt by mutableStateOf(false)
    private var apk: File? = null

    suspend fun check(automatic: Boolean = false) {
        if (busy || BuildConfig.DEBUG) return
        if (automatic && !preferences.automaticChecks) return
        busy = true
        message = "更新を確認中…"
        try {
            apk = null
            update = null
            update = AppUpdates.check(versionCode)
            message = update?.let { "バージョン ${it.versionName} をインストールできます。" }
                ?: "最新版を使用しています。"
            showPrompt = automatic && update?.let { preferences.shouldNotify(it.versionCode) } == true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            message = (failure as? AppUpdateException)?.message ?: "更新を確認できませんでした。"
        } finally {
            busy = false
        }
    }

    fun skipVersion() {
        update?.let { preferences.skipVersion(it.versionCode) }
        showPrompt = false
    }

    suspend fun install(context: Context) {
        val available = update ?: return
        if (busy) return
        busy = true
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !AppUpdates.canInstall(context)) {
                context.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    "package:${context.packageName}".toUri()))
                message = "Orbitからのインストールを許可し、戻ってもう一度インストールを押してください。"
                return
            }
            val downloaded = apk?.takeIf { it.isFile } ?: run {
                message = "バージョン ${available.versionName} をダウンロード中…"
                AppUpdates.download(context.applicationContext, available).also { apk = it }
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", downloaded)
            context.startActivity(Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
            message = "Androidの画面でインストールを確認してください。"
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            message = (failure as? AppUpdateException)?.message
                ?: "更新を準備できませんでした。もう一度お試しください。"
        } finally {
            busy = false
        }
    }
}

@Composable
internal fun rememberAppUpdateState(): AppUpdateState {
    val context = LocalContext.current
    return remember(context) { AppUpdateState(context) }
}
