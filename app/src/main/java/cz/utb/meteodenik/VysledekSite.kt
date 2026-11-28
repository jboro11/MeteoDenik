package cz.utb.meteodenik

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

enum class DuvodSelhani {
    BEZ_PRIPOJENI,
    SERVER_NEODPOVIDA,
    CHYBA_POZADAVKU,
    CHYBA_SERVERU,
    NEPLATNA_ODPOVED,
    CHYBA_SITE,
    NEZNAMA_CHYBA
}

sealed interface VysledekSite<out T> {
    data class Uspech<T>(val data: T) : VysledekSite<T>
    data class Selhani(val duvod: DuvodSelhani) : VysledekSite<Nothing>
}

suspend fun <T> bezpecneVolani(akce: suspend () -> T): VysledekSite<T> = try {
    VysledekSite.Uspech(akce())
} catch (e: CancellationException) {
    throw e
} catch (_: UnknownHostException) {
    VysledekSite.Selhani(DuvodSelhani.BEZ_PRIPOJENI)
} catch (_: SocketTimeoutException) {
    VysledekSite.Selhani(DuvodSelhani.SERVER_NEODPOVIDA)
} catch (e: HttpException) {
    val duvod = when (e.code()) {
        in 400..499 -> DuvodSelhani.CHYBA_POZADAVKU
        in 500..599 -> DuvodSelhani.CHYBA_SERVERU
        else -> DuvodSelhani.CHYBA_SITE
    }
    VysledekSite.Selhani(duvod)
} catch (_: SerializationException) {
    VysledekSite.Selhani(DuvodSelhani.NEPLATNA_ODPOVED)
} catch (_: IOException) {
    VysledekSite.Selhani(DuvodSelhani.CHYBA_SITE)
} catch (_: Exception) {
    VysledekSite.Selhani(DuvodSelhani.NEZNAMA_CHYBA)
}

fun DuvodSelhani.textProUzivatele(): Int = when (this) {
    DuvodSelhani.BEZ_PRIPOJENI -> R.string.error_no_connection
    DuvodSelhani.SERVER_NEODPOVIDA -> R.string.error_timeout
    DuvodSelhani.CHYBA_POZADAVKU -> R.string.error_bad_request
    DuvodSelhani.CHYBA_SERVERU -> R.string.error_server
    DuvodSelhani.NEPLATNA_ODPOVED -> R.string.error_invalid_response
    DuvodSelhani.CHYBA_SITE -> R.string.error_network
    DuvodSelhani.NEZNAMA_CHYBA -> R.string.error_unknown
}
