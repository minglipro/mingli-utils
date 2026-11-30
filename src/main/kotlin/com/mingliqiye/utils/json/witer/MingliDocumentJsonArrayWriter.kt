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
 * CurrentFile MingliDocumentJsonArrayWriter.kt
 * LastUpdate 2026-11-30 22:55:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.json.witer

import com.mingliqiye.document.core.ArrayNode
import com.mingliqiye.document.core.BooleanNode
import com.mingliqiye.document.core.Node
import com.mingliqiye.document.core.NullNode
import com.mingliqiye.document.core.NumberNode
import com.mingliqiye.document.core.StringNode
import com.mingliqiye.utils.json.witer.base.BaseJsonArrayWriter
import com.mingliqiye.utils.json.witer.base.BaseJsonObjectWriter
import java.math.BigDecimal

/**
 * 基于 mingli-document 数组节点模型的 JSON 数组写入器。
 *
 * @see MingliDocumentJsonWriter
 */
class MingliDocumentJsonArrayWriter : BaseJsonArrayWriter {

	private val elements = ArrayList<Node>()

	/**
	 * 构建不可变数组节点。
	 *
	 * @return 数组节点
	 */
	fun build(): ArrayNode = ArrayNode.from(elements)

	override fun addNull(): BaseJsonArrayWriter {
		elements.add(NullNode.INSTANCE)
		return this
	}

	override fun addString(value: String): BaseJsonArrayWriter {
		elements.add(StringNode.of(value))
		return this
	}

	override fun addNumber(value: Number): BaseJsonArrayWriter {
		elements.add(NumberNode.of(BigDecimal(value.toString())))
		return this
	}

	override fun addBoolean(value: Boolean): BaseJsonArrayWriter {
		elements.add(BooleanNode.of(value))
		return this
	}

	override fun addObject(value: (BaseJsonObjectWriter) -> Unit): BaseJsonArrayWriter {
		val writer = MingliDocumentJsonObjectWriter()
		value(writer)
		elements.add(writer.build())
		return this
	}

	override fun addArray(value: (BaseJsonArrayWriter) -> Unit): BaseJsonArrayWriter {
		val writer = MingliDocumentJsonArrayWriter()
		value(writer)
		elements.add(writer.build())
		return this
	}
}
