package cz.utb.meteodenik.data

import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import kotlin.random.Random

class HistorieZdroj @Inject constructor(
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {
    /** Simulace blokujici knihovny treti strany presunuta na Dispatchers.IO. */
    suspend fun tydenniHistorie(nazevMesta: String): List<Double> = withContext(ioDispatcher) {
        Log.d("Historie", "tydenniHistorie($nazevMesta) zacatek: ${Thread.currentThread().name}")
        Thread.sleep(2000)
        if (Random.nextInt(4) == 0) error("Historie není k dispozici")
        val hodnoty = List(7) { Random.nextDouble(-5.0, 28.0) }
        Log.d("Historie", "tydenniHistorie($nazevMesta) konec: ${Thread.currentThread().name}")
        hodnoty
    }
}
