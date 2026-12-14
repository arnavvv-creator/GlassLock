package dev.pranav.applock

import android.app.Application
import android.content.Context
import android.os.Build
import android.util.Log
import dev.pranav.applock.core.utils.LogUtils
import dev.pranav.applock.data.repository.AppLockRepository
import dev.pranav.applock.ui.theme.GlassAccent
import dev.pranav.applock.ui.theme.GlassStyle
import dev.pranav.applock.ui.theme.ThemeState
import org.lsposed.hiddenapibypass.HiddenApiBypass
import rikka.sui.Sui
import kotlin.concurrent.thread

class AppLockApplication : Application() {

    lateinit var appLockRepository: AppLockRepository
        private set

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        initializeHiddenApiBypass()
    }

    override fun onCreate() {
        super.onCreate()
        initializeComponents()

        LogUtils.initialize(this)
        LogUtils.setLoggingEnabled(appLockRepository.isLoggingEnabled())
        // Purge logs older than 3 days on every app start (run in background to avoid ANR)
        thread(start = true, name = "LogPurge") {
            LogUtils.purgeOldLogs()
        }
    }

    private fun initializeHiddenApiBypass() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                HiddenApiBypass.addHiddenApiExemptions("L")
                Log.d(TAG, "Hidden API bypass initialized successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to initialize hidden API bypass", e)
            }
        }
    }

    private fun initializeComponents() {
        try {
            appLockRepository = AppLockRepository(this)
            ThemeState.currentStyle = GlassStyle.fromKey(appLockRepository.getUiStyle())
            ThemeState.currentAccent = GlassAccent.fromKey(appLockRepository.getThemeAccent())
            ThemeState.isAmoled = appLockRepository.isAmoledMode()
            initializeSui()
            Log.d(TAG, "Application components initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize application components", e)
        }
    }

    private fun initializeSui() {
        try {
            Sui.init(packageName)
            Log.d(TAG, "Sui initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Sui", e)
        }
    }

    companion object {
        private const val TAG = "AppLockApplication"
    }
}
