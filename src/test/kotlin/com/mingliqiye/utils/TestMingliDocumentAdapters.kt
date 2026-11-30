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
 * ModuleName mingli-utils.test
 * CurrentFile TestMingliDocumentAdapters.kt
 * LastUpdate 2026-11-30 22:55:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils

import com.mingliqiye.document.core.Node
import com.mingliqiye.document.core.NumberNode
import com.mingliqiye.document.core.ObjectNode
import com.mingliqiye.document.core.StringNode
import com.mingliqiye.document.serialization.DeserializationContext
import com.mingliqiye.document.serialization.DocumentMapperApi
import com.mingliqiye.document.serialization.DocumentProperty
import com.mingliqiye.document.serialization.SerializationContext
import com.mingliqiye.utils.json.api.type.JsonTypeReference
import com.mingliqiye.utils.json.converters.base.AnnotationGetter
import com.mingliqiye.utils.json.converters.base.BaseJsonConverter
import com.mingliqiye.utils.json.converters.base.MingliDocumentJsonDeserializer
import com.mingliqiye.utils.json.converters.base.MingliDocumentJsonSerializer
import com.mingliqiye.utils.json.converters.base.toDocumentConverter
import com.mingliqiye.utils.json.reader.MingliDocumentJsonReader
import com.mingliqiye.utils.json.witer.MingliDocumentJsonWriter
import com.mingliqiye.utils.json.reader.base.BaseJsonReader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * mingli-document 适配的 writer / reader / converter 基础测试。
 */
class TestMingliDocumentAdapters {

	private class TestSerializationContext : SerializationContext {
		override val mapper: DocumentMapperApi
			get() = throw UnsupportedOperationException("not used")
		override val property: DocumentProperty? = null
		override val path: String = "$"
	}

	private class TestDeserializationContext : DeserializationContext {
		override val mapper: DocumentMapperApi
			get() = throw UnsupportedOperationException("not used")
		override val property: DocumentProperty? = null
		override val path: String = "$"
	}

	private class StringConverter : BaseJsonConverter<String> {
		override fun convert(obj: String?, jsonWriter: com.mingliqiye.utils.json.witer.base.BaseJsonWriter, annotationGetter: AnnotationGetter) {
			if (obj == null) {
				jsonWriter.setNull()
			} else {
				jsonWriter.setString(obj)
			}
		}

		override fun deConvert(jsonReader: BaseJsonReader, annotationGetter: AnnotationGetter): String? {
			return if (jsonReader.isNull) null else jsonReader.getString()
		}

		override fun getType(): JsonTypeReference<String> = JsonTypeReference.of<String>()
	}

	/**
	 * 验证 writer 可以构建文档对象树。
	 */
	@Test
	fun testWriterBuildsObjectTree() {
		val writer = MingliDocumentJsonWriter()
		writer.setObject { obj ->
			obj.addString("name", "mingli")
			obj.addNumber("age", 18)
			obj.addBoolean("enabled", true)
			obj.addNull("missing")
			obj.addArray("items") { array ->
				array.addString("a")
				array.addNumber(1)
			}
			obj
		}
		val root = writer.getNode() as ObjectNode
		assertEquals("mingli", root["name"]!!.asString())
		assertEquals(18, root["age"]!!.asNumber().toInt())
		assertTrue(root["enabled"]!!.asBoolean())
		assertTrue(root["missing"]!!.isNull)
		assertEquals(2, root["items"]!!.asArray().size)
	}

	/**
	 * 验证 reader 可以读取文档对象树。
	 */
	@Test
	fun testReaderReadsObjectTree() {
		val root = ObjectNode.of(
			"name" to StringNode.of("mingli"),
			"age" to NumberNode.of(18),
			"enabled" to com.mingliqiye.document.core.BooleanNode.of(true),
			"items" to com.mingliqiye.document.core.ArrayNode.of(
				StringNode.of("a"),
				NumberNode.of(1),
			),
		)
		val reader = MingliDocumentJsonReader(root)
		assertTrue(reader.isObject)
		assertEquals("mingli", reader.getObject().getFieldString("name"))
		assertEquals(18, reader.getObject().getFieldInt("age"))
		assertTrue(reader.getObject().getFieldBoolean("enabled"))
		assertEquals("a", reader.getObject().getFieldArray("items").getIndexString(0))
		assertFalse(reader.isNull)
	}

	/**
	 * 验证 BaseJsonConverter 可以适配为文档转换器。
	 */
	@Test
	fun testConverterSerializationAndDeserialization() {
		val converter = StringConverter().toDocumentConverter()
		val serialized = converter.serialize("mingli", TestSerializationContext())
		assertEquals("mingli", serialized.asString())

		val deserialized = converter.deserialize(StringNode.of("mingli"), TestDeserializationContext())
		assertEquals("mingli", deserialized)

		val serializer = MingliDocumentJsonSerializer(StringConverter())
		assertEquals("x", serializer.serialize("x", TestSerializationContext()).asString())

		val deserializer = MingliDocumentJsonDeserializer(StringConverter())
		assertEquals("x", deserializer.deserialize(StringNode.of("x"), TestDeserializationContext()))
	}
}
