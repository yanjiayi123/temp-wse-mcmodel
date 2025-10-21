package org.wse.modelcopilot.util.text2modelparser.backend.kerml.ir

sealed interface AnnotatingElementIR : ElementIR{
    /**
     * All annotated elements.
     * An annotating element can annotate multiple elements.
     * Each annotated element is stored in Annotation.annotatedElement
     */
    val annotations: MutableList<AnnotationIR> // 关联所有annotatedElement

    fun addAnnotation(annotation: AnnotationIR) {
        annotations.add(annotation)
    }

    /**
     * Return elements annotated by this element.
     * If an annotating element is an owned member of a namespace and is not involved in any annotation
     * relationships, then its owning namespace is considered to be its annotated element.
     */
    fun getAnnotatedElements(): List<ElementIR> {
        return if (annotations.isNotEmpty()) {
            annotations.map { it.annotatedElement }
        } else {
            listOf(owningNamespace!!)
        }
    }

    override fun setNamespace(namespace: NamespaceIR) {
        this.owningNamespace = namespace
        annotations.forEach { it.setNamespace(namespace) }
    }
}