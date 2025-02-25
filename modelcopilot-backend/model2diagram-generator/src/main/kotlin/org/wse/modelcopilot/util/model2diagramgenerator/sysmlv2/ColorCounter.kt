package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import java.util.concurrent.atomic.AtomicInteger

class ColorCounter {
    companion object {
        private val cpt = AtomicInteger(1)
        fun get(): Int {
            return cpt.addAndGet(1)
        }
    }
}