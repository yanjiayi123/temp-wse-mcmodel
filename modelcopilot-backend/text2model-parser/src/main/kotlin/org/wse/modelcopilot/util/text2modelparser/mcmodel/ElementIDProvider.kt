package org.wse.modelcopilot.util.text2modelparser.mcmodel

import java.util.*

/**
 * Provides a unique element id, which can have different specific implementations
 */
interface ElementIDProvider {
    fun getElementID() : String
}

/**
 * Implementation using UUID
 */
class ElementIDProviderUUID : ElementIDProvider {
    override fun getElementID() : String {
        return UUID.randomUUID().toString()
    }
}