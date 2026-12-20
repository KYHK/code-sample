package com.code.sample.http.error

import org.springframework.http.HttpStatus

data class ErrorMessage(
    val statusCode: Int,
    val message: String,
    val data: Any?,
) {
    constructor(status: HttpStatus, message: String? = null, data: Any? = null) : this(
        statusCode = status.value(),
        message = message ?: status.reasonPhrase,
        data = data,
    )
}
