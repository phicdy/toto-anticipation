package com.phicdy.totoanticipation.di

import android.app.Application
import android.content.Context
import android.content.Intent
import com.phicdy.totoanticipation.GameListActivity
import com.phicdy.totoanticipation.TotoAnticipationApplication
import com.phicdy.totoanticipation.feature.totoanticipation.TotoAnticipationActivity
import com.phicdy.totoanticipation.intentprovider.IntentProvider
import com.phicdy.totoanticipation.scheduler.DeadlineAlarm
import com.phicdy.totoanticipation.storage.GameListStorage
import com.phicdy.totoanticipation.storage.SettingStorage
import com.phicdy.totoanticipation.storage.impl.GameListStorageImpl
import com.phicdy.totoanticipation.storage.impl.SettingStorageImpl
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
object AppModule {
    @JvmStatic
    @Provides
    @Singleton
    fun provideApp(application: TotoAnticipationApplication): Application = application

    @JvmStatic
    @Provides
    @Singleton
    fun provideIntentProvider(): IntentProvider = object : IntentProvider {
        override fun gameList(context: Context): Intent = Intent(context, GameListActivity::class.java)
        override fun totoAnticipation(context: Context, totoNum: String): Intent = Intent(context, TotoAnticipationActivity::class.java).apply {
            putExtra(TotoAnticipationActivity.KEY_TOTO_NUM, totoNum)
        }
    }

    @JvmStatic
    @Provides
    @Singleton
    fun provideGameListStorage(application: TotoAnticipationApplication): GameListStorage = GameListStorageImpl(application)

    @JvmStatic
    @Provides
    @Singleton
    fun provideSettingStorage(application: TotoAnticipationApplication): SettingStorage = SettingStorageImpl(application)

    @JvmStatic
    @Provides
    fun provideDeadlineAlarm(application: TotoAnticipationApplication): DeadlineAlarm = DeadlineAlarm(application)
}
