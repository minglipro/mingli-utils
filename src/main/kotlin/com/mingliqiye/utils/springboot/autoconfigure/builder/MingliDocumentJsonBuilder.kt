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
 * CurrentFile MingliDocumentJsonBuilder.kt
 * LastUpdate 2026-11-30 22:55:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure.builder

import com.mingliqiye.utils.json.converters.base.BaseJsonConverter

/**
 * mingli-document 的 JSON 构建定制器函数式接口。
 *
 * 实现类注册为 Spring Bean 后，会被
 * [com.mingliqiye.utils.springboot.autoconfigure.MingliDocumentJsonApiAutoConfiguration]
 * 按 `@Order` 顺序收集，用于向 [MingliDocumentJsonBuilderImpl] 追加自定义转换器。
 */
fun interface MingliDocumentJsonBuilder {

	/**
	 * 对给定构建器应用自定义配置。
	 *
	 * @param builder mingli-document 构建器
	 * @return 定制后的构建器
	 */
	fun customize(builder: MingliDocumentJsonBuilderImpl): MingliDocumentJsonBuilderImpl
}

/**
 * mingli-document 的 JSON 构建器。
 *
 * 收集需要注册到 mingli-document `JsonMapper` 的 [BaseJsonConverter]。
 */
open class MingliDocumentJsonBuilderImpl {

	private val data = mutableListOf<BaseJsonConverter<*>>()

	/**
	 * 追加单个转换器。
	 *
	 * @param jsonConverter 待追加的转换器
	 * @return 当前构建器
	 */
	fun addJsonConverter(jsonConverter: BaseJsonConverter<*>): MingliDocumentJsonBuilderImpl {
		data.add(jsonConverter)
		return this
	}

	/**
	 * 批量追加转换器。
	 *
	 * @param jsonConverters 待追加的转换器
	 * @return 当前构建器
	 */
	fun addJsonConverters(vararg jsonConverters: BaseJsonConverter<*>): MingliDocumentJsonBuilderImpl {
		data.addAll(jsonConverters)
		return this
	}

	/**
	 * 获取全部转换器快照。
	 *
	 * @return 转换器列表
	 */
	fun getData(): List<BaseJsonConverter<*>> = data.toList()
}
