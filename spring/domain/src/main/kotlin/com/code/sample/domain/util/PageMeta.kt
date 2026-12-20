package com.code.sample.domain.util

data class PageMeta(
    val itemCount: Long = 0,
    val itemsPerPage: Long = 0,
    val totalItems: Long = 0,
    val totalPages: Long = 0,
    val currentPage: Long = 0,
) {
    constructor(
        itemCount: Long,
        itemsPerPage: Long,
        totalItems: Long,
        currentPage: Long,
    ) : this(
        itemCount = itemCount,
        itemsPerPage = itemsPerPage,
        totalItems = totalItems,
        totalPages = if (itemsPerPage > 0) {
            totalItems / itemsPerPage + if (totalItems % itemsPerPage == 0L) 0 else 1
        } else {
            0
        },
        currentPage = currentPage,
    )
}
