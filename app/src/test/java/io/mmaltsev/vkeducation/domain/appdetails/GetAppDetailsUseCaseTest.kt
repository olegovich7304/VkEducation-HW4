package io.mmaltsev.vkeducation.domain.appdetails

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

// Фейковый репозиторий: запоминает запрошенные id
private class FakeAppDetailsRepository(
    private val provider: (String) -> Flow<AppDetails>,
) : AppDetailsRepository {
    val requestedIds = mutableListOf<String>()

    override suspend fun getAppDetails(id: String): Flow<AppDetails> {
        requestedIds.add(id)
        return provider(id)
    }
}

class GetAppDetailsUseCaseTest {

    private fun details(id: String, name: String = "App $id") = AppDetails(
        id = id,
        name = name,
        developer = "Dev",
        category = Category.APP,
        ageRating = 6,
        size = 10f,
        iconUrl = "https://example.com/icon.png",
        screenshotUrlList = null,
        description = "Описание",
    )

    @Test
    fun invoke_returnsDetailsFromRepository() = runBlocking {
        val expected = details("1")
        val useCase = GetAppDetailsUseCase(FakeAppDetailsRepository { flowOf(expected) })

        val result = useCase("1").first()

        assertEquals(expected, result)
    }

    @Test
    fun invoke_passesIdToRepository() = runBlocking {
        val repository = FakeAppDetailsRepository { id -> flowOf(details(id)) }
        val useCase = GetAppDetailsUseCase(repository)

        useCase("abc").first()

        assertEquals(listOf("abc"), repository.requestedIds)
    }

    @Test
    fun invoke_emitsAllValuesFromRepositoryFlow() = runBlocking {
        val first = details("1", "Старая версия")
        val second = details("1", "Новая версия")
        val useCase = GetAppDetailsUseCase(FakeAppDetailsRepository { flowOf(first, second) })

        val result = useCase("1").toList()

        assertEquals(listOf(first, second), result)
    }

    @Test
    fun invoke_differentIds_returnDifferentResults() = runBlocking {
        val useCase = GetAppDetailsUseCase(
            FakeAppDetailsRepository { id -> flowOf(details(id, "App $id")) }
        )

        assertEquals("App a", useCase("a").first().name)
        assertEquals("App b", useCase("b").first().name)
    }

    @Test
    fun invoke_repositoryThrows_propagatesException() {
        val useCase = GetAppDetailsUseCase(
            FakeAppDetailsRepository { throw IllegalStateException("repo error") }
        )

        val error = assertThrows(IllegalStateException::class.java) {
            runBlocking { useCase("1") }
        }

        assertEquals("repo error", error.message)
    }

    @Test
    fun invoke_flowThrows_propagatesExceptionOnCollect() {
        val useCase = GetAppDetailsUseCase(
            FakeAppDetailsRepository {
                flow<AppDetails> { throw IllegalStateException("db error") }
            }
        )

        val error = assertThrows(IllegalStateException::class.java) {
            runBlocking { useCase("1").first() }
        }

        assertEquals("db error", error.message)
    }
}