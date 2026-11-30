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
 * CurrentFile MingliDocumentJsonConverter.kt
 * LastUpdate 2026-11-30 22:55:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.json.converters.base

import com.mingliqiye.document.core.DocumentTypeReference
import com.mingliqiye.document.core.Node
import com.mingliqiye.document.serialization.DeserializationContext
import com.mingliqiye.document.serialization.DocumentBaseConverter
import com.mingliqiye.document.serialization.DocumentBaseDeserializer
import com.mingliqiye.document.serialization.DocumentBaseSerializer
import com.mingliqiye.document.serialization.DocumentProperty
import com.mingliqiye.document.serialization.SerializationContext
import com.mingliqiye.utils.json.reader.MingliDocumentJsonReader
import com.mingliqiye.utils.json.witer.MingliDocumentJsonWriter

/**
 * 把 mingli-utils 的 [BaseJsonConverter] 适配为 mingli-document 的
 * [DocumentBaseConverter]。
 *
 * 字段上下文中的注解通过 [DocumentProperty.getAnnotation] 提供给转换器。
 *
 * @param converter mingli-utils 转换器
 * @param T 转换类型
 */
class MingliDocumentJsonConverter<T>(
	private val converter: BaseJsonConverter<T>,
) : DocumentBaseConverter<T> {

	private val serializer: DocumentBaseSerializer<T> = MingliDocumentJsonSerializer(converter)
	private val deserializer: DocumentBaseDeserializer<T> = MingliDocumentJsonDeserializer(converter)

	override fun getType(): DocumentTypeReference<T> = serializer.getType()

	override fun serialize(value: T, context: SerializationContext): Node =
		serializer.serialize(value, context)

	override fun deserialize(node: Node, context: DeserializationContext): T? =
		deserializer.deserialize(node, context)
}

/**
 * 基于 [BaseJsonConverter] 的 mingli-document 序列化器。
 *
 * @param converter mingli-utils 转换器
 * @param T 转换类型
 */
class MingliDocumentJsonSerializer<T>(
	private val converter: BaseJsonConverter<T>,
) : DocumentBaseSerializer<T> {

	override fun getType(): DocumentTypeReference<T> = DocumentTypeReference.of<T>(converter.getType().type)

	override fun serialize(value: T, context: SerializationContext): Node {
		val writer = MingliDocumentJsonWriter()
		converter.convert(value, writer, DocumentAnnotationGetter(context.property))
		return writer.getNode()
	}
}

/**
 * 基于 [BaseJsonConverter] 的 mingli-document 反序列化器。
 *
 * @param converter mingli-utils 转换器
 * @param T 转换类型
 */
class MingliDocumentJsonDeserializer<T>(
	private val converter: BaseJsonConverter<T>,
) : DocumentBaseDeserializer<T> {

	override fun getType(): DocumentTypeReference<T> = DocumentTypeReference.of<T>(converter.getType().type)

	override fun deserialize(node: Node, context: DeserializationContext): T? =
		converter.deConvert(MingliDocumentJsonReader(node), DocumentAnnotationGetter(context.property))
}

/**
 * 将 mingli-utils [BaseJsonConverter] 转为 mingli-document [DocumentBaseConverter]。
 *
 * @param T 转换类型
 * @return 文档转换器
 */
fun <T> BaseJsonConverter<T>.toDocumentConverter(): DocumentBaseConverter<T> = MingliDocumentJsonConverter(this)

/**
 * 基于 [DocumentProperty] 的注解获取器。
 */
private class DocumentAnnotationGetter(
	private val property: DocumentProperty?,
) : AnnotationGetter {

	override fun <T : Annotation> getAnnotation(clazz: Class<T>): T? = property?.getAnnotation(clazz)
}
