package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CaseTest {
    @Test
    fun caseDefTest() {
        val parser = TestUtil.getParser("case/caseDef.sysml")

        val caseDefNode = parser!!.caseDefinition()
        assertEquals("test", caseDefNode.definitionDeclaration().identification().text)
    }

    @Test
    fun analysisCaseDefTest() {
        val parser = TestUtil.getParser("case/analysisCaseDef.sysml")
        val analysisCaseDefNode = parser!!.analysisCaseDefinition()
        assertEquals("test", analysisCaseDefNode.definitionDeclaration().identification().text)
    }

    @Test
    fun analysisCaseUsageTest() {
        val parser = TestUtil.getParser("case/analysisCaseUsage.sysml")
        val analysisCaseUsageNode = parser!!.analysisCaseUsage()
        assertEquals("analysis1:AnalysisDef1", analysisCaseUsageNode.constraintUsageDeclaration()
            .usageDeclaration().featureDeclaration().text)
        assertEquals("analysis2:AnalysisDef2", analysisCaseUsageNode.caseBody().caseBodyItem(0)
            .calculationBodyItem().actionBodyItem().behaviorUsageMember().behaviorUsageElement().analysisCaseUsage()
            .constraintUsageDeclaration().usageDeclaration().featureDeclaration().text)
    }

    @Test
    fun verificationCaseDefTest() {
        val parser = TestUtil.getParser("case/verificationCaseDef.sysml")
        val verificationCaseDefNode = parser!!.verificationCaseDefinition()
        assertEquals("VerificationDef1", verificationCaseDefNode.definitionDeclaration().identification().text)
    }

    @Test
    fun verificationCaseUsageTest() {
        val parser = TestUtil.getParser("case/verificationCaseUsage.sysml")
        val verificationCaseUsageNode = parser!!.verificationCaseUsage()
        assertEquals("verification1:VerificationDef1", verificationCaseUsageNode.constraintUsageDeclaration()
            .usageDeclaration().featureDeclaration().text)
    }

    @Test
    fun verifyTest() {
        val parser = TestUtil.getParser("case/verify.sysml")
        val root = parser!!.root()
        val verificationCaseDefNode = root.rootNamespace().packageBodyElement(0).packageMember().usageElement()
            .occurrenceUsageElement().behaviorUsageElement().verificationCaseUsage()
        assertEquals("requirement1", verificationCaseDefNode.caseBody().caseBodyItem(0).objectiveMember()
            .objectiveRequirementUsage().requirementBody().requirementBodyItem(0).requirementVerificationMember()
            .requirementVerificationUsage().ownedReferenceSubsetting().qualifiedName().name().text)
    }

    @Test
    fun useCaseDefTest() {
        val parser = TestUtil.getParser("case/useCaseDef.sysml")
        val useCaseDefNode = parser!!.useCaseDefinition()
        assertEquals("UseCaseDef1", useCaseDefNode.definitionDeclaration().identification().text)
    }

    @Test
    fun useCaseUsageTest() {
        val parser = TestUtil.getParser("case/useCaseUsage.sysml")
        val useCaseUsageNode = parser!!.useCaseUsage()
        assertEquals("useCase1:UseCaseDef1", useCaseUsageNode.constraintUsageDeclaration().usageDeclaration()
            .featureDeclaration().text)
    }

    @Test
    fun includeUseCaseTest() {
        val parser = TestUtil.getParser("case/includeUseCase.sysml")
        val root = parser!!.root()
        val includeUseCaseNode1 = root.rootNamespace().packageBodyElement(0).packageMember().usageElement()
            .occurrenceUsageElement().behaviorUsageElement().includeUseCaseUsage()
        assertEquals("useCase1:UseCase1", includeUseCaseNode1.usageDeclaration().featureDeclaration().text)

        val includeUseCaseNode2 = root.rootNamespace().packageBodyElement(1).packageMember().usageElement()
            .occurrenceUsageElement().behaviorUsageElement().includeUseCaseUsage()
        assertEquals("'test'", includeUseCaseNode2.ownedReferenceSubsetting().qualifiedName().name().text)
    }
}