package com.code.sample.domain.util

import com.fasterxml.jackson.databind.module.SimpleModule

class PageModule : SimpleModule() {
    init {
        addDeserializer(Paging::class.java, PageDeserializer())
    }
}
