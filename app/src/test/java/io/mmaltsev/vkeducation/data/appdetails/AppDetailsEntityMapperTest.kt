package io.mmaltsev.vkeducation.data.appdetails

import io.mmaltsev.vkeducation.data.appdetails.local.AppDetailsEntity
import io.mmaltsev.vkeducation.data.appdetails.local.AppDetailsEntityMapper
import io.mmaltsev.vkeducation.domain.appdetails.AppDetails
import io.mmaltsev.vkeducation.domain.appdetails.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AppDetailsEntityMapperTest {

    private lateinit var mapper: AppDetailsEntityMapper

    @Before
    fun setUp() {
        mapper = AppDetailsEntityMapper()
    }

    private fun domain(screenshots: List<String>? = listOf("s1", "s2")) = AppDetails(
        id = "app-1",
        name = "Гильдия Героев",
        developer = "VK Play",
        category = Category.GAME,
        ageRating = 12,
        size = 223.7f,
        iconUrl = "https://example.com/icon.png",
        screenshotUrlList = screenshots,
        description = "Легендарный рейд героев",
    )

    private fun entity() = AppDetailsEntity(
        id = "app-2",
        name = "Calmalist",
        developer = "Dev",
        category = Category.APP,
        ageRating = 6,
        size = 10.5f,
        iconUrl = "https://example.com/c.png",
        screenshots = null,
        description = "Списки дел",
    )

    // ---------- Domain -> Entity ----------

    @Test
    fun toEntity_mapsAllFields() {
        val result = mapper.toEntity(domain())

        assertEquals("app-1", result.id)
        assertEquals("Гильдия Героев", result.name)
        assertEquals("VK Play", result.developer)
        assertEquals(Category.GAME, result.category)
        assertEquals(12, result.ageRating)
        assertEquals(223.7f, result.size, 0.0001f)
        assertEquals("https://example.com/icon.png", result.iconUrl)
        assertEquals("Легендарный рейд героев", result.description)
    }

    @Test
    fun toEntity_screenshotsAreNotStored() {
        val result = mapper.toEntity(domain(screenshots = listOf("a", "b")))

        assertNull(result.screenshots)
    }

    @Test
    fun toEntity_lastUpdatedIsSet() {
        val result = mapper.toEntity(domain())

        assertTrue(result.lastUpdated > 0)
    }

    // ---------- Entity -> Domain ----------

    @Test
    fun toDomain_mapsAllFields() {
        val result = mapper.toDomain(entity())

        assertEquals("app-2", result.id)
        assertEquals("Calmalist", result.name)
        assertEquals("Dev", result.developer)
        assertEquals(Category.APP, result.category)
        assertEquals(6, result.ageRating)
        assertEquals(10.5f, result.size, 0.0001f)
        assertEquals("https://example.com/c.png", result.iconUrl)
        assertEquals("Списки дел", result.description)
    }

    @Test
    fun toDomain_screenshotListIsNull() {
        val result = mapper.toDomain(entity())

        assertNull(result.screenshotUrlList)
    }

    // ---------- Туда и обратно ----------

    @Test
    fun roundTrip_domainToEntityToDomain_keepsAllFieldsExceptScreenshots() {
        val original = domain(screenshots = listOf("s1", "s2"))

        val result = mapper.toDomain(mapper.toEntity(original))

        // Скриншоты в базе не хранятся, поэтому после круга они пропадают
        assertEquals(original.copy(screenshotUrlList = null), result)
    }

    @Test
    fun roundTrip_entityToDomainToEntity_keepsAllFields() {
        val original = entity()

        val result = mapper.toEntity(mapper.toDomain(original))

        assertEquals(original.id, result.id)
        assertEquals(original.name, result.name)
        assertEquals(original.developer, result.developer)
        assertEquals(original.category, result.category)
        assertEquals(original.ageRating, result.ageRating)
        assertEquals(original.size, result.size, 0.0001f)
        assertEquals(original.iconUrl, result.iconUrl)
        assertEquals(original.description, result.description)
    }
}