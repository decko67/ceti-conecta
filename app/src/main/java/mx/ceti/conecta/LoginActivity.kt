package mx.ceti.conecta

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import mx.ceti.conecta.data.Repositorio
import mx.ceti.conecta.notificaciones.CetiMessagingService
import mx.ceti.conecta.ui.theme.AzulInstitucional
import mx.ceti.conecta.ui.theme.CetiConectaTheme
import mx.ceti.conecta.ui.theme.Turquesa

/**
 * ACTIVITY 1: Acceso al sistema con cuenta de Google.
 *
 * Sólo se permiten cuentas institucionales @ceti.mx:
 *  1) Credential Manager muestra únicamente cuentas del dominio ceti.mx (filtro de dominio).
 *  2) Se vuelve a revisar el correo antes y después de entrar a Firebase.
 *  3) Las reglas de seguridad de Firestore rechazan cualquier correo que no sea @ceti.mx.
 * Si alguien intenta con una cuenta personal (@gmail.com, etc.) se cierra la sesión y se muestra un aviso.
 */
class LoginActivity : ComponentActivity() {

    companion object {
        const val DOMINIO_PERMITIDO = "ceti.mx"

        fun esCorreoInstitucional(correo: String?): Boolean =
            correo != null && correo.trim().lowercase().endsWith("@$DOMINIO_PERMITIDO")
    }

    private val auth = FirebaseAuth.getInstance()
    private var cargando by mutableStateOf(false)
    private var error by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Íconos blancos en la barra de estado porque el encabezado es azul
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))

        // Si ya había una sesión institucional abierta, entra directo
        val actual = auth.currentUser
        if (actual != null && esCorreoInstitucional(actual.email)) {
            abrirPrincipal()
            return
        } else if (actual != null) {
            auth.signOut()
        }

        setContent {
            CetiConectaTheme {
                PantallaIngreso(cargando = cargando, error = error, onGoogle = { iniciarConGoogle() })
            }
        }
    }

    private fun iniciarConGoogle() {
        error = null
        // default_web_client_id lo genera el plugin google-services a partir de google-services.json
        val opcionGoogle = GetSignInWithGoogleOption.Builder(getString(R.string.default_web_client_id))
            .setHostedDomainFilter(DOMINIO_PERMITIDO)
            .build()
        val solicitud = GetCredentialRequest.Builder().addCredentialOption(opcionGoogle).build()
        val credentialManager = CredentialManager.create(this)

        cargando = true
        lifecycleScope.launch {
            try {
                val credencial = credentialManager.getCredential(this@LoginActivity, solicitud).credential
                if (credencial !is CustomCredential ||
                    credencial.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    error = "No se recibió una cuenta de Google."
                    return@launch
                }
                val cuentaGoogle = GoogleIdTokenCredential.createFrom(credencial.data)

                // Validación 1: el correo elegido debe ser institucional
                if (!esCorreoInstitucional(cuentaGoogle.id)) {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                    error = "La cuenta ${cuentaGoogle.id} no está autorizada. Usa tu correo institucional @$DOMINIO_PERMITIDO."
                    return@launch
                }

                // Inicio de sesión en Firebase Authentication con el token de Google
                val resultado = auth.signInWithCredential(
                    GoogleAuthProvider.getCredential(cuentaGoogle.idToken, null)
                ).await()
                val usuario = resultado.user

                // Validación 2: lo que confirma Firebase también debe ser @ceti.mx
                if (usuario == null || !esCorreoInstitucional(usuario.email)) {
                    auth.signOut()
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                    error = "Sólo se permiten cuentas @$DOMINIO_PERMITIDO."
                    return@launch
                }

                // Registro del usuario en Firestore (rol estudiante la primera vez)
                Repositorio.registrarUsuarioSiNoExiste(usuario)
                // Suscripción a las notificaciones push de avisos
                FirebaseMessaging.getInstance().subscribeToTopic(CetiMessagingService.TEMA_AVISOS)
                abrirPrincipal()
            } catch (_: GetCredentialCancellationException) {
                // El usuario cerró la ventana de cuentas
            } catch (e: GetCredentialException) {
                error = "No se encontró una cuenta @$DOMINIO_PERMITIDO en el teléfono o se canceló el acceso. (${e.type})"
            } catch (e: Exception) {
                auth.signOut()
                error = "No se pudo iniciar sesión: ${e.localizedMessage}"
            } finally {
                cargando = false
            }
        }
    }

    private fun abrirPrincipal() {
        startActivity(Intent(this, MainActivity::class.java))
        finish() // Para que "atrás" no regrese al ingreso
    }
}

@Composable
private fun PantallaIngreso(cargando: Boolean, error: String?, onGoogle: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AzulInstitucional, Turquesa)))
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = "Logotipo de CETI Conecta",
                modifier = Modifier.size(120.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text("CETI Conecta", color = MaterialTheme.colorScheme.onPrimary, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Text(
                "Avisos y objetos perdidos en un solo lugar",
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(32.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Ingreso", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Entra con tu cuenta institucional de Google para consultar avisos y reportar objetos.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = onGoogle,
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AzulInstitucional)
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        } else {
                            Text("G", fontWeight = FontWeight.Black, fontSize = 20.sp)
                            Spacer(Modifier.width(12.dp))
                            Text("Continuar con Google")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, null, Modifier.size(16.dp), tint = Turquesa)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Sólo cuentas @${LoginActivity.DOMINIO_PERMITIDO}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Turquesa
                        )
                    }
                    if (error != null) {
                        Spacer(Modifier.height(16.dp))
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ErrorOutline, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(8.dp))
                            Text(error, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
