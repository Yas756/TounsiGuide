package com.tounsiguide.mobile

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.tounsiguide.mobile.data.AppContainer
import com.tounsiguide.mobile.data.DefaultAppContainer

/** One DataStore file for the whole app ("user_preferences.preferences_pb"). */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

/**
 * Created by Android before any screen. It owns the AppContainer, so every ViewModel uses the same
 * repositories (declared in AndroidManifest.xml with android:name).
 */
class TounsiGuideApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(dataStore)
    }
}
