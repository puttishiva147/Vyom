package com.shiva.vyom.data

import android.content.Context
import android.content.Intent

/** Discovers every app that Android exposes as launchable, including TV/Leanback apps. */
object AppRepository {
    fun load(ctx: Context): List<Shortcut> {
        val pm = ctx.packageManager
        val found = LinkedHashMap<String, Shortcut>()
        val launchCategories = listOf(Intent.CATEGORY_LAUNCHER, Intent.CATEGORY_LEANBACK_LAUNCHER)
        launchCategories.forEach { category ->
            val intent = Intent(Intent.ACTION_MAIN).addCategory(category)
            pm.queryIntentActivities(intent, 0).forEach { info ->
                val activity = info.activityInfo ?: return@forEach
                val pkg = activity.packageName
                if (pkg != ctx.packageName && !found.containsKey(pkg)) {
                    val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: pkg
                    found[pkg] = Shortcut("app:$pkg", label, pkg = pkg)
                }
            }
        }
        // A few launchers publish a package launch intent but omit one of the category
        // declarations above. Include those when Android's package visibility permits it.
        @Suppress("DEPRECATION")
        pm.getInstalledApplications(0).forEach { app ->
            val pkg = app.packageName
            if (pkg != ctx.packageName && !found.containsKey(pkg)) {
                val launch = pm.getLaunchIntentForPackage(pkg)
                if (launch != null) {
                    val label = runCatching { pm.getApplicationLabel(app).toString().trim() }.getOrNull().orEmpty().ifEmpty { pkg }
                    found[pkg] = Shortcut("app:$pkg", label, pkg = pkg)
                }
            }
        }
        return found.values.sortedBy { it.label.lowercase() }
    }
}
