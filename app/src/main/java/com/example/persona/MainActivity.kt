package com.example.persona

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.example.persona.ui.theme.PersonaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PersonaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PantallaPersonas()
                }
            }
        }
    }
}

@Composable
fun PantallaPersonas() {
    val entornoCorrutina = rememberCoroutineScope()
    val contexto = LocalContext.current

    var listaPersonas by remember { mutableStateOf(listOf<Persona>()) }
    var campoNombre by remember { mutableStateOf("") }
    var campoElemento by remember { mutableStateOf("") }

    fun cargarLista() {
        entornoCorrutina.launch {
            try {
                listaPersonas = ClienteApi.instancia.obtenerPersonas()
            } catch (e: Exception) {
                Toast.makeText(contexto, "Error al cargar: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        cargarLista()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Registro de Personas", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = campoNombre,
            onValueChange = { campoNombre = it },
            label = { Text("Nombre de la Persona") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = campoElemento,
            onValueChange = { campoElemento = it },
            label = { Text("Elemento") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (campoNombre.isNotEmpty() && campoElemento.isNotEmpty()) {
                    val nuevaPersona = Persona(nombre = campoNombre, elemento = campoElemento, obtenida = 1)
                    entornoCorrutina.launch {
                        try {
                            ClienteApi.instancia.guardarPersona(nuevaPersona)
                            Toast.makeText(contexto, "¡Persona guardada con éxito!", Toast.LENGTH_SHORT).show()
                            campoNombre = ""
                            campoElemento = ""
                            cargarLista()
                        } catch (e: Exception) {
                            Toast.makeText(contexto, "Error al guardar: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                } else {
                    Toast.makeText(contexto, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Guardar Persona", color = Color.White)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Personas en Base de Datos:", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(listaPersonas) { persona ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "Nombre: ${persona.nombre}", style = MaterialTheme.typography.bodyLarge)
                        Text(text = "Elemento: ${persona.elemento}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Obtenida: ${if (persona.obtenida == 1) "Sí" else "No"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}