package com.code.sample.domain.util

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonToken
import com.fasterxml.jackson.databind.BeanProperty
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JavaType
import com.fasterxml.jackson.databind.JsonDeserializer
import com.fasterxml.jackson.databind.deser.ContextualDeserializer

class PageDeserializer(
    private val valueType: JavaType? = null,
) : JsonDeserializer<Paging<*>>(), ContextualDeserializer {
    override fun deserialize(p: JsonParser, ctxt: DeserializationContext): Paging<*> {
        if (!p.isExpectedStartObjectToken) {
            return ctxt.reportInputMismatch(Paging::class.java, "Expected a JSON object for paging")
        }

        val itemsType = ctxt.typeFactory.constructCollectionType(
            List::class.java,
            valueType ?: ctxt.constructType(Any::class.java),
        )
        var items: List<*> = emptyList<Any>()
        var pageMeta = PageMeta()
        while (p.nextToken() == JsonToken.FIELD_NAME) {
            val propertyName = p.currentName
            p.nextToken()
            when (propertyName) {
                "items" -> items = ctxt.readValue(p, itemsType)
                "pageMeta" -> pageMeta = ctxt.readValue(p, PageMeta::class.java)
                else -> p.skipChildren()
            }
        }
        return Paging(items = items, pageMeta = pageMeta)
    }

    override fun createContextual(ctxt: DeserializationContext, property: BeanProperty?): JsonDeserializer<*> {
        val wrapperType = ctxt.contextualType ?: property?.type
        return PageDeserializer(wrapperType?.containedType(0))
    }
}
