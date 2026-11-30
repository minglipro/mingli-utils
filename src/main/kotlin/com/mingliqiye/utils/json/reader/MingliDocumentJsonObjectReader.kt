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
 * CurrentFile MingliDocumentJsonObjectReader.kt
 * LastUpdate 2026-11-30 22:55:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.json.reader

import com.mingliqiye.document.core.NullNode
import com.mingliqiye.document.core.Node
import com.mingliqiye.document.core.ObjectNode
import com.mingliqiye.utils.json.reader.base.BaseJsonArrayReader
import com.mingliqiye.utils.json.reader.base.BaseJsonObjectReader
import java.math.BigDecimal
import java.math.BigInteger

/**
 * 基于 mingli-document 对象节点的 JSON 对象读取器。
 *
 * @param node 对象节点；非对象节点时通过 [isObject] 返回 `false`
 */
class MingliDocumentJsonObjectReader(
	node: Node,
) : MingliDocumentJsonReader(node),
	BaseJsonObjectReader {

	override val isObject: Boolean
		get() = node.isObject

	override fun getObject() = super<MingliDocumentJsonReader>.getObject()

	override fun getArray() = super<MingliDocumentJsonReader>.getArray()

	override fun getString() = super<MingliDocumentJsonReader>.getString()

	override fun getBoolean() = super<MingliDocumentJsonReader>.getBoolean()

	override fun getByte() = super<MingliDocumentJsonReader>.getByte()

	override fun getShort() = super<MingliDocumentJsonReader>.getShort()

	override fun getInt() = super<MingliDocumentJsonReader>.getInt()

	override fun getLong() = super<MingliDocumentJsonReader>.getLong()

	override fun getFloat() = super<MingliDocumentJsonReader>.getFloat()

	override fun getDouble() = super<MingliDocumentJsonReader>.getDouble()

	override fun getBigInteger() = super<MingliDocumentJsonReader>.getBigInteger()

	override fun getBigDecimal() = super<MingliDocumentJsonReader>.getBigDecimal()

	override fun getFieldObject(key: String): BaseJsonObjectReader =
		MingliDocumentJsonObjectReader(field(key))

	override fun getFieldArray(key: String): BaseJsonArrayReader =
		MingliDocumentJsonArrayReader(field(key))

	override fun getFieldString(key: String): String = requireString(field(key))

	override fun getFieldBoolean(key: String): Boolean = requireBoolean(field(key))

	override fun getFieldByte(key: String): Byte = requireNumber(field(key)).toByte()

	override fun getFieldShort(key: String): Short = requireNumber(field(key)).toShort()

	override fun getFieldInt(key: String): Int = requireNumber(field(key)).toInt()

	override fun getFieldLong(key: String): Long = requireNumber(field(key)).toLong()

	override fun getFieldFloat(key: String): Float = requireNumber(field(key)).toFloat()

	override fun getFieldDouble(key: String): Double = requireNumber(field(key)).toDouble()

	override fun getFieldBigInteger(key: String): BigInteger = requireNumber(field(key)).toBigInteger()

	override fun getFieldBigDecimal(key: String): BigDecimal = requireNumber(field(key)).toBigDecimal()

	private fun field(key: String): Node {
		val objectNode = node.asObjectOrNull() ?: return NullNode.INSTANCE
		return objectNode[key] ?: NullNode.INSTANCE
	}
}
