package com.example.practicasqlite

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practicasqlite.ui.theme.PracticaSQLiteTheme

class MainActivity : ComponentActivity() {

    // Variables para los estados del formulario
    private var nombreState = mutableStateOf("")
    private var apellidosState = mutableStateOf("")
    private var mailState = mutableStateOf("")
    private var celularState = mutableStateOf("")
    private var sexoState = mutableStateOf("")
    private var tallerState = mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Cargar los valores iniciales de los estados del Spinner
        val talleres = resources.getStringArray(R.array.tallerDisponible)
        tallerState = mutableStateOf(talleres[0]) // Iniciar con "Todos"

        setContent {
            PracticaSQLiteTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Pasamos los estados y los talleres al Composable
                    MainScreen(
                        modifier = Modifier.padding(innerPadding),
                        talleres = talleres,
                        nombre = nombreState.value,
                        onNombreChange = { nombreState.value = it },
                        apellidos = apellidosState.value,
                        onApellidosChange = { apellidosState.value = it },
                        mail = mailState.value,
                        onMailChange = { mailState.value = it },
                        celular = celularState.value,
                        onCelularChange = { celularState.value = it },
                        sexo = sexoState.value,
                        onSexoChange = { sexoState.value = it },
                        taller = tallerState.value,
                        onTallerChange = { tallerState.value = it }
                    )
                }
            }
        }
    }

    // (Paso 9) Método para limpiar el formulario
    private fun limpiar() {
        nombreState.value = ""
        apellidosState.value = ""
        mailState.value = ""
        celularState.value = ""
        sexoState.value = ""
        tallerState.value = resources.getStringArray(R.array.tallerDisponible)[0] // Reinicia a "Todos"
    }

    // (Paso 10) Método para dar de ALTA
    private fun alta() {
        val admin = ManejoBd(this)
        val bd = admin.writableDatabase

        val nombre = nombreState.value
        val apellidos = apellidosState.value
        val correo = mailState.value
        val celular = celularState.value
        val sexo = sexoState.value
        val taller = tallerState.value

        if (nombre.isEmpty() || apellidos.isEmpty() || celular.isEmpty() || sexo.isEmpty() || taller == "Todos") {
            Toast.makeText(this, "Faltan campos por llenar o el taller no es válido", Toast.LENGTH_SHORT).show()
            return
        }

        val registro = ContentValues().apply {
            put("nombre", nombre)
            put("apellidos", apellidos)
            put("correo", correo)
            put("telefono", celular)
            put("sexo", sexo)
            put("taller", taller)
        }

        val id = bd.insert("asistentes", null, registro)
        bd.close()

        if (id > 0) {
            Toast.makeText(this, "Registro guardado con éxito", Toast.LENGTH_SHORT).show()
            limpiar()
        } else {
            Toast.makeText(this, "Error al guardar el registro", Toast.LENGTH_SHORT).show()
        }
    }

    // (Paso 11) Método para CONSULTAR
    private fun consulta() {
        val admin = ManejoBd(this)
        val bd = admin.readableDatabase
        val celular = celularState.value

        if (celular.isEmpty()) {
            Toast.makeText(this, "Ingresa un número de celular para consultar", Toast.LENGTH_SHORT).show()
            return
        }

        val fila = bd.rawQuery("SELECT nombre, apellidos, correo, sexo, taller FROM asistentes WHERE telefono = ?",
            arrayOf(celular))

        if (fila.moveToFirst()) {
            nombreState.value = fila.getString(0)
            apellidosState.value = fila.getString(1)
            mailState.value = fila.getString(2)
            sexoState.value = fila.getString(3)
            tallerState.value = fila.getString(4)
        } else {
            Toast.makeText(this, "No existe ningún usuario con este número", Toast.LENGTH_SHORT).show()
            limpiar()
        }
        fila.close()
        bd.close()
    }

    // (Paso 22) Método para ir a MostrarActivity
    private fun mostrarInfo() {
        val intent = Intent(this, MostrarActivity::class.java)
        startActivity(intent)
    }

    // (Paso 23) Método para ir a MostrarDatos
    private fun mostrarTaller() {
        val intent = Intent(this, MostrarDatos::class.java)
        startActivity(intent)
    }

    // UI de la Pantalla Principal (Paso 2)
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MainScreen(
        modifier: Modifier = Modifier,
        talleres: Array<String>,
        nombre: String, onNombreChange: (String) -> Unit,
        apellidos: String, onApellidosChange: (String) -> Unit,
        mail: String, onMailChange: (String) -> Unit,
        celular: String, onCelularChange: (String) -> Unit,
        sexo: String, onSexoChange: (String) -> Unit,
        taller: String, onTallerChange: (String) -> Unit
    ) {
        val context = LocalContext.current

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Control de Talleres", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            TextField(value = nombre, onValueChange = onNombreChange, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            TextField(value = apellidos, onValueChange = onApellidosChange, label = { Text("Apellidos") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            TextField(value = mail, onValueChange = onMailChange, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            TextField(value = celular, onValueChange = onCelularChange, label = { Text("Celular (usado para consulta)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Sexo:", modifier = Modifier.fillMaxWidth())
            Row(modifier = Modifier.fillMaxWidth()) {
                val sexOptions = listOf("Hombre", "Mujer")
                sexOptions.forEach { text ->
                    Row(
                        Modifier
                            .selectable(
                                selected = (text == sexo),
                                onClick = { onSexoChange(text) }
                            )
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = (text == sexo), onClick = { onSexoChange(text) })
                        Text(text = text)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Taller:", modifier = Modifier.fillMaxWidth())
            var expanded by remember { mutableStateOf(false) }

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                TextField(
                    value = taller,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    talleres.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(text = option) },
                            onClick = {
                                onTallerChange(option)
                                expanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            // Botones
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = { alta() }, Modifier.weight(1f)) { Text("Guardar") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { limpiar() }, Modifier.weight(1f)) { Text("Cancelar") }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = { consulta() }, Modifier.weight(1f)) { Text("Consultar Tel.") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { mostrarInfo() }, Modifier.weight(1f)) { Text("Mostrar") }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { mostrarTaller() }, Modifier.fillMaxWidth()) { Text("Talleristas (Tabla)") }
        }
    }
}