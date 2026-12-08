package cz.utb.meteodenik

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import cz.utb.meteodenik.ui.mesta.HistorieSekce
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

@Serializable private data object Prehled
@Serializable private data class Detail(val id: Int)

@AndroidEntryPoint
class MainActivity : SledovanaAktivita() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val model: MestaViewModel = hiltViewModel()
            val stav by model.stav.collectAsStateWithLifecycle()
            val navigace = rememberNavController()
            MeteoTheme {
                Scaffold { insets ->
                    NavHost(navigace, startDestination = Prehled, modifier = Modifier.padding(insets)) {
                        composable<Prehled> {
                            MestaScreen(
                                this@MainActivity,
                                stav.mesta,
                                stav.rozepsane,
                                stav.duplicita,
                                stav.nacita,
                                stav.chyba,
                                model::zmenaVstupu,
                                model::pridat,
                                model::odebrat,
                                model::obnovit,
                                detail = { id -> navigace.navigate(Detail(id)) { launchSingleTop = true } },
                                dalsiObsah = { HistorieSekce() }
                            )
                        }
                        composable<Detail> { zaznam ->
                            val id = zaznam.toRoute<Detail>().id
                            val mesto = stav.mesta.firstOrNull { it.id == id }
                            if (mesto == null) Text(stringResource(R.string.empty))
                            else DetailMesta(mesto, { navigace.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
