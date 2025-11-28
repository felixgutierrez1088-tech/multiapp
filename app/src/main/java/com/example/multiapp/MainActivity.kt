package com.example.multiapp

import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.multiapp.ui.theme.MultiappTheme
import kotlinx.coroutines.delay
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val contexto = LocalContext.current
            MultiappTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Content(modifier = Modifier.padding(innerPadding), contexto)
                }
            }
        }
    }
}

@Composable
fun Content(modifier: Modifier = Modifier, context: Context) {

    var respuesta by remember { mutableStateOf("") }

    var numero1 by remember { mutableStateOf(getRandomNumber()) }
    var numero2 by remember { mutableStateOf(getRandomNumber()) }
    var mult by remember { mutableStateOf(0) }

    var displayNumero1 by remember { mutableStateOf(numero1) }
    var displayNumero2 by remember { mutableStateOf(numero2) }
    var spinTrigger by remember { mutableStateOf(0) }

    var timeLeft by remember { mutableStateOf(5) }
    var isTimerRunning by remember { mutableStateOf(false) }

    var showDialog by remember { mutableStateOf(false) }
    var dialogTitle by remember { mutableStateOf("") }
    var dialogMessage by remember { mutableStateOf("") }
    var esCorrecto by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = timeLeft, key2 = isTimerRunning) {
        if (isTimerRunning && timeLeft > 0) {
            delay(1000L)
            timeLeft--
        } else if (timeLeft == 0 && isTimerRunning) {
            isTimerRunning = false

            val mp = MediaPlayer.create(context, R.raw.sonido_burla)
            mp.setOnCompletionListener { it.release() }
            mp.start()

            Toast.makeText(context, "¡Tiempo agotado!", Toast.LENGTH_SHORT).show()

            respuesta = ""
            spinTrigger++
        }
    }

    LaunchedEffect(key1 = spinTrigger) {
        isTimerRunning = false

        for (i in 0..15) {
            displayNumero1 = getRandomNumber()
            displayNumero2 = getRandomNumber()
            delay(50)
        }

        numero1 = getRandomNumber()
        numero2 = getRandomNumber()
        mult = numero1 * numero2

        displayNumero1 = numero1
        displayNumero2 = numero2

        timeLeft = 4
        isTimerRunning = true
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(20.dp)
        ) {

            LinearProgressIndicator(
                progress = { timeLeft / 4f },
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                color = if (timeLeft <= 2) Color.Red else Color.Green,
            )
            Text(text = "Tiempo: ${timeLeft}s", fontSize = 20.sp)

            Text(
                text = "$displayNumero1 * $displayNumero2",
                fontSize = 40.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = "=",
                fontSize = 40.sp,
                textAlign = TextAlign.Center
            )

            TextField(
                value = respuesta,
                onValueChange = {
                    if (it.all { char -> char.isDigit() }) {
                        respuesta = it
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                label = { Text("Respuesta") },
                singleLine = true,
            )

            Button(
                onClick = {
                    isTimerRunning = false
                    val resp = respuesta.toIntOrNull()

                    if (resp != null) {
                        val resultado = resp == mult
                        esCorrecto = resultado

                        if (resultado) {
                            dialogTitle = "¡Correcto! \uD83C\uDF89"
                            dialogMessage = "¡Lo lograste a tiempo!"
                            val mp = MediaPlayer.create(context, R.raw.sonido_correcto)
                            mp.setOnCompletionListener { it.release() }
                            mp.start()
                        } else {
                            dialogTitle = "Incorrecto \uD83D\uDE1E"
                            dialogMessage = "Era $mult."
                            val mp = MediaPlayer.create(context, R.raw.sonido_burla)
                            mp.setOnCompletionListener { it.release() }
                            mp.start()
                        }
                        showDialog = true
                    } else {
                        isTimerRunning = true
                        Toast.makeText(context, "Escribe un número", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Comprobar")
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                respuesta = ""
                spinTrigger++
            },
            title = { Text(dialogTitle) },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (esCorrecto) {
                        Image(
                            painter = painterResource(id = R.drawable.gato_inteligente),
                            contentDescription = null
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.gato_incorrecto),
                            contentDescription = null
                        )
                    }
                    Text(
                        text = dialogMessage,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                        respuesta = ""
                        spinTrigger++
                    }
                ) {
                    Text("Siguiente")
                }
            }
        )
    }
}

fun getRandomNumber(): Int {
    return Random.nextInt(0, 10)
}