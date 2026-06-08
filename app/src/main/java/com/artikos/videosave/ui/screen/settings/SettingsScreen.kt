package com.artikos.videosave.ui.screen.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.artikos.videosave.ui.theme.*

const val PREFS_NAME = "videosave_prefs"
const val KEY_RAPIDAPI = "rapidapi_key"

fun getRapidApiKey(context: Context): String {
    return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_RAPIDAPI, "") ?: ""
}

fun saveRapidApiKey(context: Context, key: String) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putString(KEY_RAPIDAPI, key).apply()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    var apiKey by remember { mutableStateOf(getRapidApiKey(context)) }
    var saved by remember { mutableStateOf(false) }

    val apis = listOf(
        Triple("📘 Facebook", "Social Download All In One", "https://rapidapi.com/search/?term=social-download-all-in-one&sortBy=ByRelevance"),
        Triple("🎬 YouTube", "YTStream - Download YouTube Videos", "https://rapidapi.com/search/?term=ytstream-download-youtube-videos&sortBy=ByRelevance"),
        Triple("📸 Instagram", "Instagram Reels Downloader API", "https://rapidapi.com/search/?term=instagram-reels-downloader-api&sortBy=ByRelevance")
    )

    Scaffold(
        containerColor = DeepNavy,
        topBar = {
            TopAppBar(
                title = { Text("Configuración", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // Instrucciones
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardDark)
                    .border(1.dp, NeonAmber.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🚀 ¿Cómo configurar las descargas?",
                        fontWeight = FontWeight.Bold, color = NeonAmber, fontSize = 16.sp)
                    Text("Para descargar videos necesitas una API Key gratuita de RapidAPI:",
                        color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                    listOf(
                        "1. Ve a rapidapi.com y crea una cuenta gratuita",
                        "2. Suscríbete a las 3 APIs de abajo (plan Free)",
                        "3. Ve a cualquier API → pestaña 'Header' → copia el valor de 'X-RapidAPI-Key'",
                        "4. Pégala en el campo de abajo y guarda ✅"
                    ).forEach { Text("  $it", color = OnDarkVariant, fontSize = 13.sp) }
                }
            }

            // APIs requeridas
            Text("APIs requeridas (plan Free):", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
            apis.forEach { (plataforma, nombre, url) ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardDarker)
                        .border(1.dp, NeonPurple.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(plataforma, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                            Text(nombre, color = OnDarkVariant, fontSize = 12.sp)
                        }
                        IconButton(onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }) {
                            Icon(Icons.Default.OpenInBrowser, contentDescription = "Abrir en RapidAPI", tint = NeonMint)
                        }
                    }
                }
            }

            // Campo API Key
            Text("Tu API Key de RapidAPI:", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it; saved = false },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Pega aquí tu API Key...", color = OnDarkVariant) },
                label = { Text("X-RapidAPI-Key", color = NeonMint) },
                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = NeonMint) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonMint,
                    unfocusedBorderColor = DividerDark,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = NeonMint
                ),
                shape = RoundedCornerShape(12.dp),
                maxLines = 3
            )

            Button(
                onClick = { saveRapidApiKey(context, apiKey.trim()); saved = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (saved) NeonMint.copy(alpha = 0.8f) else NeonPurple
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (saved) "¡API Key guardada!" else "Guardar API Key", fontWeight = FontWeight.Bold)
            }

            if (apiKey.isBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NeonPink.copy(alpha = 0.1f))
                        .border(1.dp, NeonPink.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        "⚠️ Sin API Key las descargas de Facebook, YouTube e Instagram no funcionarán.",
                        color = NeonPink, fontSize = 13.sp
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
