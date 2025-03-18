package org.wse.modelcopilot.util.diagrambase.diagram.enum

/**
 * Represents the types of extremities used to define relationships between diagram elements.
 */
enum class ExtremityType {
    /** A simple triangular extremity. */
    Triangle,

    /** A triangular extremity with two additional points. */
    TriangleWithTwoPoints,

    /** A triangular extremity with four additional points. */
    TriangleWithFourPoints,

    /** A triangular extremity with a connecting line. */
    TriangleWithLine,

    /** A solid diamond-shaped extremity. */
    SolidDiamond,

    /** A hollow diamond-shaped extremity. */
    Diamond,

    /** A circle with a cross inside. */
    CircleWithCross,

    /** A simple circular extremity. */
    Circle,

    /** An arrow extremity. */
    Arrow
}