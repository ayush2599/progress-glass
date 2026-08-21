package com.progressglass.widget

import android.content.Context
import com.progressglass.data.local.ProgressDatabase
import com.progressglass.data.local.toDomain
import com.progressglass.domain.model.WidgetState
import dagger.hilt.EntryPoint
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first

/** A Room-only reader used by Glance. Widgets never perform remote work. */
class WidgetStateReader(context: Context) {
    private val database = EntryPointAccessors.fromApplication(context, WidgetDatabaseEntryPoint::class.java).database()
    suspend fun read(): WidgetState? = database.progressDao().observeWidgetState().first()?.let { entity -> entity.toDomain() }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetDatabaseEntryPoint { fun database(): ProgressDatabase }
