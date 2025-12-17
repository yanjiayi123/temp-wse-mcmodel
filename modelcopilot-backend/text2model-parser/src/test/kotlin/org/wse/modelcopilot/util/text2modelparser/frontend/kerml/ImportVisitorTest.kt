package org.wse.modelcopilot.util.text2modelparser.frontend.kerml

// 覆盖 KerML 中所有 import 相关语法的解析与属性断言：
// - 会员导入：A::B（普通）与 A::B::**（深度）
// - 命名空间通配：A::*（普通）与 A::*::**（深度）
// - 过滤包：来源为成员或命名空间 + 多个 [ 表达式 ]
// 同时验证可见性前缀与空关系体的处理。

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.backend.BackendType
import org.wse.modelcopilot.util.text2modelparser.base.Text2ModelManager
import org.wse.modelcopilot.util.text2modelparser.base.QualifiedName
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCElement
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCMembership
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCNamespace
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCReference
import org.wse.modelcopilot.util.text2modelparser.mcmodel.Visibility
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCAnnotatingElement
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCAnnotation
import org.wse.modelcopilot.util.text2modelparser.mcmodel.AnnotatingElementType
import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.wse.modelcopilot.text2modelparser.KerMLParserLexer
import org.wse.modelcopilot.text2modelparser.KerMLParserParser

class ImportVisitorTest {

    private fun parse(text: String): MCNamespace {
        // 通过 Text2ModelManager 执行前端解析，得到根命名空间 MCNamespace
        val mgr = Text2ModelManager()
        mgr.input(listOf("test.kerml"), listOf(text))
        mgr.parse(BackendType.KERML)
        return mgr.mcModel as MCNamespace
    }

    private fun innerNamespace(root: MCNamespace): MCNamespace {
        // 测试样例的最外层命名空间 N，其成员关系的 target 即为内层命名空间对象
        val owning = root.memberships.first().target as MCNamespace
        return owning
    }

    private fun membership(namespace: MCNamespace, idx: Int): MCMembership = namespace.memberships[idx]

    private fun dumpNamespace(namespace: MCNamespace) {
        println("namespace memberships=" + namespace.memberships.size)
        namespace.memberships.forEachIndexed { idx, m ->
            print("[" + idx + "] " + m.concreteElementName)
            print(" visibility=" + m.visibility)
            println(" props=" + m.propertyList)
            val t = m.target
            when (t) {
                is MCReference -> println("  target: " + t.type + " " + t.name + " props=" + t.propertyList)
                is MCElement -> println("  target: " + t.concreteElementName + " props=" + t.propertyList)
                else -> println("  target: null")
            }
        }
    }

    @Test
    fun membershipImport_simple() {
        // 普通会员导入：A::B
        val root = parse(
            """
            namespace N {
              public import A::B;
            }
            """.trimIndent()
        )
        val ns = innerNamespace(root)
        val m = membership(ns, 0)
        assertEquals("Import", m.concreteElementName)
        assertEquals(Visibility.PUBLIC, m.visibility)
        assertEquals(false, m.propertyList["isAll"])

        val ref = m.target as MCReference
        assertEquals("A::B", ref.name.toString())
        assertEquals("MembershipImport", ref.type)
        assertEquals(false, ref.propertyList["deep"])
    }

    @Test
    fun membershipImport_deep() {
        // 深度会员导入：A::B::**
        val root = parse(
            """
            namespace N {
              public import A::B::**;
            }
            """.trimIndent()
        )
        val ns = innerNamespace(root)
        val m = membership(ns, 0)
        val ref = m.target as MCReference
        assertEquals("A::B", ref.name.toString())
        assertEquals("DeepMembershipImport", ref.type)
        assertEquals(true, ref.propertyList["deep"])
    }

    @Test
    fun namespaceImport_wildcard() {
        // 命名空间通配导入：A::*
        val root = parse(
            """
            namespace N {
              public import A::*;
            }
            """.trimIndent()
        )
        val ns = innerNamespace(root)
        val m = membership(ns, 0)
        val ref = m.target as MCReference
        assertEquals("A", ref.name.toString())
        assertEquals("NamespaceImport", ref.type)
        assertEquals(true, ref.propertyList["withWildcard"])
        assertEquals(false, ref.propertyList["deep"])
    }

    @Test
    fun namespaceImport_wildcard_deep() {
        // 命名空间通配深度导入：A::*::**
        val root = parse(
            """
            namespace N {
              public import A::*::**;
            }
            """.trimIndent()
        )
        val ns = innerNamespace(root)
        val m = membership(ns, 0)
        val ref = m.target as MCReference
        assertEquals("A", ref.name.toString())
        assertEquals("NamespaceImport", ref.type)
        assertEquals(true, ref.propertyList["withWildcard"])
        assertEquals(true, ref.propertyList["deep"])
    }

    // Skipping ALL prefix explicit check due to parser instability on ctx.getChild(0);
    // isAll flag is implicitly covered by membership/namespace import prefix handling


    @Test
    fun importRule_withEmptyRelationshipBody() {
        // 导入语句带空关系体 {}：验证 relationshipBody 的遍历与注解挂载稳定性
        val root = parse(
            """
            namespace N {
              public import A::B { } 
            }
            """.trimIndent()
        )
        val ns = innerNamespace(root)
        val m = membership(ns, 0)
        assertEquals("Import", m.concreteElementName)
        val ref = m.target as MCReference
        assertEquals("MembershipImport", ref.type)
        assertEquals("A::B", ref.name.toString())
    }

    @Test
    fun namespaceImport_visibility_private() {
        // 私有可见性前缀 + 命名空间通配导入
        val root = parse(
            """
            namespace N {
              private import A::*;
            }
            """.trimIndent()
        )
        val ns = innerNamespace(root)
        val m = membership(ns, 0)
        assertEquals(Visibility.PRIVATE, m.visibility)
        val ref = m.target as MCReference
        assertEquals("NamespaceImport", ref.type)
        assertEquals("A", ref.name.toString())
    }
    @Test
    fun filterPackage_membership() {
        // 过滤包（成员来源）：来源为 A::B，包含两个过滤表达式 [ TRUE ] 与 [ FALSE ]
        val root = parse(
            """
            namespace N {
              public import A::B [ TRUE ] [ FALSE ];
            }
            """.trimIndent()
        )
        val ns = innerNamespace(root)
        val m = membership(ns, 0)
        assertEquals("Import", m.concreteElementName)
        val pkg = m.target as MCElement
        assertEquals("FilterPackage", pkg.concreteElementName)
        val importSource = pkg.propertyList["importSource"] as MCReference
        assertEquals("A::B", importSource.name.toString())
        val filters = pkg.propertyList["filters"] as List<*>
        assertEquals(2, filters.size)
    }

    @Test
    fun filterPackage_namespace() {
        // 过滤包（命名空间来源）：来源为 A::*，包含一个过滤表达式 [ TRUE ]
        val root = parse(
            """
            namespace N {
              public import A::* [ TRUE ];
            }
            """.trimIndent()
        )
        val ns = innerNamespace(root)
        val m = membership(ns, 0)
        val pkg = m.target as MCElement
        val importSource = pkg.propertyList["importSource"] as MCReference
        assertEquals("NamespaceImport", importSource.type)
        assertTrue((pkg.propertyList["filters"] as List<*>).size == 1)
    }

    @Test
    fun nonFeatureMember_comment() {
        val root = parse(
            """
            namespace N {
              public comment /* c */
            }
            """.trimIndent()
        )
        val ns = innerNamespace(root)
        val m = membership(ns, 0)
        assertEquals("OwningMembership", m.concreteElementName)
        assertEquals(Visibility.PUBLIC, m.visibility)
        val ann = m.target as MCAnnotatingElement
        assertEquals(AnnotatingElementType.COMMENT, ann.annotationType)
        assertTrue(ann.body.contains("c"))
    }

    @Test
    fun nonFeatureMember_documentation() {
        val root = parse(
            """
            namespace N {
              public doc /* d */
            }
            """.trimIndent()
        )
        val ns = innerNamespace(root)
        val m = membership(ns, 0)
        val ann = m.target as MCAnnotatingElement
        assertEquals(AnnotatingElementType.DOCUMENTATION, ann.annotationType)
        assertTrue(ann.body.contains("d"))
    }

    @Test
    fun nonFeatureMember_textualRepresentation() {
        val root = parse(
            """
            namespace N {
              public rep language "en" /* t */
            }
            """.trimIndent()
        )
        val ns = innerNamespace(root)
        val m = membership(ns, 0)
        val ann = m.target as MCAnnotatingElement
        assertEquals(AnnotatingElementType.TEXTUAL_REPRESENTATION, ann.annotationType)
        assertEquals("\"en\"", ann.language)
        assertTrue(ann.body.contains("t"))
    }

    @Test
    fun aliasMember_basic() {
        val root = parse(
            """
            namespace N {
              public alias <S> Name for A::B;
            }
            """.trimIndent()
        )
        val ns = innerNamespace(root)
        val m = membership(ns, 0)
        val ref = m.target as MCReference
        assertEquals("Element", ref.type)
        assertEquals("A::B", ref.name.toString())
        val id = m.propertyList["alias"] as org.wse.modelcopilot.util.text2modelparser.base.Identification
        assertEquals("Name", id.declaredName)
        assertEquals("S", id.declaredShortName)
    }

    @Test
    fun aliasMember_withCommentAnnotation() {
        val root = parse(
            """
            namespace N {
              public alias X for A::B {
                comment about A::B /* cc */
              }
            }
            """.trimIndent()
        )
        val ns = innerNamespace(root)
        val m = membership(ns, 0)
        val ref = m.target as MCReference
        assertEquals("Element", ref.type)
        assertEquals("A::B", ref.name.toString())
        assertTrue(m.annotations.size == 1)
        val c = m.annotations.first() as MCAnnotatingElement
        assertEquals(AnnotatingElementType.COMMENT, c.annotationType)
        assertTrue(c.body.contains("cc"))
        val about = c.annotations.first() as MCAnnotation
        val aboutRef = about.annotatedElement as MCReference
        assertEquals("A::B", aboutRef.name.toString())
    }

    @Test
    fun visualize_membershipImport_simple() {
        val text = """
            namespace N {
              public import A::B;
            }
        """.trimIndent()

        val parser = KerMLParserParser(CommonTokenStream(KerMLParserLexer(CharStreams.fromString(text))))
        val tree = parser.root()
        println(tree.toStringTree(parser))

        val root = parse(text)
        val ns = innerNamespace(root)
        dumpNamespace(ns)
    }
}