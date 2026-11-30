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
 * CurrentFile MingliDocumentJsonReader.kt
 * LastUpdate 2026-11-30 22:55:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.json.reader

import com.mingliqiye.document.core.Node
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.reader.base.BaseJsonArrayReader
import com.mingliqiye.utils.json.reader.base.BaseJsonObjectReader
import com.mingliqiye.utils.json.reader.base.BaseJsonReader
import java.math.BigDecimal
import java.math.BigInteger

/**
 * 基于 mingli-document `Node` 的 JSON 读取器。
 *
 * 用于把文档树适配到 [BaseJsonReader]，供
 * [com.mingliqiye.utils.json.converters.base.BaseJsonConverter] 的反序列化逻辑使用。
 *
 * @param node 当前文档节点
 */
open class MingliDocumentJsonReader(
	protected val node: Node,
) : BaseJsonReader {

	override val isObject: Boolean
		get() = node.isObject

	override val isArray: Boolean
		get() = node.isArray

	override val isString: Boolean
		get() = node.isString

	override val isNumber: Boolean
		get() = node.isNumber

	override val isBoolean: Boolean
		get() = node.isBoolean

	override val isNull: Boolean
		get() = node.isNull

	override fun getObject(): BaseJsonObjectReader = MingliDocumentJsonObjectReader(node)

	override fun getArray(): BaseJsonArrayReader = MingliDocumentJsonArrayReader(node)

	override fun getString(): String = requireString(node)

	override fun getBoolean(): Boolean = requireBoolean(node)

	override fun getByte(): Byte = requireNumber(node).toByte()

	override fun getShort(): Short = requireNumber(node).toShort()

	override fun getInt(): Int = requireNumber(node).toInt()

	override fun getLong(): Long = requireNumber(node).toLong()

	override fun getFloat(): Float = requireNumber(node).toFloat()

	override fun getDouble(): Double = requireNumber(node).toDouble()

	override fun getBigInteger(): BigInteger = requireNumber(node).toBigInteger()

	override fun getBigDecimal(): BigDecimal = requireNumber(node).toBigDecimal()
}

internal fun requireString(node: Node): String {
	return node.asStringOrNull()
		?: throw JsonParserException("Expected string but was ${node.type.value}")
}

internal fun requireBoolean(node: Node): Boolean {
	return node.asBooleanOrNull()
		?: throw JsonParserException("Expected boolean but was ${node.type.value}")
}

internal fun requireNumber(node: Node): com.mingliqiye.document.core.NumberNode {
	return node.asNumberOrNull()
		?: throw JsonParserException("Expected number but was ${node.type.value}")
}
