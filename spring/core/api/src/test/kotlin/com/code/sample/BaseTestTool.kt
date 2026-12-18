package com.code.sample

import com.code.sample.domain.util.ObjectMapperFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.MockMvc

@IntegrationTest
abstract class BaseTestTool {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var mapper: ObjectMapperFactory
}
