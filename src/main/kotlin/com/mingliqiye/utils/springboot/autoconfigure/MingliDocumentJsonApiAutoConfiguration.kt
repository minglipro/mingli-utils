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
 * CurrentFile MingliDocumentJsonApiAutoConfiguration.kt
 * LastUpdate 2026-11-30 22:55:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure

import com.mingliqiye.document.format.json.JsonMapper
import com.mingliqiye.utils.json.api.MingliDocumentJsonApi
import com.mingliqiye.utils.json.api.base.JsonApi
import com.mingliqiye.utils.json.converters.base.BaseJsonConverter
import com.mingliqiye.utils.json.converters.base.toDocumentConverter
import com.mingliqiye.utils.springboot.autoconfigure.builder.MingliDocumentJsonBuilder
import com.mingliqiye.utils.springboot.autoconfigure.builder.MingliDocumentJsonBuilderImpl
import org.springframework.beans.factory.ObjectProvider
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.AutoConfigureAfter
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean

/**
 * 基于 `mingli-document` 的 [JsonApi] 自动配置。
 *
 * 当类路径存在 `com.mingliqiye.document.format.json.JsonMapper` 时生效，注册
 * [MingliDocumentJsonApi] 作为 [JsonApi] Bean，并把容器中的
 * [BaseJsonConverter] 与 [MingliDocumentJsonBuilder] 收集后注册为 mingli-document 转换器。
 *
 * 该配置排在 Jackson / Gson / Fastjson2 之后，并遵循
 * `@ConditionalOnMissingBean(JsonApi::class)`；因此只有其它 JSON 实现都不存在时才生效。
 *
 * @see MingliDocumentJsonApi
 * @see MingliDocumentJsonConvertersAutoConfiguration
 */
@AutoConfiguration
@AutoConfigureAfter(
	name = [
		"com.mingliqiye.utils.springboot.autoconfigure.JacksonJsonApiAutoConfiguration",
		"com.mingliqiye.utils.springboot.autoconfigure.Jackson3JsonApiAutoConfiguration",
		"com.mingliqiye.utils.springboot.autoconfigure.GsonJsonApiAutoConfiguration",
		"com.mingliqiye.utils.springboot.autoconfigure.FastJson2JsonApiAutoConfiguration",
	],
)
@ConditionalOnClass(name = ["com.mingliqiye.document.format.json.JsonMapper"])
open class MingliDocumentJsonApiAutoConfiguration {

	/**
	 * 创建基于 mingli-document 的 [JsonApi] Bean。
	 *
	 * @param converters 容器中的 mingli-utils 转换器
	 * @param builders mingli-document 构建定制器
	 * @return mingli-document JSON API 实现
	 */
	@Bean("mingliDocumentJsonApi")
	@ConditionalOnMissingBean(JsonApi::class)
	open fun jsonApi(
		converters: ObjectProvider<BaseJsonConverter<*>>,
		builders: ObjectProvider<MingliDocumentJsonBuilder>,
	): JsonApi {
		val builder = MingliDocumentJsonBuilderImpl()
		for (converter in converters.orderedStream().toList()) {
			builder.addJsonConverter(converter)
		}
		for (customizer in builders.orderedStream().toList()) {
			customizer.customize(builder)
		}

		val mapperBuilder = JsonMapper.builder()
		for (converter in builder.getData()) {
			mapperBuilder.addConverter(converter.toDocumentConverter())
		}
		return MingliDocumentJsonApi(mapperBuilder.build())
	}
}
