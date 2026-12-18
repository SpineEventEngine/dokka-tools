/*
 * Copyright 2026 CodeMatters, Lda.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under
 * the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language governing permissions
 * and limitations under the License.
 */

@file:OptIn(DokkaPluginApiPreview::class)

package io.spine.tools.dokka.plugin

import org.jetbrains.dokka.base.DokkaBase
import org.jetbrains.dokka.plugability.DokkaPlugin
import org.jetbrains.dokka.plugability.DokkaPluginApiPreview
import org.jetbrains.dokka.plugability.Extension
import org.jetbrains.dokka.plugability.PluginApiPreviewAcknowledgement
import org.jetbrains.dokka.transformers.documentation.PreMergeDocumentableTransformer

/**
 * Dokka plugin which excludes code annotated with [io.spine.annotation.Internal].
 * Works for packages, types, methods, and fields.
 *
 * There are several extensions points at different stages of generating documentation.
 * The plugin injects the [ExcludeInternalTransformer] at the stage when the source code of
 * a project is already collected and translated to the Dokka internal representation
 * [org.jetbrains.dokka.model.Documentable].
 *
 * Dokka looks for [DokkaPlugin] subclasses on its classpath during setup using
 * [java.util.ServiceLoader]. The way you use this plugin is provided below:
 * ```
 * dependencies {
 *      dokkaPlugin("io.spine.tools:spine-dokka-extensions:${version}")
 * }
 * ```
 *
 * @see <a href="https://kotlin.github.io/dokka/1.9.20/developer_guide/introduction/">
 *     Guide to Dokka Plugin development</a>
 *
 * @see <a href="https://kotlin.github.io/dokka/1.9.20/developer_guide/architecture/extension_points/core_extension_points/#documentablemerger">
 *     DocumentableMerger</a>
 */
public class ExcludeInternalPlugin : DokkaPlugin() {

    private val dokkaBase by lazy { plugin<DokkaBase>() }

    /**
     * A transformer registered in Dokka's extension point to exclude [io.spine.annotation.Internal]
     * before [org.jetbrains.dokka.model.Documentable]s from different source sets are merged.
     */
    @Suppress("unused") // This delegated property has a desired side effect.
    public val excludeInternalTransformer: Extension<PreMergeDocumentableTransformer, *, *>
            by extending {
                dokkaBase.preMergeDocumentableTransformer providing ::ExcludeInternalTransformer
            }

    override fun pluginApiPreviewAcknowledgement(): PluginApiPreviewAcknowledgement {
        return PluginApiPreviewAcknowledgement
    }
}
