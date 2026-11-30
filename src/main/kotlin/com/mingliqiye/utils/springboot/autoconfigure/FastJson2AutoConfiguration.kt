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
 * CurrentFile FastJson2AutoConfiguration.kt
 * LastUpdate 2026-11-30 23:55:47
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure

import com.mingliqiye.utils.json.api.FastJson2JsonApi
import com.mingliqiye.utils.json.api.JSONA
import com.mingliqiye.utils.json.api.base.JsonApi
import com.mingliqiye.utils.json.converters.base.registerToFastJson2
import com.mingliqiye.utils.logger.MingLiLoggerFactory
import com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderCustomizer
import com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderImpl
import jakarta.annotation.PostConstruct
import org.springframework.beans.factory.ObjectProvider
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean

@AutoConfiguration
@ConditionalOnClass(
    name = ["com.alibaba.fastjson2.JSON"],
)
open class FastJson2AutoConfiguration {
    companion object {
        val log = MingLiLoggerFactory.getLogger<FastJson2AutoConfiguration>()
    }

    @PostConstruct
    open fun gsonBuilderCustomizer(builders: ObjectProvider<JsonBuilderCustomizer>) {
        val customizers = builders.toList()
        val impl = JsonBuilderImpl()
        log.info("found ${customizers.size} JsonBuilderCustomizer")
        customizers.forEach {
            it.customize(impl)
        }
        impl.converters.forEach { converter ->
            converter.registerToFastJson2()
        }
    }

    @Bean("jsonApi")
    @ConditionalOnMissingBean(JsonApi::class)
    open fun jsonApi(): JsonApi =
        FastJson2JsonApi().also {
            JSONA.setJsonApi(it)
            log.info("JSONA use ${it.javaClass}")
        }
}
