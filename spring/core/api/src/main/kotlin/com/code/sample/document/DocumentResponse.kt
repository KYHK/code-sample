package com.code.sample.document

import com.code.sample.domain.document.Document
import com.code.sample.domain.util.LongSerializer
import com.fasterxml.jackson.databind.annotation.JsonSerialize

data class DocumentResponse(
    @get:JsonSerialize(using = LongSerializer::class)
    val id: Long,
    val title: String,
) {
    constructor(document: Document) : this(
        id = document.id,
        title = document.title,
    )
}
