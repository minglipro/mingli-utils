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
 * CurrentFile JsonAutoConfiguration.kt
 * LastUpdate 2026-11-30 23:00:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure

import com.mingliqiye.utils.json.converters.DateTimeJsonConverter
import com.mingliqiye.utils.json.converters.NetworkEndpointJsonConverter
import com.mingliqiye.utils.json.converters.UUIDJsonConverter
import com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderCustomizer
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.context.annotation.Bean

/**
 * 本工具库默认 JSON 转换器的自动配置。
 *
 * 向容器注册统一的 [JsonBuilderCustomizer] Bean，预置 UUID、DateTime、
 * NetworkEndpoint 三种 JSON 转换器；Jackson 2 / Jackson 3 / Gson / Fastjson2 /
 * mingli-document 的自动配置都会收集并应用它。
 */
@AutoConfiguration
open class JsonAutoConfiguration {

	/**
	 * 创建预置默认 JSON 转换器的统一构建定制器。
	 *
	 * @return 追加了 UUID、DateTime、NetworkEndpoint 转换器的定制器
	 */
	@Bean("mingliUtilsJsonBuilder")
	fun jsonBuilder(): JsonBuilderCustomizer = JsonBuilderCustomizer {
		it.apply {
			addJsonConverters(
				UUIDJsonConverter(),
				DateTimeJsonConverter(),
				NetworkEndpointJsonConverter(),
			)
		}
	}
}
