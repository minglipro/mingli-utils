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
 * CurrentFile JsonBuilderCustomizer.kt
 * LastUpdate 2026-11-30 23:06:06
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure.builder

/**
 * 统一 JSON 构建定制器。
 *
 * 注册为 Spring Bean 后，会被所有 JSON 自动配置按 `@Order` 顺序收集并应用。
 */
fun interface JsonBuilderCustomizer {
    /**
     * 对给定构建器应用自定义配置。
     *
     * @param builder 统一 JSON 构建器
     * @return 定制后的构建器
     */
    fun customize(builder: JsonBuilder)
}
