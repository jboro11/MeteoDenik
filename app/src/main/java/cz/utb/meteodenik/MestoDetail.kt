package cz.utb.meteodenik

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

fun StavPocasi.textRes(): Int = when (this) {
    StavPocasi.JASNO -> R.string.weather_clear
    StavPocasi.POLOJASNO -> R.string.weather_partly_cloudy
    StavPocasi.ZATAZENO -> R.string.weather_overcast
    StavPocasi.MLHA -> R.string.weather_fog
    StavPocasi.DEST -> R.string.weather_rain
    StavPocasi.SNIH -> R.string.weather_snow
    StavPocasi.BOURKA -> R.string.weather_storm
    StavPocasi.NEZNAME -> R.string.weather_unknown
}

@Composable
fun DetailMesta(mesto: Mesto, zpet: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(mesto.nazev, style = MaterialTheme.typography.headlineMedium)
        val teplotaText = mesto.teplota?.let { stringResource(R.string.temperature, it) }
            ?: stringResource(R.string.missing_temperature)
        Text(
            mesto.stavPocasi?.let {
                stringResource(R.string.city_temperature, teplotaText, stringResource(it.textRes()))
            } ?: teplotaText,
            style = MaterialTheme.typography.titleMedium
        )
        mesto.vlhkost?.let { Text(stringResource(R.string.detail_humidity, it)) }
        mesto.vitr?.let { Text(stringResource(R.string.detail_wind, it)) }
        mesto.casMereni?.let { Text(stringResource(R.string.detail_time, it)) }
        Button(onClick = zpet, modifier = Modifier.padding(top = 8.dp)) {
            Text(stringResource(R.string.back))
        }
    }
}
