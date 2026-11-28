package cz.utb.meteodenik

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

interface MestaRepository {
    val mesta: Flow<List<Mesto>>
    suspend fun pridat(nazev: String)
    suspend fun odebrat(id: Int)
    suspend fun obnovit(): DuvodSelhani?
}

class SitovaMestaRepository(
    private val api: MeteoApi = Sit.api
) : MestaRepository {
    override val mesta = MutableStateFlow(vychoziMesta)
    private var dalsiId = 4

    override suspend fun pridat(nazev: String) {
        mesta.update { it + Mesto(dalsiId++, nazev, null, null) }
    }

    override suspend fun odebrat(id: Int) {
        mesta.update { seznam -> seznam.filterNot { it.id == id } }
    }

    override suspend fun obnovit(): DuvodSelhani? {
        var prvniChyba: DuvodSelhani? = null
        val aktualizovano = mesta.value.map { mesto ->
            val lat = mesto.latitude ?: return@map mesto
            val lon = mesto.longitude ?: return@map mesto
            when (val vysledek = bezpecneVolani { api.predpoved(lat, lon).toDomain() }) {
                is VysledekSite.Uspech -> {
                    val zaznam = vysledek.data
                    mesto.copy(
                        teplota = zaznam.teplota,
                        vlhkost = zaznam.vlhkost,
                        vitr = zaznam.vitr,
                        stavPocasi = zaznam.stav,
                        casMereni = zaznam.casMereni
                    )
                }
                is VysledekSite.Selhani -> {
                    if (prvniChyba == null) prvniChyba = vysledek.duvod
                    mesto
                }
            }
        }
        mesta.value = aktualizovano
        return prvniChyba
    }
}
