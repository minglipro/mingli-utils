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
 * CurrentFile MingliDocumentJsonConvertersAutoConfiguration.kt
 * LastUpdate 2026-11-30 22:55:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure

import com.mingliqiye.utils.json.converters.DateTimeJsonConverter
import com.mingliqiye.utils.json.converters.NetworkEndpointJsonConverter
import com.mingliqiye.utils.json.converters.UUIDJsonConverter
import com.mingliqiye.utils.springboot.autoconfigure.builder.MingliDocumentJsonBuilder
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean

/**
 * mingli-document 适配器使用的默认 JSON 构建器。
 *
 * 默认追加 UUID、DateTime、NetworkEndpoint 三种转换器；业务方可以注册自己的
 * [MingliDocumentJsonBuilder] Bean 继续追加转换器。
 *
 * @see MingliDocumentJsonApiAutoConfiguration
 */
@AutoConfiguration
@ConditionalOnClass(name = ["com.mingliqiye.document.format.json.JsonMapper"])
open class MingliDocumentJsonConvertersAutoConfiguration {

	/**
	 * 创建预置默认转换器的 mingli-document JSON 构建器。
	 *
	 * @return JSON 构建定制器
	 */
	@Bean("mingliUtilsMingliDocumentJsonBuilder")
	@ConditionalOnMissingBean(MingliDocumentJsonBuilder::class)
	open fun mingliDocumentJsonBuilder(): MingliDocumentJsonBuilder = MingliDocumentJsonBuilder { builder ->
		builder.addJsonConverters(
			UUIDJsonConverter(),
			DateTimeJsonConverter(),
			NetworkEndpointJsonConverter(),
		)
	}
}
