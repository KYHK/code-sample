package com.code.sample.document

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class UpdateDocumentTitleRequest(
    @field:NotBlank
    @field:Size(max = 255)
    val title: String,
)
