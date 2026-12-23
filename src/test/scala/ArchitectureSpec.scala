import org.scalatest.wordspec.AnyWordSpec
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import com.tngtech.archunit.core.importer.ImportOption
import java.nio.file.Paths
import model.ModelInterface
import com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices

class ArchitectureSpec extends AnyWordSpec:

  private val mainClassesPath =
    Paths.get(
      classOf[
        ModelInterface
      ].getProtectionDomain.getCodeSource.getLocation.toURI
    )

  private val classes = new ClassFileImporter()
    .importPath(mainClassesPath)

  "MVC architecture" should {

    "prevent Model from depending on Controller or View" in
      noClasses()
        .that()
        .resideInAPackage("model..")
        .should()
        .dependOnClassesThat()
        .resideInAnyPackage("controller..", "view..")
        .check(classes)

    "prevent Controller from depending on View" in
      noClasses()
        .that()
        .resideInAPackage("controller..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("view..")
        .check(classes)

    "prevent View from depending directly on Model" in
      noClasses()
        .that()
        .resideInAPackage("view..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("model..")
        .check(classes)
  }

  "Component architecture" should {

    "encapsulate Model implementation" in
      noClasses()
        .that()
        .resideOutsideOfPackage("model..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("model.impl..")
        .check(classes)

    "encapsulate Controller implementation" in
      noClasses()
        .that()
        .resideOutsideOfPackage("controller..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("controller.impl..")
        .check(classes)

    "encapsulate View implementation" in
      noClasses()
        .that()
        .resideOutsideOfPackage("view..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("view.impl..")
        .check(classes)
    "have no cyclic dependencies between components" in
      slices()
        .matching("(*)..")
        .should()
        .beFreeOfCycles()
        .check(classes)
    "encapsulate FileIO implementation" in
      noClasses()
        .that()
        .resideOutsideOfPackage("fileio..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("fileio.impl..")
        .check(classes)
  }
