import com.google.inject.{AbstractModule, Provides, Singleton}
import model.ModelInterface
import data.GameConfig
import controller.ControllerInterface
import view.{ViewInterface, TextViewInterface, WindowViewInterface}
import fileio.FileIOInterface

class PokerModule(
    config: GameConfig,
    onBackToMenu: () => Unit,
    fileIO: FileIOInterface = FileIOInterface.json()
) extends AbstractModule:

  override def configure(): Unit =
    bind(classOf[GameConfig]).toInstance(config)
    bind(classOf[FileIOInterface]).toInstance(fileIO)

  @Provides
  @Singleton
  def provideModel(
      config: GameConfig,
      fileIO: FileIOInterface
  ): ModelInterface =
    ModelInterface.create(config, fileIO)

  @Provides
  @Singleton
  def provideController(model: ModelInterface): ControllerInterface =
    ControllerInterface.create(model)

  @Provides
  @Singleton
  def provideTextUI(controller: ControllerInterface): TextViewInterface =
    ViewInterface.createText(controller)

  @Provides
  @Singleton
  def provideGraphicalUI(
      controller: ControllerInterface,
      textUI: TextViewInterface
  ): WindowViewInterface =
    ViewInterface.createGraphical(
      controller,
      () =>
        controller.remove(textUI)
        onBackToMenu()
    )
