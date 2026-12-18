package com.code.sample.http.response

import com.code.sample.domain.util.PageMeta
import com.code.sample.domain.util.Paging
import com.code.sample.http.error.ErrorMessage
import jakarta.servlet.http.HttpServletRequest
import java.time.ZoneId
import java.time.ZonedDateTime

data class ResponseDto<T>(
    val data: T? = null,
    val success: Boolean,
    val errors: List<ErrorMessage> = listOf(),
    val meta: Meta,
) {
    data class Meta(
        val paging: PageMeta? = null,
        val query: Map<*, *>? = null,
        val createdAt: ZonedDateTime = ZonedDateTime.now(ZoneId.of("UTC")),
    ) {
        constructor(request: HttpServletRequest, paging: Paging<*>? = null) : this(
            query = request.parameterMap.let {
                if (it.isEmpty()) {
                    null
                } else {
                    it
                }
            },
            paging = paging?.pageMeta,
        )
    }

    companion object {
        fun of(request: HttpServletRequest): ResponseDto<Unit> =
            ResponseDto(null, true, listOf(), Meta(request))

        fun <T> ofData(request: HttpServletRequest, data: T): ResponseDto<T> =
            ResponseDto(data, true, listOf(), Meta(request))

        fun <T> ofData(request: HttpServletRequest, paging: Paging<T>): ResponseDto<List<T>> =
            ResponseDto(paging.items, true, listOf(), Meta(request, paging))

        fun error(request: HttpServletRequest, error: ErrorMessage): ResponseDto<Any> =
            ResponseDto(null, false, listOf(error), Meta(request))
    }
}
