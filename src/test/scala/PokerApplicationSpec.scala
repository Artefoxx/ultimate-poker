import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers
import java.net.URLClassLoader
import java.nio.file.{Files, Path}
import java.io.File
import java.util.concurrent.TimeUnit

class PokerApplicationSpec extends AnyWordSpec with Matchers:

  private def classpath: String =
    val loaders = Iterator
      .iterate(getClass.getClassLoader)(_.getParent)
      .takeWhile(_ != null)

    val paths = loaders.flatMap {
      case loader: URLClassLoader =>
        loader.getURLs.iterator
          .filter(_.getProtocol == "file")
          .map(url => Path.of(url.toURI).toString)

      case _ => Iterator.empty
    }.toVector

    (paths :+ System.getProperty("java.class.path")).distinct
      .mkString(File.pathSeparator)

  private def run(commands: String): String =
    val input  = Files.createTempFile("poker-input", ".txt")
    val output = Files.createTempFile("poker-output", ".txt")

    try
      Files.writeString(input, commands)

      val java = Path
        .of(
          System.getProperty("java.home"),
          "bin",
          "java"
        )
        .toString

      val process = new ProcessBuilder(
        java,
        "-cp",
        classpath,
        "runPokerWithGui"
      )
        .redirectInput(input.toFile)
        .redirectOutput(output.toFile)
        .redirectErrorStream(true)
        .start()

      if !process.waitFor(30, TimeUnit.SECONDS) then
        process.destroyForcibly().waitFor()
        fail("Application did not terminate")

      val result = Files.readString(output)

      withClue(result) {
        process.exitValue() shouldBe 0
      }

      result
    finally
      Files.deleteIfExists(input)
      Files.deleteIfExists(output)

  "PokerApplication" should {

    "start and quit the application" in {
      val output = run("quit\n")

      output should include("Phase: PreFlop")
    }

    "process commands while GUI is running" in {
      val output = run("check\ncheck\nquit\n")

      output should include("Phase: Flop")
      output should include("Phase: River")
    }

    "terminate when input reaches EOF" in {
      val output = run("")

      output should include("Phase: PreFlop")
    }

    "support case insensitive quit" in {
      val output = run(" QUIT \n")

      output should include("Phase: PreFlop")
    }
  }
