package mx.ceti.conecta.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta definida en el Proyecto de Diseño (sección 2)
val AzulInstitucional = Color(0xFF1F4E79) // principal: encabezados, botones, identidad
val Turquesa = Color(0xFF008C95)          // secundario: enlaces, etiquetas, acciones
val Amarillo = Color(0xFFF2C14E)          // acento: avisos importantes y prioridad
val Blanco = Color(0xFFFFFFFF)            // fondo de pantallas y tarjetas
val GrisClaro = Color(0xFFF1F3F5)         // fondo de secciones y campos
val GrisOscuro = Color(0xFF343A40)        // texto principal e íconos

// Tonos de apoyo derivados de la paleta
val AzulClaro = Color(0xFFD6E4F0)
val TurquesaClaro = Color(0xFFCCEDEF)
val AmarilloClaro = Color(0xFFFCF0D2)
val RojoError = Color(0xFFB3261E)

private val EsquemaCeti = lightColorScheme(
    primary = AzulInstitucional,
    onPrimary = Blanco,
    primaryContainer = AzulClaro,
    onPrimaryContainer = AzulInstitucional,
    secondary = Turquesa,
    onSecondary = Blanco,
    secondaryContainer = TurquesaClaro,
    onSecondaryContainer = Color(0xFF00474C),
    tertiary = Amarillo,
    onTertiary = GrisOscuro,
    tertiaryContainer = AmarilloClaro,
    onTertiaryContainer = GrisOscuro,
    background = Blanco,
    onBackground = GrisOscuro,
    surface = Blanco,
    onSurface = GrisOscuro,
    surfaceVariant = GrisClaro,
    onSurfaceVariant = Color(0xFF5B636B),
    surfaceContainerLowest = Blanco,
    surfaceContainerLow = GrisClaro,
    surfaceContainer = GrisClaro,
    error = RojoError
)

@Composable
fun CetiConectaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = EsquemaCeti, content = content)
}
