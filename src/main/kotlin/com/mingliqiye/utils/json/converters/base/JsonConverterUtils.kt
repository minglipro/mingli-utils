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
 * CurrentFile JsonConverterUtils.kt
 * LastUpdate 2026-11-30 23:45:58
 * UpdateUser MingLiPro
 */
@file:JvmName("JsonConverterUtils")

package com.mingliqiye.utils.json.converters.base

import com.alibaba.fastjson2.JSON
import com.alibaba.fastjson2.JSONReader
import com.alibaba.fastjson2.JSONWriter
import com.alibaba.fastjson2.reader.ObjectReader
import com.alibaba.fastjson2.reader.ObjectReaderProvider
import com.alibaba.fastjson2.writer.ObjectWriter
import com.alibaba.fastjson2.writer.ObjectWriterProvider
import com.google.gson.*
import com.google.gson.reflect.TypeToken
import com.mingliqiye.document.core.DocumentTypeReference
import com.mingliqiye.document.core.Node
import com.mingliqiye.document.serialization.*
import com.mingliqiye.utils.json.reader.FastJson2JsonReader
import com.mingliqiye.utils.json.reader.GsonJsonReader
import com.mingliqiye.utils.json.reader.MingliDocumentJsonReader
import com.mingliqiye.utils.json.witer.FastJson2JsonWriter
import com.mingliqiye.utils.json.witer.GsonJsonWriter
import com.mingliqiye.utils.json.witer.MingliDocumentJsonWriter
import java.lang.reflect.Type
import java.math.BigDecimal
import java.math.BigInteger
import com.fasterxml.jackson.core.JsonGenerator as JackSon2JsonGenerator
import com.fasterxml.jackson.databind.module.SimpleModule as JackSon2SimpleModule
import com.google.gson.stream.JsonReader as GsonStreamReader
import com.google.gson.stream.JsonWriter as GsonStreamWriter
import tools.jackson.core.JsonGenerator as JackSon3JsonGenerator
import tools.jackson.databind.module.SimpleModule as JackSon3SimpleModule

/**
 * 将转换器包装为 Jackson2 的 SimpleModule，注册对应的序列化器与反序列化器。
 *
 * @return 注册了当前转换器的 Jackson2 模块
 */
fun <T> BaseJsonConverter<T>.getJacksonModule(): JackSon2SimpleModule =
    JackSon2SimpleModule("${getClazz().simpleName}Module")
        .addSerializer(getClazz(), JackJsonSerializer(null, this))
        .addDeserializer(getClazz(), JackJsonDeserializer(null, this))

/**
 * 将转换器包装为 Jackson3 的 SimpleModule，注册对应的序列化器与反序列化器。
 *
 * @return 注册了当前转换器的 Jackson3 模块
 */
fun <T> BaseJsonConverter<T>.getJackson3Module(): JackSon3SimpleModule =
    JackSon3SimpleModule("${getClazz().simpleName}Module")
        .addSerializer(getClazz(), JackJson3Serializer(null, this))
        .addDeserializer(getClazz(), JackJson3Deserializer(null, this))

/**
 * 根据 reified 泛型参数获取指定类型的注解。
 *
 * @param T 注解类型
 * @return 注解实例，不存在时返回null
 */
inline fun <reified T : Annotation> AnnotationGetter.getAnnotation(): T? = getAnnotation(T::class.java)

/**
 * 按数值的实际类型写入 JSON 数字（Jackson3），支持常见数值类型。
 *
 * @param value 待写入的数值
 * @return 当前 JsonGenerator 实例，便于链式调用
 */
fun JackSon3JsonGenerator.writeNumber(value: Number): JackSon3JsonGenerator {
    when (value) {
        is Long -> this.writeNumber(value)
        is Short -> this.writeNumber(value)
        is Byte -> this.writeNumber(value.toShort())
        is Int -> this.writeNumber(value)
        is BigDecimal -> this.writeNumber(value)
        is BigInteger -> this.writeNumber(value)
        is Float -> this.writeNumber(value)
        is Double -> this.writeNumber(value)
    }
    return this
}

/**
 * 按数值的实际类型写入 JSON 数字（Jackson2），支持常见数值类型。
 *
 * @param value 待写入的数值
 * @return 当前 JsonGenerator 实例，便于链式调用
 */
fun JackSon2JsonGenerator.writeNumber(value: Number): JackSon2JsonGenerator {
    when (value) {
        is Long -> this.writeNumber(value)
        is Short -> this.writeNumber(value)
        is Byte -> this.writeNumber(value.toShort())
        is Int -> this.writeNumber(value)
        is BigDecimal -> this.writeNumber(value)
        is BigInteger -> this.writeNumber(value)
        is Float -> this.writeNumber(value)
        is Double -> this.writeNumber(value)
    }
    return this
}

/**
 * 将转换器注册到 Fastjson2 的写出/读取 provider。
 *
 * 注册后，Fastjson2 在遇到转换器目标类型时会分别调用
 * [FastJson2ConverterObjectWriter] 和 [FastJson2ConverterObjectReader]。
 *
 * 注意：Fastjson2 的 [ObjectWriter] 无法获取字段注解，因此与 Gson 适配器一样，
 * `@DateTimeJsonFormat` 等字段级注解不会生效。
 *
 * @param writerProvider Fastjson2 写出 provider
 * @param readerProvider Fastjson2 读取 provider
 */
fun <T> BaseJsonConverter<T>.registerToFastJson2(
    writerProvider: ObjectWriterProvider,
    readerProvider: ObjectReaderProvider,
) {
    writerProvider.register(getClazz(), FastJson2ConverterObjectWriter(this))
    readerProvider.register(getClazz(), FastJson2ConverterObjectReader(this))
}

fun <T> BaseJsonConverter<T>.registerToFastJson2() {
    JSON.register(getClazz(), FastJson2ConverterObjectWriter(this))
    JSON.register(getClazz(), FastJson2ConverterObjectReader(this))
}

/**
 * 将 [BaseJsonConverter] 适配为 Fastjson2 [ObjectWriter]。
 *
 * @param converter 实际转换器
 */
private class FastJson2ConverterObjectWriter<T>(
    private val converter: BaseJsonConverter<T>,
) : ObjectWriter<T> {
    /**
     * Fastjson2 无法提供字段上下文，注解获取器返回 null。
     */
    private val annotationGetter = object : AnnotationGetter {}

    @Suppress("UNCHECKED_CAST")
    override fun write(
        jsonWriter: JSONWriter,
        obj: Any?,
        fieldName: Any?,
        fieldType: Type?,
        features: Long,
    ) {
        converter.convert(obj as T?, FastJson2JsonWriter(jsonWriter), annotationGetter)
    }
}

/**
 * 将 [BaseJsonConverter] 适配为 Fastjson2 [ObjectReader]。
 *
 * @param converter 实际转换器
 */
private class FastJson2ConverterObjectReader<T>(
    private val converter: BaseJsonConverter<T>,
) : ObjectReader<T> {
    /**
     * Fastjson2 无法提供字段上下文，注解获取器返回 null。
     */
    private val annotationGetter = object : AnnotationGetter {}

    override fun readObject(
        jsonReader: JSONReader,
        fieldType: Type?,
        fieldName: Any?,
        features: Long,
    ): T? = converter.deConvert(FastJson2JsonReader(jsonReader.readAny()), annotationGetter)
}

/**
 * 将转换器包装为 Gson 的 [TypeAdapterFactory]。
 *
 * 注册到 [GsonBuilder] 后，目标类型的序列化/反序列化会委托给当前转换器。
 *
 * ### 字段注解限制
 * Gson 的 [TypeAdapter] 无法获取所属字段的注解，因此这里的 [AnnotationGetter]
 * 始终返回 `null`。`@DateTimeJsonFormat`、`@UUIDJsonFormat` 等字段级注解
 * 不会生效；需要注解驱动转换时应使用 Jackson 实现。
 *
 * @return 适配当前转换器目标类型的 Gson 工厂
 */
fun <T> BaseJsonConverter<T>.getGsonTypeAdapterFactory(): TypeAdapterFactory = GsonConverterTypeAdapterFactory(this)

/**
 * 将转换器注册到 [GsonBuilder]。
 *
 * @param builder 目标 Gson 构建器
 * @return 当前构建器，便于链式调用
 */
fun <T> BaseJsonConverter<T>.registerToGson(builder: GsonBuilder): GsonBuilder =
    builder.registerTypeAdapterFactory(getGsonTypeAdapterFactory())

/**
 * 将 [BaseJsonConverter] 适配为 Gson [TypeAdapterFactory]。
 *
 * @param converter 实际转换器
 */
private class GsonConverterTypeAdapterFactory<T>(
    private val converter: BaseJsonConverter<T>,
) : TypeAdapterFactory {
    override fun <R> create(
        gson: Gson,
        type: TypeToken<R>,
    ): TypeAdapter<R>? {
        if (type.rawType != converter.getClazz()) {
            return null
        }
        @Suppress("UNCHECKED_CAST")
        return GsonConverterTypeAdapter(gson, converter) as TypeAdapter<R>
    }
}

/**
 * 将 [BaseJsonConverter] 适配为 Gson [TypeAdapter]。
 *
 * @param gson 当前 Gson 实例，用于读取 JSON 树
 * @param converter 实际转换器
 */
private class GsonConverterTypeAdapter<T>(
    private val gson: Gson,
    private val converter: BaseJsonConverter<T>,
) : TypeAdapter<T>() {
    /**
     * Gson 无法提供字段上下文，因此注解获取器始终返回 null。
     */
    private val annotationGetter = object : AnnotationGetter {}

    override fun write(
        out: GsonStreamWriter,
        value: T?,
    ) {
        converter.convert(value, GsonJsonWriter(out), annotationGetter)
    }

    override fun read(input: GsonStreamReader): T? {
        val element: JsonElement = gson.fromJson(input, JsonElement::class.java) ?: JsonNull.INSTANCE
        return converter.deConvert(GsonJsonReader(element), annotationGetter)
    }
}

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

    override fun serialize(
        value: T,
        context: SerializationContext,
    ): Node = serializer.serialize(value, context)

    override fun deserialize(
        node: Node,
        context: DeserializationContext,
    ): T? = deserializer.deserialize(node, context)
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

    override fun serialize(
        value: T,
        context: SerializationContext,
    ): Node {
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

    override fun deserialize(
        node: Node,
        context: DeserializationContext,
    ): T? = converter.deConvert(MingliDocumentJsonReader(node), DocumentAnnotationGetter(context.property))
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
