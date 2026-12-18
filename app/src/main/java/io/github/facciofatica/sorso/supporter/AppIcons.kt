package io.github.facciofatica.sorso.supporter

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import io.github.facciofatica.sorso.data.AppIcon

/** The launcher icon is one of three activity aliases; exactly one is enabled. */
object AppIcons {
    fun apply(context: Context, icon: AppIcon) {
        val pm = context.packageManager
        AppIcon.entries.forEach { each ->
            val component = ComponentName(context.packageName, context.packageName + each.alias)
            val state = if (each == icon) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            if (pm.getComponentEnabledSetting(component) != state) {
                pm.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
            }
        }
    }
}
