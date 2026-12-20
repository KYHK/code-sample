package com.code.sample.domain.util

import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort

data class PagingRequest(
    val page: Long = 1,
    val limit: Long = 10,
    val orders: List<String> = emptyList(),
) {

    fun toPageable(): Pageable {
        require(page in 1..Int.MAX_VALUE.toLong()) { "Page must be between 1 and ${Int.MAX_VALUE}" }
        require(limit in 1..Int.MAX_VALUE.toLong()) { "Limit must be between 1 and ${Int.MAX_VALUE}" }
        val sorter = if (orders.isNotEmpty()) {
            Sort.by(orders.map { order ->
                val (property, direction) = order.split(",", limit = 2)
                Sort.Order(Sort.Direction.valueOf(direction.uppercase()), property)
            })
        } else {
            Sort.unsorted()
        }
        return PageRequest.of((page - 1).toInt(), limit.toInt(), sorter)
    }
}
