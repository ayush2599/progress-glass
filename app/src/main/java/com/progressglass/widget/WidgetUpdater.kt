package com.progressglass.widget

import androidx.glance.appwidget.updateAll
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WidgetUpdater @Inject constructor(@ApplicationContext private val context: android.content.Context) {
    suspend fun update() = ProgressGlanceWidget().updateAll(context)
}
