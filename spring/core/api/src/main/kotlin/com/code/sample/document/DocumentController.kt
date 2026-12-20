package com.code.sample.document

import com.code.sample.application.document.DocumentService
import com.code.sample.http.response.ResponseDto
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/documents")
class DocumentController(
    private val documentService: DocumentService,
) {
    @GetMapping("/{documentId}")
    fun getDocument(
        request: HttpServletRequest,
        @PathVariable documentId: Long,
    ): ResponseDto<DocumentResponse> {
        val document = documentService.read(documentId = documentId)
        return ResponseDto.ofData(request, DocumentResponse(document))
    }

    @PatchMapping("/{documentId}")
    fun updateDocumentTitle(
        request: HttpServletRequest,
        @PathVariable documentId: Long,
        @Valid @RequestBody updateDocumentTitleRequest: UpdateDocumentTitleRequest,
    ): ResponseDto<DocumentResponse> {
        val document = documentService.updateTitle(
            documentId = documentId,
            title = updateDocumentTitleRequest.title,
        )
        return ResponseDto.ofData(request, DocumentResponse(document))
    }
}
