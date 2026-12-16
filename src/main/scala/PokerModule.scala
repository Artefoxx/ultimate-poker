import com.google.inject.{AbstractModule, Provides, Singleton}
import model.ModelInterface
import data.GameConfig
import controller.ControllerInterface
import view.{ViewInterface, TextViewInterface, WindowViewInterface}
import org.w3c.dom.Text

class PokerModule(config: GameConfig, onBackToMenu: () => Unit) extends AbstractModule:

    override def configure(): Unit = 
        bind(classOf[GameConfig]).toInstance(config)

    @Provides
    @Singleton 
    def provideModel(config: GameConfig): ModelInterface = 
        ModelInterface.create(config)
    
    @Provides
    @Singleton 
    def provideController(model: ModelInterface): ControllerInterface = 
        ControllerInterface.create(model)
    
    @Provides 
    @Singleton 
    def provideTextUI(controller: ControllerInterface): TextViewInterface = ViewInterface.createText(controller)

    @Provides
    @Singleton 
    def provideGraphicalUI(controller: ControllerInterface, textUI: TextViewInterface):
        WindowViewInterface = ViewInterface.createGraphical(controller, () => 
            controller.remove(textUI)
            onBackToMenu())

