package org.wse.modelcopilot.util.diagrambase.diagram

import java.util.concurrent.atomic.AtomicInteger

/**
 * A counter for generating unique color IDs.
 */
class ColorCounter {
    companion object {
        private val cpt = AtomicInteger(1)

        /**
         * Generates and returns the next unique color ID.
         *
         * @return The next color ID as an integer.
         */
        fun get(): Int {
            return cpt.addAndGet(1)
        }

        /**
         * Reset the color ID
         */
        fun reset() {
            cpt.set(1)
        }
    }
}