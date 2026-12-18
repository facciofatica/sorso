package io.github.facciofatica.sorso.supporter

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import io.github.facciofatica.sorso.data.AppIcon
import io.github.facciofatica.sorso.data.ColorTheme
import io.github.facciofatica.sorso.data.LAUNCHER_ALIASES
import io.github.facciofatica.sorso.data.launcherAlias

/** The launcher icon is one of the activity aliases; exactly one is enabled. */
object AppIcons {
    fun apply(context: Context, icon: AppIcon, colors: ColorTheme) {
        val pm = context.packageManager
        val wanted = launcherAlias(icon, colors)
        // Enable the new one first, so the launcher never sees the app without an entry.
        val order = LAUNCHER_ALIASES.sortedBy { if (it == wanted) 0 else 1 }
        order.forEach { alias ->
            val component = ComponentName(context.packageName, context.packageName + alias)
            val state = if (alias == wanted) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            if (pm.getComponentEnabledSetting(component) != state) {
                pm.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
            }
        }
    }
}
