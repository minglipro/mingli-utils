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
 * CurrentFile MingliDocumentJsonObjectWriter.kt
 * LastUpdate 2026-11-30 22:55:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.json.witer

import com.mingliqiye.document.core.BooleanNode
import com.mingliqiye.document.core.Node
import com.mingliqiye.document.core.NullNode
import com.mingliqiye.document.core.NumberNode
import com.mingliqiye.document.core.ObjectNode
import com.mingliqiye.document.core.StringNode
import com.mingliqiye.utils.json.witer.base.BaseJsonArrayWriter
import com.mingliqiye.utils.json.witer.base.BaseJsonObjectWriter
import java.math.BigDecimal
import java.util.LinkedHashMap

/**
 * 基于 mingli-document 对象节点模型的 JSON 对象写入器。
 *
 * @see MingliDocumentJsonWriter
 */
class MingliDocumentJsonObjectWriter : BaseJsonObjectWriter {

	private val fields = LinkedHashMap<String, Node>()

	/**
	 * 构建不可变对象节点。
	 *
	 * @return 对象节点
	 */
	fun build(): ObjectNode = ObjectNode.from(fields)

	override fun addNull(name: String): BaseJsonObjectWriter {
		fields[name] = NullNode.INSTANCE
		return this
	}

	override fun addString(name: String, value: String): BaseJsonObjectWriter {
		fields[name] = StringNode.of(value)
		return this
	}

	override fun addNumber(name: String, value: Number): BaseJsonObjectWriter {
		fields[name] = NumberNode.of(BigDecimal(value.toString()))
		return this
	}

	override fun addBoolean(name: String, value: Boolean): BaseJsonObjectWriter {
		fields[name] = BooleanNode.of(value)
		return this
	}

	override fun addObject(
		name: String,
		valueCaller: (BaseJsonObjectWriter) -> Unit,
	): BaseJsonObjectWriter {
		val writer = MingliDocumentJsonObjectWriter()
		valueCaller(writer)
		fields[name] = writer.build()
		return this
	}

	override fun addArray(
		name: String,
		valueCaller: (BaseJsonArrayWriter) -> Unit,
	): BaseJsonObjectWriter {
		val writer = MingliDocumentJsonArrayWriter()
		valueCaller(writer)
		fields[name] = writer.build()
		return this
	}
}
