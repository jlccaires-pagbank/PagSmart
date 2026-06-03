package com.jlccaires.pagsmart.unit

import com.jlccaires.pagsmart.data.model.Machine
import com.jlccaires.pagsmart.data.model.MachinesResponse
import com.jlccaires.pagsmart.data.repository.PagSmartRepository
import com.jlccaires.pagsmart.ui.machines.MachinesUiState
import com.jlccaires.pagsmart.ui.machines.MachinesViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class MachinesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: PagSmartRepository

    private val testMachines = listOf(
        Machine(id = "1", name = "Machine 1", price = 24.90, image = "", features = listOf("F1"), installments = 12, installmentPrice = 2.08, taxRate = "1,99%"),
        Machine(id = "2", name = "Machine 2", price = 249.90, image = "", features = listOf("F2"), installments = 12, installmentPrice = 20.83, taxRate = "1,39%")
    )

    @Before
    fun setup() {
        repository = mockk()
    }

    @Test
    fun `loadMachines success updates state to Success`() = runTest {
        coEvery { repository.getMachines() } returns Response.success(
            MachinesResponse(success = true, data = testMachines)
        )

        val viewModel = MachinesViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is MachinesUiState.Success)
        assertEquals(2, (state as MachinesUiState.Success).machines.size)
        assertEquals("Machine 1", state.machines[0].name)
    }

    @Test
    fun `loadMachines failure returns Error state`() = runTest {
        coEvery { repository.getMachines() } returns Response.success(
            MachinesResponse(success = false, data = emptyList())
        )

        val viewModel = MachinesViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is MachinesUiState.Error)
    }

    @Test
    fun `loadMachines exception falls back to mock data`() = runTest {
        coEvery { repository.getMachines() } throws RuntimeException("Network error")

        val viewModel = MachinesViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is MachinesUiState.Success)
        assertEquals(4, (state as MachinesUiState.Success).machines.size)
    }
}
