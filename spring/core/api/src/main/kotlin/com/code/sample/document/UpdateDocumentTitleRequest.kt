package com.code.sample.document

data class UpdateDocumentTitleRequest(
    val title: String,
) {
    init {
        require(title.any { !it.isWhitespace() && it != '\uFEFF' }) { "Title must not be blank" }
        require(title.codePointCount(0, title.length) <= 255) { "Title must be at most 255 characters" }
        require('\u0000' !in title) { "Title must not contain a null character" }
    }
}
