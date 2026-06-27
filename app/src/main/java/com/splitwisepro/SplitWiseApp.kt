package com.splitwisepro

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.splitwisepro.ads.AdManager
import com.splitwisepro.worker.RecurringExpenseWorker
import com.splitwisepro.worker.SyncWorker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class SplitWiseApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var adManager: AdManager

    override fun onCreate() {
        super.onCreate()
        adManager.initialize()
        RecurringExpenseWorker.schedule(this)
        SyncWorker.schedule(this)
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()
}
