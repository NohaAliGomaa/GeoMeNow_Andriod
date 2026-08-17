package com.noha.geomenow.presentation.saved

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.noha.geomenow.domain.usecase.profile.GetSavedPropertiesUseCase
import com.noha.geomenow.testutil.FakeUserRepository
import com.noha.geomenow.testutil.sampleProperty
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class SavedPropertiesViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeUserRepository
    private lateinit var viewModel: SavedPropertiesViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeUserRepository().apply {
            savedCatalog = listOf(
                sampleProperty("p_riverside_apartment", "Riverside Apartment"),
                sampleProperty("p_marina_tower", "Marina Tower Penthouse"),
                sampleProperty("p_modern_townhouse", "Modern Townhouse")
            )
            savedIds = linkedSetOf("p_riverside_apartment", "p_marina_tower")
        }
        val context = ApplicationProvider.getApplicationContext<Context>()
        viewModel = SavedPropertiesViewModel(
            context = context,
            getSavedProperties = GetSavedPropertiesUseCase(repository),
            userRepository = repository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun load_success_exposesPropertiesAndCount() = runTest {
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(2, state.totalCount)
        assertEquals(2, state.properties.size)
        assertTrue(state.properties.all { it.isSaved })
    }

    @Test
    fun load_empty_showsEmptyWithoutError() = runTest {
        repository.savedIds.clear()
        viewModel.load()
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isEmpty)
        assertEquals(0, state.totalCount)
        assertNull(state.errorMessage)
    }

    @Test
    fun load_error_exposesErrorAndClearsList() = runTest {
        repository.savedMode = FakeUserRepository.Mode.Error
        viewModel.load()
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.properties.isEmpty())
        assertEquals("Failed to load saved properties", state.errorMessage)
    }

    @Test
    fun removeProperty_updatesListAndCount() = runTest {
        advanceUntilIdle()
        viewModel.removeProperty("p_riverside_apartment")
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals(1, state.totalCount)
        assertEquals(listOf("p_marina_tower"), state.properties.map { it.id })
        assertFalse(repository.savedIds.contains("p_riverside_apartment"))
    }

    @Test
    fun toggleSaved_duplicateSaveIsIdempotent() = runTest {
        advanceUntilIdle()
        repository.savedIds.add("p_modern_townhouse")
        viewModel.load()
        advanceUntilIdle()
        assertEquals(3, viewModel.uiState.value.totalCount)

        // Saving again keeps a single ID entry.
        repository.saveProperty("p_modern_townhouse")
        assertEquals(1, repository.savedIds.count { it == "p_modern_townhouse" })
    }

    @Test
    fun savedCount_matchesRepositorySourceOfTruth() = runTest {
        advanceUntilIdle()
        assertEquals(repository.savedIds.size, viewModel.uiState.value.totalCount)
        viewModel.removeProperty("p_marina_tower")
        advanceUntilIdle()
        assertEquals(repository.savedIds.size, viewModel.uiState.value.totalCount)
    }
}
