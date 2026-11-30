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
 * CurrentFile MingliDocumentJsonArrayReader.kt
 * LastUpdate 2026-11-30 22:55:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.json.reader

import com.mingliqiye.document.core.NullNode
import com.mingliqiye.document.core.Node
import com.mingliqiye.utils.json.reader.base.BaseJsonArrayReader
import com.mingliqiye.utils.json.reader.base.BaseJsonObjectReader
import java.math.BigDecimal
import java.math.BigInteger

/**
 * 基于 mingli-document 数组节点的 JSON 数组读取器。
 *
 * @param node 数组节点；非数组节点时通过 [isArray] 返回 `false`
 */
class MingliDocumentJsonArrayReader(
	node: Node,
) : MingliDocumentJsonReader(node),
	BaseJsonArrayReader {

	override val isArray: Boolean
		get() = node.isArray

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

	override fun getIndexObject(key: Int): BaseJsonObjectReader =
		MingliDocumentJsonObjectReader(element(key))

	override fun getIndexArray(key: Int): BaseJsonArrayReader =
		MingliDocumentJsonArrayReader(element(key))

	override fun getIndexString(key: Int): String = requireString(element(key))

	override fun getIndexBoolean(key: Int): Boolean = requireBoolean(element(key))

	override fun getIndexByte(key: Int): Byte = requireNumber(element(key)).toByte()

	override fun getIndexShort(key: Int): Short = requireNumber(element(key)).toShort()

	override fun getIndexInt(key: Int): Int = requireNumber(element(key)).toInt()

	override fun getIndexLong(key: Int): Long = requireNumber(element(key)).toLong()

	override fun getIndexFloat(key: Int): Float = requireNumber(element(key)).toFloat()

	override fun getIndexDouble(key: Int): Double = requireNumber(element(key)).toDouble()

	override fun getIndexBigInteger(key: Int): BigInteger = requireNumber(element(key)).toBigInteger()

	override fun getIndexBigDecimal(key: Int): BigDecimal = requireNumber(element(key)).toBigDecimal()

	private fun element(index: Int): Node {
		val arrayNode = node.asArrayOrNull() ?: return NullNode.INSTANCE
		return if (index in 0 until arrayNode.size) arrayNode[index] else NullNode.INSTANCE
	}
}
