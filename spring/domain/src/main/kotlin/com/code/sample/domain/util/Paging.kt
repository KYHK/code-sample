package com.code.sample.domain.util

import org.springframework.data.domain.Page

data class Paging<T>(
    val items: List<T>,
    val pageMeta: PageMeta,
) {

    constructor(items: List<T>, request: PagingRequest, totalItems: Long) : this(
        items = items,
        pageMeta = PageMeta(
            itemCount = items.size.toLong(),
            itemsPerPage = request.limit,
            totalItems = totalItems,
            currentPage = request.page,
        ),
    )

    constructor(page: Page<T>) : this(
        items = page.content,
        pageMeta = PageMeta(
            itemCount = page.numberOfElements.toLong(),
            itemsPerPage = page.size.toLong(),
            totalItems = page.totalElements,
            currentPage = page.number.toLong() + 1,
        ),
    )
}
