package moe.shizuku.manager.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import moe.shizuku.manager.ShizukuSettings
import moe.shizuku.manager.service.WatchdogService
import moe.shizuku.manager.utils.EnvironmentUtils
import moe.shizuku.manager.utils.UserHandleCompat

class BootCompleteReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        // Android Automotive commonly uses a headless system user (0) and a
        // foreground secondary user for the IVI session. Upstream only starts
        // from user 0, whose ADB key/preferences cannot be paired from the UI.
        // Run from the currently visible user and suppress duplicate starts
        // from headless/background users.
        val userId = UserHandleCompat.myUserId()
        val isAutomotive = EnvironmentUtils.isAutomotive()
        val isAutomotiveForegroundUser = EnvironmentUtils.isAutomotiveForegroundUser(context)
        if (isAutomotive && !isAutomotiveForegroundUser) return
        if (userId > 0 && !isAutomotiveForegroundUser) return

        ShizukuReceiverStarter.start(
            context,
            forceStart = userId > 0 && isAutomotiveForegroundUser
        )
        if(ShizukuSettings.getWatchdog()) WatchdogService.start(context)
    }
}
