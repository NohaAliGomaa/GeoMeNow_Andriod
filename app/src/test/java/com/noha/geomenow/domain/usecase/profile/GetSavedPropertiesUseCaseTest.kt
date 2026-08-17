package com.noha.geomenow.domain.usecase.profile

import com.noha.geomenow.testutil.FakeUserRepository
import com.noha.geomenow.testutil.sampleProperty
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetSavedPropertiesUseCaseTest {

    @Test
    fun invoke_mapsSuccessResponse() = runTest {
        val repo = FakeUserRepository().apply {
            savedCatalog = listOf(sampleProperty("p_riverside_apartment", saved = true))
            savedIds = linkedSetOf("p_riverside_apartment")
        }
        val useCase = GetSavedPropertiesUseCase(repo)
        val result = useCase(GetSavedPropertiesParams())
        assertTrue(result is com.noha.geoarlearning.domain.geomenow.result.DataResult.Success)
        val data = (result as com.noha.geoarlearning.domain.geomenow.result.DataResult.Success).data
        assertEquals(1, data.meta.total)
        assertEquals("p_riverside_apartment", data.items.first().id)
    }

    @Test
    fun invoke_mapsEmptyResponse() = runTest {
        val repo = FakeUserRepository().apply { savedMode = FakeUserRepository.Mode.Empty }
        val useCase = GetSavedPropertiesUseCase(repo)
        val result = useCase(GetSavedPropertiesParams())
        val data = (result as com.noha.geoarlearning.domain.geomenow.result.DataResult.Success).data
        assertTrue(data.items.isEmpty())
        assertEquals(0, data.meta.total)
    }

    @Test
    fun invoke_mapsErrorResponse() = runTest {
        val repo = FakeUserRepository().apply { savedMode = FakeUserRepository.Mode.Error }
        val useCase = GetSavedPropertiesUseCase(repo)
        val result = useCase(GetSavedPropertiesParams())
        assertTrue(result is com.noha.geoarlearning.domain.geomenow.result.DataResult.Error)
    }
}
