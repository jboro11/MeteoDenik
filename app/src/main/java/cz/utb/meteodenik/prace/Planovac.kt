package cz.utb.meteodenik.prace

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object Planovac {
    const val NAZEV_ULOHY = "historie-aktualizace"
    const val ZNACKA = "meteo"

    fun naplanujHistorii(context: Context, mesto: String = "Zlín") {
        val podminky = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val pozadavek = PeriodicWorkRequestBuilder<HistorieWorker>(15, TimeUnit.MINUTES)
            .setConstraints(podminky)
            .addTag(ZNACKA)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .setInputData(workDataOf(HistorieWorker.KLIC_MESTO to mesto))
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            NAZEV_ULOHY,
            ExistingPeriodicWorkPolicy.UPDATE,
            pozadavek
        )
    }
}
