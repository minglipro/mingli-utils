/*
 * Copyright 2026 mingliqiye
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * ProjectName mingli-utils
 * ModuleName mingli-utils.main
 * CurrentFile Jackson2AutoConfiguration.kt
 * LastUpdate 2026-11-30 23:56:25
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure

import com.fasterxml.jackson.databind.ObjectMapper
import com.mingliqiye.utils.json.api.JSONA
import com.mingliqiye.utils.json.api.JacksonJsonApi
import com.mingliqiye.utils.json.api.base.JsonApi
import com.mingliqiye.utils.json.converters.base.getJacksonModule
import com.mingliqiye.utils.logger.MingLiLoggerFactory
import com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderCustomizer
import com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderImpl
import org.springframework.beans.factory.ObjectProvider
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.AutoConfigureAfter
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer
import org.springframework.context.annotation.Bean

@AutoConfiguration
@ConditionalOnClass(
    name = ["com.fasterxml.jackson.databind.ObjectMapper", "org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration"],
)
@AutoConfigureAfter(name = ["org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration"])
open class Jackson2AutoConfiguration {
    companion object {
        val log = MingLiLoggerFactory.getLogger<Jackson2AutoConfiguration>()
    }

    @Bean("jackson2ObjectMapperBuilderCustomizer")
    open fun jackson2ObjectMapperBuilderCustomizer(builders: ObjectProvider<JsonBuilderCustomizer>): Jackson2ObjectMapperBuilderCustomizer {
        val customizers = builders.toList()
        val impl = JsonBuilderImpl()
        log.info("found ${customizers.size} JsonBuilderCustomizer")
        customizers.forEach {
            it.customize(impl)
        }
        return Jackson2ObjectMapperBuilderCustomizer {
            it.modulesToInstall(*impl.converters.map { converter -> converter.getJacksonModule() }.toTypedArray())
        }
    }

    @Bean("jsonApi")
    @ConditionalOnMissingBean(JsonApi::class)
    open fun jsonApi(objectMapper: ObjectMapper): JsonApi =
        JacksonJsonApi(objectMapper).also {
            JSONA.setJsonApi(it)
            log.info("JSONA use ${it.javaClass}")
        }
}
