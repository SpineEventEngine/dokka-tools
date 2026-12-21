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

package io.spine.tools.dokka.plugin

import io.spine.annotation.Internal
import org.jetbrains.dokka.base.transformers.documentables.SuppressedByConditionDocumentableFilterTransformer
import org.jetbrains.dokka.model.Annotations
import org.jetbrains.dokka.model.Annotations.Annotation
import org.jetbrains.dokka.model.Documentable
import org.jetbrains.dokka.model.properties.WithExtraProperties
import org.jetbrains.dokka.plugability.DokkaContext

/**
 * Excludes everything annotated with [Internal] from the resulting documentation.
 *
 * Works for packages, types, fields, and methods.
 */
public class ExcludeInternalTransformer(dokkaContext: DokkaContext) :
    SuppressedByConditionDocumentableFilterTransformer(dokkaContext) {

    /**
     * Tells whether the passed [Documentable] should be excluded from the documentation.
     *
     * Returns `true` if the passed piece is annotated with the [Internal] annotation. Otherwise,
     * returns `false`.
     *
     * [WithExtraProperties] is a Dokka-interface that adds a map-field for extra properties.
     * The information about applied annotations is present in this map.
     *
     * Not every [Documentable] subclass implements this interface.
     */
    override fun shouldBeSuppressed(d: Documentable): Boolean {
        return (d is WithExtraProperties<*>) && hasInternalAnnotation(d)
    }

    private fun hasInternalAnnotation(annotated: WithExtraProperties<*>): Boolean =
        annotated.annotations().any(InternalAnnotationCheck::test)

    /**
     * Extracts annotations from a [WithExtraProperties] object.
     *
     * Information about annotations is found in the map-field `extra`, added
     * when implementing [WithExtraProperties].
     *
     * All values with the type of [Annotations], a container-class for all applied annotations,
     * are extracted from the map-field. Then plain lists of [Annotation] are extracted from
     * every [Annotations] object and merged into the result list.
    */
    private fun WithExtraProperties<*>.annotations(): List<Annotation> {

        return this.extra.allOfType<Annotations>().flatMap {
            it.directAnnotations.values.flatten()
        }
    }

    /**
     * Provides the method to check if an [Annotation] object represents [Internal] annotation.
     */
    private object InternalAnnotationCheck {
        private val c = Internal::class.java

        /**
         * Checks if provided object represents [Internal] annotation.
         *
         * Compares the package and the class extracted from the object with the package and the
         * class of the [Internal] annotation.
         */
        fun test(a: Annotation): Boolean {
            return a.dri.packageName == c.`package`.name && a.dri.classNames == c.simpleName
        }
    }
}
