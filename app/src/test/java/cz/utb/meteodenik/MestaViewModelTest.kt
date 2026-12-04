package cz.utb.meteodenik

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

private class FalesneMestaRepository(
    private val chybaObnovy: DuvodSelhani? = null
) : MestaRepository {
    val data = MutableStateFlow(listOf(Mesto(1, "Zlín", 49.2, 17.6, 12.5)))

    override fun sleduj(): Flow<List<Mesto>> = data

    override suspend fun pridat(nazev: String) {
        data.value = data.value + Mesto(data.value.size + 1, nazev, null, null)
    }

    override suspend fun odebrat(id: Int) {
        data.value = data.value.filterNot { it.id == id }
    }

    override suspend fun obnovit(): DuvodSelhani? = chybaObnovy
}

@OptIn(ExperimentalCoroutinesApi::class)
class MestaViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun nastavMain() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun vratMain() {
        Dispatchers.resetMain()
    }

    @Test
    fun `offline chyba zachova posledni data z databaze`() = runTest(dispatcher) {
        val repo = FalesneMestaRepository(chybaObnovy = DuvodSelhani.BEZ_PRIPOJENI)
        val vm = MestaViewModel(SavedStateHandle(), repo)
        val job = launch { vm.stav.collect() }

        advanceUntilIdle()

        assertEquals(1, vm.stav.value.mesta.size)
        assertEquals("Zlín", vm.stav.value.mesta.first().nazev)
        assertEquals(DuvodSelhani.BEZ_PRIPOJENI, vm.stav.value.chyba)
        job.cancel()
    }
}
