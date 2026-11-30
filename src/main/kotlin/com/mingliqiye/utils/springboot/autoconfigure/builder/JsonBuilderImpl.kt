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
 * CurrentFile JsonBuilderImpl.kt
 * LastUpdate 2026-11-30 23:00:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure.builder

import com.mingliqiye.utils.json.converters.base.BaseJsonConverter

/**
 * [JsonBuilder] 的默认实现，以列表收集 [BaseJsonConverter]。
 */
open class JsonBuilderImpl : JsonBuilder() {

	private val data = mutableListOf<BaseJsonConverter<*>>()

	override fun addJsonConverter(jsonConverter: BaseJsonConverter<*>): JsonBuilderImpl {
		data.add(jsonConverter)
		return this
	}

	override fun addJsonConverters(vararg jsonConverters: BaseJsonConverter<*>): JsonBuilderImpl {
		data.addAll(jsonConverters)
		return this
	}

	/**
	 * 获取已收集的全部 JSON 转换器。
	 *
	 * @return 转换器列表快照
	 */
	fun getData(): List<BaseJsonConverter<*>> = data.toList()
}
