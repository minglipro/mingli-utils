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
 * CurrentFile TestJsonAutoConfigurations.kt
 * LastUpdate 2026-11-30 23:10:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure

import com.fasterxml.jackson.databind.ObjectMapper
import com.google.gson.Gson
import com.mingliqiye.document.format.json.JsonMapper
import com.mingliqiye.utils.TestMingliDocumentJsonApi
import com.mingliqiye.utils.json.api.GsonJsonApi
import com.mingliqiye.utils.json.api.JacksonJsonApi
import com.mingliqiye.utils.json.api.base.JsonApi
import com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderCustomizer
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import java.util.function.Supplier

/**
 * JsonApi 自动配置与统一 JsonBuilder 的测试。
 */
class TestJsonAutoConfigurations {

	private val jackson2Runner = ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(Jackson2AutoConfiguration::class.java))
		.withBean(ObjectMapper::class.java, Supplier { ObjectMapper() })

	private val gsonRunner = ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(GsonAutoConfiguration::class.java))
		.withBean(Gson::class.java, Supplier { Gson() })

	private val fastJson2Runner = ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(FastJson2AutoConfiguration::class.java))

	private val documentRunner = ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(DocumentAutoConfiguration::class.java))
		.withBean(JsonMapper::class.java, Supplier { JsonMapper() })

	/**
	 * 验证 JsonBuilder 可以收集转换器。
	 */
	@Test
	fun jsonBuilderCollectsConverters() {
		val builder = com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderImpl()
		val customizer = JsonBuilderCustomizer {
			it.addJsonConverters(com.mingliqiye.utils.json.converters.UUIDJsonConverter())
		}
		customizer.customize(builder)
		assertThat(builder.converters).hasSize(1)
	}

	/**
	 * 验证 Jackson 2 自动配置创建 JacksonJsonApi。
	 */
	@Test
	fun jackson2AutoConfigurationCreatesJsonApi() {
		jackson2Runner.run { context ->
			assertThat(context).hasSingleBean(JsonApi::class.java)
			assertThat(context.getBean(JsonApi::class.java)).isInstanceOf(JacksonJsonApi::class.java)
		}
	}

	/**
	 * 验证 Gson 自动配置创建 GsonJsonApi。
	 */
	@Test
	fun gsonAutoConfigurationCreatesJsonApi() {
		gsonRunner.run { context ->
			assertThat(context).hasSingleBean(JsonApi::class.java)
			assertThat(context.getBean(JsonApi::class.java)).isInstanceOf(GsonJsonApi::class.java)
		}
	}

	/**
	 * 验证 Fastjson2 自动配置可以创建 JsonApi。
	 */
	@Test
	fun fastJson2AutoConfigurationCreatesJsonApi() {
		fastJson2Runner.run { context ->
			assertThat(context).hasSingleBean(JsonApi::class.java)
		}
	}

	/**
	 * 验证 mingli-document 自动配置包装 Spring 管理的 JsonMapper。
	 */
	@Test
	fun documentAutoConfigurationWrapsSpringJsonMapper() {
		documentRunner.run { context ->
			assertThat(context).hasSingleBean(JsonApi::class.java)
			assertThat(context.getBean(JsonApi::class.java))
				.isInstanceOf(com.mingliqiye.utils.json.api.MingliDocumentJsonApi::class.java)
			assertThat(context).hasSingleBean(com.mingliqiye.document.spring.boot4.autoconfigure.DocumentBuilder::class.java)
		}
	}
}

