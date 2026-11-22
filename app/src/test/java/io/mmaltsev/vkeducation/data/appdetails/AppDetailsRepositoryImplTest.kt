package io.mmaltsev.vkeducation.data.appdetails

import io.mmaltsev.vkeducation.data.appdetails.local.AppDetailsDao
import io.mmaltsev.vkeducation.data.appdetails.local.AppDetailsEntity
import io.mmaltsev.vkeducation.data.appdetails.local.AppDetailsEntityMapper
import io.mmaltsev.vkeducation.domain.appdetails.AppDetails
import io.mmaltsev.vkeducation.domain.appdetails.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

// Фейковый сервер
private class FakeAppApi(
    private val response: () -> AppDetailsDto,
) : AppApi {
    var callCount = 0
    var lastId: String? = null

    override suspend fun getAppDetails(id: String): AppDetailsDto {
        callCount++
        lastId = id
        return response()
    }
}

// Фейковая база: хранит одну запись, при вставке обновляет её (как Room)
private class FakeAppDetailsDao(initial: AppDetailsEntity? = null) : AppDetailsDao {
    private val flow = MutableStateFlow(initial)
    val inserted = mutableListOf<AppDetailsEntity>()

    override fun getAppDetails(id: String): Flow<AppDetailsEntity?> = flow

    override fun insertAppDetails(appDetails: AppDetailsEntity) {
        inserted.add(appDetails)
        flow.value = appDetails
    }
}

class AppDetailsRepositoryImplTest {

    private val dto = AppDetailsDto(
        id = "app-1",
        name = "Гильдия Героев",
        developer = "VK Play",
        category = Category.GAME,
        ageRating = 12,
        size = 223.7,
        icon = "https://example.com/icon.png",
        screenshots = listOf("s1", "s2"),
        description = "Легендарный рейд героев",
    )

    private val cachedEntity = AppDetailsEntity(
        id = "app-1",
        name = "Из кэша",
        developer = "Dev",
        category = Category.APP,
        ageRating = 6,
        size = 10.5f,
        iconUrl = "https://example.com/cached.png",
        screenshots = null,
        description = "Описание из кэша",
    )

    private fun repository(api: AppApi, dao: AppDetailsDao) = AppDetailsRepositoryImpl(
        api,
        dao,
        AppDetailsMapper(),
        AppDetailsEntityMapper(),
    )

    @Test
    fun getAppDetails_cacheEmpty_loadsFromApiAndReturnsDomain() = runBlocking {
        val api = FakeAppApi { dto }
        val repository = repository(api, FakeAppDetailsDao())

        val result = repository.getAppDetails("app-1").first()

        val expected = AppDetails(
            id = "app-1",
            name = "Гильдия Героев",
            developer = "VK Play",
            category = Category.GAME,
            ageRating = 12,
            size = 223.7f,
            iconUrl = "https://example.com/icon.png",
            screenshotUrlList = listOf("s1", "s2"),
            description = "Легендарный рейд героев",
        )
        assertEquals(expected, result)
    }

    @Test
    fun getAppDetails_cacheEmpty_requestsApiWithGivenId() = runBlocking {
        val api = FakeAppApi { dto }
        val repository = repository(api, FakeAppDetailsDao())

        repository.getAppDetails("app-1").first()

        assertEquals("app-1", api.lastId)
        assertEquals(1, api.callCount)
    }

    @Test
    fun getAppDetails_cacheEmpty_savesEntityToDao() = runBlocking {
        val api = FakeAppApi { dto }
        val dao = FakeAppDetailsDao()
        val repository = repository(api, dao)

        repository.getAppDetails("app-1").first()

        assertEquals(1, dao.inserted.size)
        assertEquals("app-1", dao.inserted[0].id)
        assertEquals("Гильдия Героев", dao.inserted[0].name)
    }

    @Test
    fun getAppDetails_cacheHit_doesNotCallApi() = runBlocking {
        val api = FakeAppApi { dto }
        val dao = FakeAppDetailsDao(initial = cachedEntity)
        val repository = repository(api, dao)

        repository.getAppDetails("app-1").first()

        assertEquals(0, api.callCount)
        assertTrue(dao.inserted.isEmpty())
    }

    @Test
    fun getAppDetails_cacheHit_returnsDomainFromEntity() = runBlocking {
        val api = FakeAppApi { dto }
        val repository = repository(api, FakeAppDetailsDao(initial = cachedEntity))

        val result = repository.getAppDetails("app-1").first()

        assertEquals("Из кэша", result.name)
        assertEquals(10.5f, result.size, 0.0001f)
        assertNull(result.screenshotUrlList)
    }

    @Test
    fun getAppDetails_apiThrowsAndCacheEmpty_propagatesException() {
        val api = FakeAppApi { throw IOException("No network") }
        val repository = repository(api, FakeAppDetailsDao())

        val error = assertThrows(IOException::class.java) {
            runBlocking { repository.getAppDetails("app-1").first() }
        }

        assertEquals("No network", error.message)
    }
}