package io.mmaltsev.vkeducation.data.applist

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

// Фейковый API: возвращает заранее заданные данные или бросает ошибку
private class FakeAppListApi(
    private val response: () -> List<AppListItemDto>,
) : AppListApi {
    var callCount = 0

    override suspend fun getCatalog(): List<AppListItemDto> {
        callCount++
        return response()
    }
}

class AppListRepositoryImplTest {

    private val mapper = AppListMapper()

    private fun dto(id: String, name: String = "App $id", icon: String? = "https://example.com/$id.png") =
        AppListItemDto(
            id = id,
            name = name,
            category = "Категория",
            description = "Описание $id",
            icon = icon,
        )

    @Test
    fun getApps_returnsMappedItems() = runBlocking {
        val api = FakeAppListApi { listOf(dto("1", "QuickNote")) }
        val repository = AppListRepositoryImpl(api, mapper)

        val result = repository.getApps()

        assertEquals(1, result.size)
        assertEquals("1", result[0].id)
        assertEquals("QuickNote", result[0].name)
        assertEquals("Описание 1", result[0].description)
        assertEquals("Категория", result[0].category)
        assertEquals("https://example.com/1.png", result[0].iconUrl)
    }

    @Test
    fun getApps_emptyCatalog_returnsEmptyList() = runBlocking {
        val api = FakeAppListApi { emptyList() }
        val repository = AppListRepositoryImpl(api, mapper)

        val result = repository.getApps()

        assertTrue(result.isEmpty())
    }

    @Test
    fun getApps_preservesServerOrder() = runBlocking {
        val api = FakeAppListApi { listOf(dto("3"), dto("1"), dto("2")) }
        val repository = AppListRepositoryImpl(api, mapper)

        val result = repository.getApps()

        assertEquals(listOf("3", "1", "2"), result.map { it.id })
    }

    @Test
    fun getApps_callsApiExactlyOnce() = runBlocking {
        val api = FakeAppListApi { listOf(dto("1"), dto("2")) }
        val repository = AppListRepositoryImpl(api, mapper)

        repository.getApps()

        assertEquals(1, api.callCount)
    }

    @Test
    fun getApps_nullIcon_staysNull() = runBlocking {
        val api = FakeAppListApi { listOf(dto("1", icon = null)) }
        val repository = AppListRepositoryImpl(api, mapper)

        val result = repository.getApps()

        assertNull(result[0].iconUrl)
    }

    @Test
    fun getApps_apiThrows_propagatesException() {
        val api = FakeAppListApi { throw IOException("No network") }
        val repository = AppListRepositoryImpl(api, mapper)

        val error = assertThrows(IOException::class.java) {
            runBlocking { repository.getApps() }
        }

        assertEquals("No network", error.message)
    }
}