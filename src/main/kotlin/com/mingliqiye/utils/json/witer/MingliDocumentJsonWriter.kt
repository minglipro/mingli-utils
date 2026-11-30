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
 * CurrentFile MingliDocumentJsonWriter.kt
 * LastUpdate 2026-11-30 22:55:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.json.witer

import com.mingliqiye.document.core.BooleanNode
import com.mingliqiye.document.core.NullNode
import com.mingliqiye.document.core.Node
import com.mingliqiye.document.core.NumberNode
import com.mingliqiye.document.core.StringNode
import com.mingliqiye.utils.json.witer.base.BaseJsonArrayWriter
import com.mingliqiye.utils.json.witer.base.BaseJsonObjectWriter
import com.mingliqiye.utils.json.witer.base.BaseJsonWriter
import java.math.BigDecimal

/**
 * 基于 mingli-document `Node` 的 JSON 写入器。
 *
 * 写入结果保存在 [getNode] 中，适用于把 [com.mingliqiye.utils.json.converters.base.BaseJsonConverter]
 * 的序列化结果转换为文档树。
 *
 * @see com.mingliqiye.utils.json.converters.base.MingliDocumentJsonSerializer
 */
class MingliDocumentJsonWriter : BaseJsonWriter {

	private var node: Node? = null

	/**
	 * 获取写入完成的文档节点。
	 *
	 * 未写入任何值时返回 null 节点。
	 *
	 * @return 文档节点
	 */
	fun getNode(): Node = node ?: NullNode.INSTANCE

	override fun setObject(objCall: (BaseJsonObjectWriter) -> BaseJsonObjectWriter) {
		val writer = MingliDocumentJsonObjectWriter()
		objCall(writer)
		node = writer.build()
	}

	override fun setArray(arrayCall: (BaseJsonArrayWriter) -> BaseJsonArrayWriter) {
		val writer = MingliDocumentJsonArrayWriter()
		arrayCall(writer)
		node = writer.build()
	}

	override fun setString(string: String) {
		node = StringNode.of(string)
	}

	override fun setNumber(number: Number) {
		node = NumberNode.of(BigDecimal(number.toString()))
	}

	override fun setBoolean(boolean: Boolean) {
		node = BooleanNode.of(boolean)
	}

	override fun setNull() {
		node = NullNode.INSTANCE
	}
}
