package com.code.sample.domain.util

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.cfg.CoercionAction
import com.fasterxml.jackson.databind.cfg.CoercionInputShape
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.kotlinModule
import org.springframework.context.annotation.Configuration
import java.time.ZonedDateTime

@Configuration
class ObjectMapperFactory {

    private val javaTimeModule = JavaTimeModule()
        .addSerializer(ZonedDateTime::class.java, ZonedDateTimeSerializer())
        .addDeserializer(ZonedDateTime::class.java, ZonedDateTimeDeserializer())

    final val mapper: ObjectMapper = jacksonObjectMapper().registerModules(
        javaTimeModule,
        PageModule(),
        kotlinModule(),
    ).apply {
        coercionConfigFor(String::class.java)
            .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
            .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
            .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail)
    }

    fun <T> fromJson(json: String, classType: Class<T>): T = mapper.readValue(json, classType)

    fun <T> fromJson(json: String, typeReference: TypeReference<T>): T = mapper.readValue(json, typeReference)

    final inline fun <reified T> fromJson(json: String): T = fromJson(json, object : TypeReference<T>() {})

    fun <T> toJson(value: T): String = mapper.writeValueAsString(value)

    fun <T> toByteArray(value: T): ByteArray = mapper.writeValueAsBytes(value)

    fun <T> fromJsonArray(json: String, classType: Class<T>): List<T> {
        val listType = mapper.typeFactory.constructCollectionType(List::class.java, classType)
        return mapper.readValue(json, listType)
    }
}
