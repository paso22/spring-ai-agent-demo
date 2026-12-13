package ge.paso22.springaiagentdemo;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Enforces ADR-0003: Spring AI and Spring AI Agent stay behind the agent adapter. */
@AnalyzeClasses(
    packages = "ge.paso22.springaiagentdemo",
    importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

  @ArchTest
  static final ArchRule frameworkStaysInTheAgentAdapter =
      noClasses()
          .that()
          .resideOutsideOfPackage("ge.paso22.springaiagentdemo.agent..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("org.springframework.ai..")
          .because("Spring AI Agent is incubating; its API changes must touch only the adapter");

  @ArchTest
  static final ArchRule featuresDoNotDependOnTheAgentAdapter =
      noClasses()
          .that()
          .resideOutsideOfPackage("ge.paso22.springaiagentdemo.agent..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("ge.paso22.springaiagentdemo.agent..")
          .because("features own their domain-worded interfaces; the adapter implements them");
}
