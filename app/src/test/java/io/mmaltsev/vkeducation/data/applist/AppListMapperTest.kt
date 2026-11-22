package io.mmaltsev.vkeducation.data.applist

import io.mmaltsev.vkeducation.domain.applist.AppListItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AppListMapperTest {

    private lateinit var mapper: AppListMapper

    @Before
    fun setUp() {
        mapper = AppListMapper()
    }

    private fun dto(
        id: String = "id-1",
        name: String = "QuickNote",
        category: String = "Производительность",
        description: String = "Лёгкое приложение для заметок",
        icon: String? = "https://example.com/icon.png",
    ) = AppListItemDto(
        id = id,
        name = name,
        category = category,
        description = description,
        icon = icon,
    )

    private fun item(
        id: String = "id-1",
        name: String = "QuickNote",
        category: String = "Производительность",
        description: String = "Лёгкое приложение для заметок",
        iconUrl: String? = "https://example.com/icon.png",
    ) = AppListItem(
        id = id,
        name = name,
        description = description,
        category = category,
        iconUrl = iconUrl,
    )

    // ---------- DTO -> Domain ----------

    @Test
    fun toDomain_mapsAllFields() {
        val result = mapper.toDomain(dto())

        assertEquals("id-1", result.id)
        assertEquals("QuickNote", result.name)
        assertEquals("Производительность", result.category)
        assertEquals("Лёгкое приложение для заметок", result.description)
        assertEquals("https://example.com/icon.png", result.iconUrl)
    }

    @Test
    fun toDomain_nullIcon_givesNullIconUrl() {
        val result = mapper.toDomain(dto(icon = null))

        assertNull(result.iconUrl)
    }

    @Test
    fun toDomain_emptyOptionalFields_stayEmpty() {
        val result = mapper.toDomain(dto(category = "", description = ""))

        assertEquals("", result.category)
        assertEquals("", result.description)
    }

    @Test
    fun toDomain_keepsRussianTextUnchanged() {
        val result = mapper.toDomain(dto(name = "Календарь луны", category = "Здоровье и фитнес"))

        assertEquals("Календарь луны", result.name)
        assertEquals("Здоровье и фитнес", result.category)
    }

    @Test
    fun toDomain_listOfDtos_preservesOrderAndSize() {
        val dtos = listOf(dto(id = "1"), dto(id = "2"), dto(id = "3"))

        val result = dtos.map(mapper::toDomain)

        assertEquals(3, result.size)
        assertEquals(listOf("1", "2", "3"), result.map { it.id })
    }

    // ---------- Domain -> DTO ----------

    @Test
    fun toDto_mapsAllFields() {
        val result = mapper.toDto(item())

        assertEquals("id-1", result.id)
        assertEquals("QuickNote", result.name)
        assertEquals("Производительность", result.category)
        assertEquals("Лёгкое приложение для заметок", result.description)
        assertEquals("https://example.com/icon.png", result.icon)
    }

    @Test
    fun toDto_iconUrlGoesToIconField() {
        val result = mapper.toDto(item(iconUrl = "https://example.com/other.png"))

        assertEquals("https://example.com/other.png", result.icon)
    }

    @Test
    fun toDto_nullIconUrl_givesNullIcon() {
        val result = mapper.toDto(item(iconUrl = null))

        assertNull(result.icon)
    }

    @Test
    fun toDto_listOfItems_preservesOrderAndSize() {
        val items = listOf(item(id = "a"), item(id = "b"), item(id = "c"), item(id = "d"))

        val result = items.map(mapper::toDto)

        assertEquals(4, result.size)
        assertEquals(listOf("a", "b", "c", "d"), result.map { it.id })
    }

    // ---------- Туда и обратно ----------

    @Test
    fun roundTrip_dtoToDomainToDto_returnsEqualDto() {
        val original = dto(id = "x", name = "FitRiver", icon = null)

        val result = mapper.toDto(mapper.toDomain(original))

        assertEquals(original, result)
    }

    @Test
    fun roundTrip_domainToDtoToDomain_returnsEqualItem() {
        val original = item(id = "y", name = "TinyChef")

        val result = mapper.toDomain(mapper.toDto(original))

        assertEquals(original, result)
    }
}