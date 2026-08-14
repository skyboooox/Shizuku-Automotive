package moe.shizuku.manager.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import moe.shizuku.manager.BuildConfig
import moe.shizuku.manager.utils.EnvironmentUtils
import moe.shizuku.manager.utils.UserHandleCompat

class ManualStartReceiver : AuthenticatedReceiver() {
    override fun onAuthenticated(context: Context, intent: Intent) {
        val applicationId = BuildConfig.APPLICATION_ID
        if (intent.action != "${applicationId}.START") return

        // An explicit, authenticated start request is also valid from the
        // foreground automotive user, which is normally not user 0.
        val isSecondaryAutomotiveForegroundUser = UserHandleCompat.myUserId() > 0
                && EnvironmentUtils.isAutomotiveForegroundUser(context)
        ShizukuReceiverStarter.start(context, forceStart = isSecondaryAutomotiveForegroundUser)
    }
}
