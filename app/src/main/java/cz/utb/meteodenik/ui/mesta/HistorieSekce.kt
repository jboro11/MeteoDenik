package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import java.util.Locale

@Composable
fun HistorieSekce(
    modifier: Modifier = Modifier,
    viewModel: HistorieViewModel = hiltViewModel()
) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()

    Card(modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.nactiHistorii() },
                enabled = !stav.nacitaSe
            ) {
                Text(stringResource(R.string.history_load))
            }
            if (stav.nacitaSe) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            stav.chyba?.let { zprava ->
                Text(
                    stringResource(R.string.history_error, zprava),
                    color = MaterialTheme.colorScheme.error
                )
            }
            if (stav.hodnoty.isNotEmpty() && !stav.nacitaSe) {
                val radek = stav.hodnoty.joinToString(" · ") {
                    String.format(Locale.getDefault(), "%.1f °C", it)
                }
                Text(radek, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
