import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import net.jim.App
import net.jim.data.DatabaseDriverManager
import java.awt.Dimension
import javax.imageio.ImageIO

fun main() = application {
    val iconClassLoader = Thread.currentThread().contextClassLoader
    val windowIcons = listOf(16, 32, 48, 64, 128, 256).map { size ->
        val iconStream = checkNotNull(iconClassLoader.getResourceAsStream("icon-$size.png"))
        iconStream.use { ImageIO.read(it) }
    }

    Window(
        title = "jim",
        state = rememberWindowState(width = 430.dp, height = 850.dp),
        onCloseRequest = ::exitApplication,
    ) {
        window.iconImages = windowIcons
        window.minimumSize = Dimension(350, 600)
        window.isResizable = false
        App(
            databaseDriverManager = DatabaseDriverManager()
        )
    }
}

