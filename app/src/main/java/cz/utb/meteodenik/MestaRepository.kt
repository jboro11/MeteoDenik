package cz.utb.meteodenik

import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MestoEntity
import cz.utb.meteodenik.data.local.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

interface MestaRepository {
    fun sleduj(): Flow<List<Mesto>>
    suspend fun pridat(nazev: String)
    suspend fun odebrat(id: Int)
    suspend fun obnovit(): DuvodSelhani?
}

class RoomMestaRepository @Inject constructor(
    private val dao: MestoDao,
    private val api: MeteoApi
) : MestaRepository {
    override fun sleduj(): Flow<List<Mesto>> = dao.sledujVse().map { seznam ->
        seznam.map { it.toDomain() }
    }

    override suspend fun pridat(nazev: String) {
        dao.vloz(MestoEntity(nazev = nazev, latitude = null, longitude = null))
    }

    override suspend fun odebrat(id: Int) {
        dao.smaz(id)
    }

    override suspend fun obnovit(): DuvodSelhani? {
        if (dao.pocet() == 0) {
            dao.vlozVse(
                vychoziMesta.map {
                    MestoEntity(
                        nazev = it.nazev,
                        latitude = it.latitude,
                        longitude = it.longitude
                    )
                }
            )
        }
        var prvniChyba: DuvodSelhani? = null
        val aktualizovano = dao.nactiVse().mapNotNull { entity ->
            val lat = entity.latitude ?: return@mapNotNull null
            val lon = entity.longitude ?: return@mapNotNull null
            when (val vysledek = bezpecneVolani { api.predpoved(lat, lon).toDomain() }) {
                is VysledekSite.Uspech -> {
                    val zaznam = vysledek.data
                    entity.copy(
                        teplota = zaznam.teplota,
                        vlhkost = zaznam.vlhkost,
                        vitr = zaznam.vitr,
                        stavPocasi = zaznam.stav.name,
                        casMereni = zaznam.casMereni
                    )
                }
                is VysledekSite.Selhani -> {
                    if (prvniChyba == null) prvniChyba = vysledek.duvod
                    null
                }
            }
        }
        if (aktualizovano.isNotEmpty()) {
            dao.vlozVse(aktualizovano)
        }
        return prvniChyba
    }
}
