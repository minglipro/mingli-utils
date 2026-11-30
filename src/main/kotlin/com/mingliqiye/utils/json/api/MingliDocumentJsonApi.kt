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
 * CurrentFile MingliDocumentJsonApi.kt
 * LastUpdate 2026-11-30 22:40:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.json.api

import com.mingliqiye.document.core.ArrayNode
import com.mingliqiye.document.core.DocumentTypeReference
import com.mingliqiye.document.core.Node
import com.mingliqiye.document.core.NodeType
import com.mingliqiye.document.core.NullNode
import com.mingliqiye.document.core.ObjectNode
import com.mingliqiye.document.format.json.JsonMapper
import com.mingliqiye.utils.exception.JsonException
import com.mingliqiye.utils.json.api.base.JsonApi
import com.mingliqiye.utils.json.api.type.JsonTypeReference
import com.mingliqiye.utils.json.objects.base.JsonArray
import com.mingliqiye.utils.json.objects.base.JsonBoolean
import com.mingliqiye.utils.json.objects.base.JsonItem
import com.mingliqiye.utils.json.objects.base.JsonNull
import com.mingliqiye.utils.json.objects.base.JsonNumber
import com.mingliqiye.utils.json.objects.base.JsonObject
import com.mingliqiye.utils.json.objects.base.JsonString
import java.util.Base64
import java.util.LinkedHashMap

/**
 * 基于 `mingli-document` [JsonMapper] 的 [JsonApi] 实现。
 *
 * 该实现把 mingli-document 的 JSON 树（`Node`）适配为 mingli-utils 的
 * [JsonItem]，因此可以在不引入 Jackson / Gson / Fastjson2 的情况下使用
 * mingli-utils 的统一 JSON 门面。
 *
 * ### 使用示例
 * ```kotlin
 * val api = MingliDocumentJsonApi()
 * val user = api.parse("""{"name":"mingli"}""", User::class.java)
 * val json = api.format(user)
 * val node = api.parseJsonItem(json)
 * ```
 *
 * @constructor 使用默认 [JsonMapper] 创建实例。
 * @see JsonMapper
 * @see JsonApi
 */
class MingliDocumentJsonApi : JsonApi {

	private val mapper: JsonMapper

	/**
	 * 使用默认 [JsonMapper] 创建实例。
	 */
	constructor() {
		this.mapper = JsonMapper()
	}

	/**
	 * 使用调用方提供的 [JsonMapper] 创建实例。
	 *
	 * @param mapper 已配置的 JSON Mapper
	 */
	constructor(mapper: JsonMapper) {
		this.mapper = mapper
	}

	/**
	 * 获取内部使用的 [JsonMapper]。
	 *
	 * @return 当前 JSON Mapper
	 */
	fun getMapper(): JsonMapper = mapper

	/**
	 * 将 JSON 字符串解析为指定类型。
	 *
	 * @param json JSON 字符串
	 * @param clazz 目标类型
	 * @param T 目标类型泛型
	 * @return 解析结果
	 * @throws JsonException 解析失败时抛出
	 */
	override fun <T> parse(json: String, clazz: Class<T>): T {
		return try {
			mapper.parse(json, clazz)
		} catch (e: Exception) {
			throw JsonException("Failed to parse JSON to ${clazz.simpleName}", e)
		}
	}

	/**
	 * 将 JSON 字符串解析为指定泛型类型。
	 *
	 * @param json JSON 字符串
	 * @param type 目标类型引用
	 * @param T 目标类型泛型
	 * @return 解析结果
	 * @throws JsonException 解析失败时抛出
	 */
	override fun <T> parse(json: String, type: JsonTypeReference<T>): T {
		return try {
			mapper.parse(json, DocumentTypeReference.of<T>(type.type))
		} catch (e: Exception) {
			throw JsonException("Failed to parse JSON to type: $type", e)
		}
	}

	/**
	 * 将 UTF-8 字节数组解析为指定类型。
	 *
	 * @param json JSON 字节数组
	 * @param clazz 目标类型
	 * @param T 目标类型泛型
	 * @return 解析结果
	 */
	override fun <T> parse(json: ByteArray, clazz: Class<T>): T {
		return parse(String(json, Charsets.UTF_8), clazz)
	}

	/**
	 * 将 UTF-8 字节数组解析为指定泛型类型。
	 *
	 * @param json JSON 字节数组
	 * @param type 目标类型引用
	 * @param T 目标类型泛型
	 * @return 解析结果
	 */
	override fun <T> parse(json: ByteArray, type: JsonTypeReference<T>): T {
		return parse(String(json, Charsets.UTF_8), type)
	}

	/**
	 * 将对象格式化为 JSON 字符串。
	 *
	 * @param obj 待格式化对象
	 * @return JSON 字符串
	 * @throws JsonException 格式化失败时抛出
	 */
	override fun format(obj: Any): String {
		return try {
			mapper.format(obj)
		} catch (e: Exception) {
			throw JsonException("Failed to format object to JSON string", e)
		}
	}

	/**
	 * 将对象格式化为带缩进的 JSON 字符串。
	 *
	 * @param obj 待格式化对象
	 * @return 美化后的 JSON 字符串
	 * @throws JsonException 格式化失败时抛出
	 */
	override fun formatPretty(obj: Any): String {
		return try {
			mapper.formatPretty(obj)
		} catch (e: Exception) {
			throw JsonException("Failed to format object to pretty JSON string", e)
		}
	}

	/**
	 * 判断字符串是否为合法 JSON。
	 *
	 * @param json 待验证字符串
	 * @return 合法时返回 `true`
	 */
	override fun isValidJson(json: String): Boolean {
		return try {
			mapper.readTree(json)
			true
		} catch (_: Exception) {
			false
		}
	}

	/**
	 * 合并多个 JSON 对象字符串。
	 *
	 * 只合并顶层对象字段，后出现的同名字段覆盖先出现的字段。
	 *
	 * @param jsons JSON 字符串
	 * @return 合并后的 JSON 字符串
	 */
	override fun merge(vararg jsons: String): String {
		val result = LinkedHashMap<String, Node>()
		for (json in jsons) {
			try {
				val node = mapper.readTree(json)
				if (node is ObjectNode) {
					result.putAll(node.asMap())
				}
			} catch (_: Exception) {
				// 与其它 JsonApi 实现保持一致：跳过非法输入。
			}
		}
		return try {
			mapper.format(ObjectNode.from(result))
		} catch (e: Exception) {
			throw JsonException("Failed to merge JSON strings", e)
		}
	}

	/**
	 * 读取点号路径上的节点值。
	 *
	 * 支持对象字段与数组下标，例如 `user.name`、`items.0.id`。
	 *
	 * @param json JSON 字符串
	 * @param path 节点路径
	 * @return 节点文本表示；不存在时返回 `null`
	 */
	override fun getNodeValue(json: String, path: String): String? {
		return try {
			var current: Node = mapper.readTree(json)
			if (path.isEmpty()) {
				return null
			}
			for (segment in path.split('.')) {
				current = when (current) {
					is ObjectNode -> current[segment] ?: return null
					is ArrayNode -> current[segment.toIntOrNull() ?: return null] ?: return null
					else -> return null
				}
			}
			when {
				current.isNull -> null
				current.isString -> current.asString()
				current.isNumber -> current.asNumber().raw
				current.isBoolean -> current.asBoolean().toString()
				else -> mapper.format(current)
			}
		} catch (e: Exception) {
			throw JsonException("Failed to get node value", e)
		}
	}

	/**
	 * 更新点号路径上的节点值。
	 *
	 * 只更新已存在的路径；路径不存在时原样返回输入 JSON。
	 *
	 * @param json 原始 JSON 字符串
	 * @param path 节点路径
	 * @param newValue 新值
	 * @return 更新后的 JSON 字符串
	 */
	override fun updateNodeValue(json: String, path: String, newValue: Any): String {
		return try {
			val root = mapper.readTree(json)
			val segments = path.split('.').filter { it.isNotEmpty() }
			if (segments.isEmpty()) {
				return json
			}
			val updated = replaceNode(root, segments, 0, mapper.toNode(newValue)) ?: return json
			mapper.format(updated)
		} catch (e: Exception) {
			throw JsonException("Failed to update node value", e)
		}
	}

	/**
	 * 将源对象转换为目标类型。
	 *
	 * @param source 源对象，支持 JSON 字符串、[Node]、[JsonItem] 或普通对象
	 * @param destinationClass 目标类型
	 * @param D 目标类型泛型
	 * @return 转换结果
	 */
	override fun <D> convert(source: Any, destinationClass: Class<D>): D {
		return try {
			mapper.fromNode(toNode(source), destinationClass)
		} catch (e: Exception) {
			throw JsonException("Failed to convert to ${destinationClass.simpleName}", e)
		}
	}

	/**
	 * 将源对象转换为目标泛型类型。
	 *
	 * @param source 源对象，支持 JSON 字符串、[Node]、[JsonItem] 或普通对象
	 * @param destinationType 目标类型引用
	 * @param D 目标类型泛型
	 * @return 转换结果
	 */
	override fun <D> convert(source: Any, destinationType: JsonTypeReference<D>): D {
		return try {
			mapper.fromNode(toNode(source), DocumentTypeReference.of<D>(destinationType.type))
		} catch (e: Exception) {
			throw JsonException("Failed to convert to type: $destinationType", e)
		}
	}

	/**
	 * 将 JSON 字符串解析为 [JsonItem] 树。
	 *
	 * @param json JSON 字符串
	 * @return JSON 树
	 * @throws JsonException 解析失败时抛出
	 */
	override fun parseJsonItem(json: String): JsonItem {
		return try {
			toJsonItem(mapper.readTree(json))
		} catch (e: Exception) {
			throw JsonException("Failed to parse JSON item", e)
		}
	}

	/**
	 * 将 UTF-8 字节数组解析为 [JsonItem] 树。
	 *
	 * @param byte JSON 字节数组
	 * @return JSON 树
	 */
	override fun parseJsonItem(byte: ByteArray): JsonItem {
		return parseJsonItem(String(byte, Charsets.UTF_8))
	}

	private fun toNode(source: Any): Node {
		return when (source) {
			is Node -> source
			is JsonItem -> mapper.toNode(jsonItemToValue(source))
			is String -> mapper.readTree(source)
			else -> mapper.toNode(source)
		}
	}

	private fun jsonItemToValue(item: JsonItem): Any? {
		return when {
			item.isNull() -> null
			item.isBoolean() -> item.asBoolean()
			item.isNumber() -> item.asNumber().toBigDecimal()
			item.isString() -> item.asString()
			item.isArray() -> item.asArray().toList().map { jsonItemToValue(it) }
			item.isObject() -> {
				val map = LinkedHashMap<String, Any?>()
				item.asObject().forEachObject { key, value -> map[key] = jsonItemToValue(value) }
				map
			}

			else -> null
		}
	}

	private fun replaceNode(
		node: Node,
		segments: List<String>,
		index: Int,
		newValue: Node,
	): Node? {
		val segment = segments[index]
		val last = index == segments.lastIndex
		return when (node) {
			is ObjectNode -> {
				if (!node.containsKey(segment)) {
					return null
				}
				val map = LinkedHashMap(node.asMap())
				map[segment] = if (last) {
					newValue
				} else {
					replaceNode(node[segment] ?: return null, segments, index + 1, newValue) ?: return null
				}
				ObjectNode.from(map)
			}

			is ArrayNode -> {
				val arrayIndex = segment.toIntOrNull() ?: return null
				if (arrayIndex !in 0 until node.size) {
					return null
				}
				val list = node.asList().toMutableList()
				list[arrayIndex] = if (last) {
					newValue
				} else {
					replaceNode(list[arrayIndex], segments, index + 1, newValue) ?: return null
				}
				ArrayNode.from(list)
			}

			else -> null
		}
	}
}

/**
 * 基于 mingli-document 对象节点的 [JsonObject]。
 *
 * @property node 对象节点
 */
class MingliDocumentJsonObject(
	val node: ObjectNode,
) : JsonObject() {

	override fun getField(name: String): JsonItem {
		return node[name]?.let(::toJsonItem) ?: JsonNull()
	}

	override fun iteratorObject(): Iterator<Map.Entry<String, JsonItem>> {
		val iterator = node.entries().iterator()
		return object : Iterator<Map.Entry<String, JsonItem>> {
			override fun hasNext(): Boolean = iterator.hasNext()

			override fun next(): Map.Entry<String, JsonItem> {
				val entry = iterator.next()
				return object : Map.Entry<String, JsonItem> {
					override val key: String get() = entry.key
					override val value: JsonItem get() = toJsonItem(entry.value)
				}
			}
		}
	}
}

/**
 * 基于 mingli-document 数组节点的 [JsonArray]。
 *
 * @property node 数组节点
 */
class MingliDocumentJsonArray(
	val node: ArrayNode,
) : JsonArray() {

	override fun getIndex(index: Int): JsonItem = toJsonItem(node[index])

	override fun iteratorArray(): Iterator<IndexedValue<JsonItem>> {
		return node.asList().mapIndexed { index, item -> IndexedValue(index, toJsonItem(item)) }.iterator()
	}
}

private fun toJsonItem(node: Node): JsonItem = when (node.type) {
	NodeType.OBJECT -> MingliDocumentJsonObject(node.asObject())
	NodeType.ARRAY -> MingliDocumentJsonArray(node.asArray())
	NodeType.STRING -> JsonString(node.asString())
	NodeType.NUMBER -> JsonNumber(node.asNumber().raw)
	NodeType.BOOLEAN -> JsonBoolean(node.asBoolean())
	NodeType.BINARY -> JsonString(Base64.getEncoder().encodeToString(node.asBinary()))
	NodeType.NULL -> JsonNull()
}
