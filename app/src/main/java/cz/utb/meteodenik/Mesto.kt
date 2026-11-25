package cz.utb.meteodenik

enum class StavPocasi {
    JASNO,
    POLOJASNO,
    ZATAZENO,
    MLHA,
    DEST,
    SNIH,
    BOURKA,
    NEZNAME;

    companion object {
        fun zKodu(kod: Int?): StavPocasi = when (kod) {
            0 -> JASNO
            1, 2 -> POLOJASNO
            3 -> ZATAZENO
            45, 48 -> MLHA
            51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> DEST
            71, 73, 75, 77, 85, 86 -> SNIH
            95, 96, 99 -> BOURKA
            else -> NEZNAME
        }
    }
}

data class MeteoZaznam(
    val teplota: Double,
    val vlhkost: Int?,
    val vitr: Double?,
    val stav: StavPocasi,
    val casMereni: String?
)

data class Mesto(
    val id: Int,
    val nazev: String,
    val latitude: Double?,
    val longitude: Double?,
    val teplota: Double? = null,
    val vlhkost: Int? = null,
    val vitr: Double? = null,
    val stavPocasi: StavPocasi? = null,
    val casMereni: String? = null
)

val vychoziMesta = listOf(
    Mesto(1, "Zlín", 49.2265, 17.6688),
    Mesto(2, "Brno", 49.1951, 16.6068),
    Mesto(3, "Ostrava", 49.8209, 18.2625)
)
