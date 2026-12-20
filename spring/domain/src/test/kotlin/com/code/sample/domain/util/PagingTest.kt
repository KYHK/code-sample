package com.code.sample.domain.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort

class PagingTest {
    @Test
    fun `rounds total pages up without losing integer precision`() {
        assertEquals(3, PageMeta(1, 10, 21, 2).totalPages)
        assertEquals(2, PageMeta(10, 10, 20, 2).totalPages)
        assertEquals(0, PageMeta(0, 10, 0, 1).totalPages)
        assertEquals(922337203685477581, PageMeta(10, 10, Long.MAX_VALUE, 1).totalPages)
    }

    @Test
    fun `converts one based paging requests to Spring page numbers`() {
        val pageable = PagingRequest(page = 2, limit = 10, orders = listOf("title,ASC", "id,DESC")).toPageable()

        assertEquals(1, pageable.pageNumber)
        assertEquals(10, pageable.offset)
        assertEquals(10, pageable.pageSize)
        assertEquals(Sort.by(Sort.Order.asc("title"), Sort.Order.desc("id")), pageable.sort)
        assertThrows(IllegalArgumentException::class.java) { PagingRequest(page = 0).toPageable() }
        assertThrows(IllegalArgumentException::class.java) { PagingRequest(limit = 0).toPageable() }
    }

    @Test
    fun `keeps the same public page numbering for requests and Spring pages`() {
        val request = PagingRequest(page = 2, limit = 10)
        val items = listOf("document")
        val expected = Paging(items = items, pageMeta = PageMeta(1, 10, 21, 2))

        assertEquals(expected, Paging(items = items, request = request, totalItems = 21))
        assertEquals(expected, Paging(PageImpl(items, PageRequest.of(1, 10), 21)))
    }
}
