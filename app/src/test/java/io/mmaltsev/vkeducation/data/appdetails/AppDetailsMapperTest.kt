package io.mmaltsev.vkeducation.data.appdetails

import io.mmaltsev.vkeducation.domain.appdetails.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AppDetailsMapperTest {

    private lateinit var mapper: AppDetailsMapper

    @Before
    fun setUp() {
        mapper = AppDetailsMapper()
    }

    private fun dto(
        category: Category = Category.GAME,
        size: Double = 223.7,
        icon: String = "https://example.com/icon.png",
        screenshots: List<String>? = listOf("s1", "s2"),
    ) = AppDetailsDto(
        id = "app-1",
        name = "Гильдия Героев",
        developer = "VK Play",
        category = category,
        ageRating = 12,
        size = size,
        icon = icon,
        screenshots = screenshots,
        description = "Легендарный рейд героев",
    )

    @Test
    fun toDomain_mapsAllFields() {
        val result = mapper.toDomain(dto())

        assertEquals("app-1", result.id)
        assertEquals("Гильдия Героев", result.name)
        assertEquals("VK Play", result.developer)
        assertEquals(Category.GAME, result.category)
        assertEquals(12, result.ageRating)
        assertEquals("Легендарный рейд героев", result.description)
    }

    @Test
    fun toDomain_sizeDoubleIsConvertedToFloat() {
        val result = mapper.toDomain(dto(size = 223.7))

        assertEquals(223.7f, result.size, 0.0001f)
    }

    @Test
    fun toDomain_iconBecomesIconUrl() {
        val result = mapper.toDomain(dto(icon = "https://example.com/new.png"))

        assertEquals("https://example.com/new.png", result.iconUrl)
    }

    @Test
    fun toDomain_screenshotsAreMapped() {
        val result = mapper.toDomain(dto(screenshots = listOf("a", "b", "c")))

        assertEquals(listOf("a", "b", "c"), result.screenshotUrlList)
    }

    @Test
    fun toDomain_nullScreenshots_staysNull() {
        val result = mapper.toDomain(dto(screenshots = null))

        assertNull(result.screenshotUrlList)
    }

    @Test
    fun toDomain_categoryIsPreserved() {
        listOf(Category.APP, Category.GAME, Category.MUSIC, Category.EDUCATION).forEach { category ->
            assertEquals(category, mapper.toDomain(dto(category = category)).category)
        }
    }
}