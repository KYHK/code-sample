package com.code.sample.handler

import com.code.sample.domain.exception.NotFoundException
import com.code.sample.http.error.ErrorMessage
import com.code.sample.http.response.ResponseDto
import jakarta.servlet.http.HttpServletRequest
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.ErrorResponse
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.resource.NoResourceFoundException

@ControllerAdvice
class SyncExceptionHandler {
    private val log = LoggerFactory.getLogger(SyncExceptionHandler::class.java)

    @ExceptionHandler(NotFoundException::class)
    protected fun handleNotFoundException(
        request: HttpServletRequest,
    ): ResponseEntity<ResponseDto<Any>> {
        return ResponseEntity(
            ResponseDto.error(request, ErrorMessage(HttpStatus.NOT_FOUND, "Not found")),
            HttpStatus.NOT_FOUND,
        )
    }

    @ExceptionHandler(ResponseStatusException::class)
    protected fun handleResponseStatusException(
        ex: ResponseStatusException,
        request: HttpServletRequest,
    ): ResponseEntity<ResponseDto<Any>> {
        val error = ErrorMessage(ex.statusCode.value(), ex.reason ?: "Request failed", null)
        return ResponseEntity(ResponseDto.error(request, error), ex.headers, ex.statusCode)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    protected fun handleMethodArgumentNotValidException(
        ex: MethodArgumentNotValidException,
        request: HttpServletRequest,
    ): ResponseEntity<ResponseDto<Any>> {
        val error = ErrorMessage(
            HttpStatus.BAD_REQUEST,
            data = ex.bindingResult.fieldErrors.map {
                mapOf("field" to it.field, "message" to it.defaultMessage)
            },
        )
        return ResponseEntity(ResponseDto.error(request, error), HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    protected fun handleMethodArgumentTypeMismatchException(
        request: HttpServletRequest,
    ): ResponseEntity<ResponseDto<Any>> {
        return ResponseEntity(
            ResponseDto.error(request, ErrorMessage(HttpStatus.BAD_REQUEST)),
            HttpStatus.BAD_REQUEST,
        )
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    protected fun handleHttpMessageNotReadableException(
        ex: HttpMessageNotReadableException,
        request: HttpServletRequest,
    ): ResponseEntity<ResponseDto<Any>> {
        return ResponseEntity(
            ResponseDto.error(request, ErrorMessage(HttpStatus.BAD_REQUEST, "Invalid request body")),
            HttpStatus.BAD_REQUEST,
        )
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    protected fun handleHttpRequestMethodNotSupportedException(
        ex: HttpRequestMethodNotSupportedException,
        request: HttpServletRequest,
    ): ResponseEntity<ResponseDto<Any>> {
        return ResponseEntity(
            ResponseDto.error(request, ErrorMessage(HttpStatus.METHOD_NOT_ALLOWED)),
            ex.headers,
            HttpStatus.METHOD_NOT_ALLOWED,
        )
    }

    @ExceptionHandler(NoResourceFoundException::class)
    protected fun handleNoResourceFoundException(
        ex: NoResourceFoundException,
        request: HttpServletRequest,
    ): ResponseEntity<ResponseDto<Any>> {
        return ResponseEntity(
            ResponseDto.error(request, ErrorMessage(HttpStatus.NOT_FOUND, "Page not found")),
            HttpStatus.NOT_FOUND,
        )
    }

    @ExceptionHandler(Exception::class)
    protected fun handleServerException(
        ex: Exception,
        request: HttpServletRequest,
    ): ResponseEntity<ResponseDto<Any>> {
        if (ex is ErrorResponse) {
            val error = ErrorMessage(ex.statusCode.value(), ex.body.title ?: "Request failed", null)
            return ResponseEntity(ResponseDto.error(request, error), ex.headers, ex.statusCode)
        }
        log.error("Exception: {}", ex.message, ex)
        return ResponseEntity(
            ResponseDto.error(request, ErrorMessage(HttpStatus.INTERNAL_SERVER_ERROR)),
            HttpStatus.INTERNAL_SERVER_ERROR,
        )
    }
}
