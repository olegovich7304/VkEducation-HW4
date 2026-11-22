package io.mmaltsev.vkeducation.data.applist

import io.mmaltsev.vkeducation.domain.applist.AppListItem

class AppListMapper {

    fun toDomain(dto: AppListItemDto): AppListItem = AppListItem(
        id = dto.id,
        name = dto.name,
        description = dto.description,
        category = dto.category,
        iconUrl = dto.icon,
    )

    fun toDto(item: AppListItem): AppListItemDto = AppListItemDto(
        id = item.id,
        name = item.name,
        category = item.category,
        description = item.description,
        icon = item.iconUrl,
    )
}