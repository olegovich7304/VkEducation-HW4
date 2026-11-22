package io.mmaltsev.vkeducation.domain.applist

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

// Фейковый репозиторий
private class FakeAppListRepository(
    private val response: () -> List<AppListItem>,
) : AppListRepository {
    var callCount = 0

    override suspend fun getApps(): List<AppListItem> {
        callCount++
        return response()
    }
}

class GetAppListUseCaseTest {

    private fun item(id: String) = AppListItem(
        id = id,
        name = "App $id",
        description = "Описание",
        category = "Категория",
        iconUrl = null,
    )

    @Test
    fun invoke_returnsItemsFromRepository() = runBlocking {
        val items = listOf(item("1"), item("2"))
        val useCase = GetAppListUseCase(FakeAppListRepository { items })

        val result = useCase()

        assertEquals(items, result)
    }

    @Test
    fun invoke_emptyRepository_returnsEmptyList() = runBlocking {
        val useCase = GetAppListUseCase(FakeAppListRepository { emptyList() })

        val result = useCase()

        assertTrue(result.isEmpty())
    }

    @Test
    fun invoke_preservesRepositoryOrder() = runBlocking {
        val useCase = GetAppListUseCase(
            FakeAppListRepository { listOf(item("3"), item("1"), item("2")) }
        )

        val result = useCase()

        assertEquals(listOf("3", "1", "2"), result.map { it.id })
    }

    @Test
    fun invoke_callsRepositoryExactlyOnce() = runBlocking {
        val repository = FakeAppListRepository { listOf(item("1")) }
        val useCase = GetAppListUseCase(repository)

        useCase()

        assertEquals(1, repository.callCount)
    }

    @Test
    fun invoke_calledTwice_callsRepositoryTwice() = runBlocking {
        val repository = FakeAppListRepository { listOf(item("1")) }
        val useCase = GetAppListUseCase(repository)

        useCase()
        useCase()

        assertEquals(2, repository.callCount)
    }

    @Test
    fun invoke_repositoryThrows_propagatesException() {
        val useCase = GetAppListUseCase(
            FakeAppListRepository { throw IllegalStateException("boom") }
        )

        val error = assertThrows(IllegalStateException::class.java) {
            runBlocking { useCase() }
        }

        assertEquals("boom", error.message)
    }
}