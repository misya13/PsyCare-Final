package com.example.psycare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psycare.ui.theme.PsyCareTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val BASE_URL = "https://onlooker-cheer-riveting.ngrok-free.dev/psycare_api/"
private val Green = Color(0xFF21865B)
private val LightGreen = Color(0xFFE8F5ED)
private val DarkGreen = Color(0xFF104B36)

// ================= KONEKSI API =================

private fun postJson(endpoint: String, data: JSONObject): JSONObject {
    val connection = URL(BASE_URL + endpoint)
        .openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 15000
        connection.readTimeout = 15000
        connection.doOutput = true
        connection.setRequestProperty(
            "Content-Type",
            "application/json; charset=UTF-8"
        )
        connection.setRequestProperty("Accept", "application/json")

        connection.outputStream.use {
            it.write(data.toString().toByteArray(Charsets.UTF_8))
        }

        val code = connection.responseCode
        val stream = if (code in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val response = stream?.bufferedReader()?.use {
            it.readText()
        } ?: ""

        if (code !in 200..299) {
            throw Exception("Server HTTP $code: $response")
        }

        return JSONObject(response)
    } finally {
        connection.disconnect()
    }
}

private fun getJson(endpoint: String): JSONObject {
    val connection = URL(BASE_URL + endpoint)
        .openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "GET"
        connection.connectTimeout = 15000
        connection.readTimeout = 15000
        connection.setRequestProperty("Accept", "application/json")

        val code = connection.responseCode
        val stream = if (code in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val response = stream?.bufferedReader()?.use {
            it.readText()
        } ?: ""

        if (code !in 200..299) {
            throw Exception("Server HTTP $code: $response")
        }

        return JSONObject(response)
    } finally {
        connection.disconnect()
    }
}

data class ChatMessage(
    val nama: String,
    val role: String,
    val pesan: String,
    val waktu: String
)

// ================= MAIN ACTIVITY =================

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PsyCareTheme {

                var page by remember { mutableIntStateOf(0) }

                var userId by remember { mutableIntStateOf(0) }
                var paymentId by remember { mutableIntStateOf(0) }
                var userName by remember { mutableStateOf("") }
                var userEmail by remember { mutableStateOf("") }
                var userRole by remember { mutableStateOf("pasien") }
                var psychologistId by remember { mutableIntStateOf(0) }

                var consultationId by remember {
                    mutableIntStateOf(0)
                }

                BackHandler(enabled = page > 0) {
                    page = when (page) {
                        10 -> if (userRole == "psikolog") 15 else 5
                        11, 12, 13, 14 -> 5
                        5, 6, 7, 8, 9 -> 4
                        15 -> 2
                        3 -> 2
                        2 -> 1
                        else -> 0
                    }
                }

                // DASHBOARD PSIKOLOG
                @Composable
                fun DoctorDashboard() {
                    ScreenColumn {
                        Text(
                            "Dashboard Psikolog",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreen
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            "Selamat datang, $userName ♡",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreen
                        )

                        Spacer(Modifier.height(20.dp))

                        Card(
                            Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(Modifier.padding(18.dp)) {
                                Text(
                                    "♡ Konsultasi Pasien",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGreen
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "Dashboard untuk melihat konsultasi dan pesan dari pasien.",
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(Modifier.height(15.dp))

                        Card(
                            Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(Modifier.padding(18.dp)) {
                                Text(
                                    "Informasi Akun",
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGreen
                                )

                                Text("Nama: $userName", color = DarkGreen)
                                Text("Email: $userEmail", color = DarkGreen)
                                Text("ID Psikolog: $psychologistId", color = DarkGreen)
                            }
                        }

                        Spacer(Modifier.height(25.dp))

                        PrimaryButton("Keluar") {
                            userId = 0
                            userName = ""
                            userEmail = ""
                            userRole = "pasien"
                            psychologistId = 0
                            consultationId = 0
                            page = 2
                        }
                    }
                }

                when (page) {

                    0 -> SplashScreen {
                        page = 1
                    }

                    1 -> WelcomeScreen {
                        page = 2
                    }

                    2 -> LoginScreen(
                        onLoginSuccess = { id, name, email, role, psychId ->
                            userId = id
                            userName = name
                            userEmail = email
                            userRole = role
                            psychologistId = psychId

                            page = if (role == "psikolog") {
                                15
                            } else {
                                4
                            }
                        },
                        onRegister = {
                            page = 3
                        }
                    )

                    3 -> RegisterScreen {
                        page = 2
                    }

                    4 -> HomeScreen(userName) { selected ->
                        page = when (selected) {
                            0 -> 5
                            1 -> 6
                            2 -> 7
                            3 -> 8
                            else -> 9
                        }
                    }

                    5 -> ConsultationScreen(
                        onHome = { page = 4 },
                        onNewChat = { page = 14 },
                        onHistory = { page = 13 },
                        onVideo = { page = 11 },
                        onFace = { page = 12 }
                    )

                    6 -> TestScreen {
                        page = 4
                    }

                    7 -> ArticleScreen {
                        page = 4
                    }

                    8 -> MoodScreen(
                        userId = userId,
                        onHome = { page = 4 }
                    )

                    9 -> ProfileScreen(
                        userName,
                        userEmail
                    ) {
                        page = 4
                    }

                    10 -> ChatScreen(
                        userId = userId,
                        consultationId = consultationId,
                        onBack = {
                            page = if (userRole == "psikolog") 15 else 5
                        }
                    )

                    11 -> VideoCallScreen(
                        consultationId = consultationId,
                        onBack = {
                            page = if (userRole == "psikolog") 15 else 5
                        }
                    )

                    12 -> FaceToFaceScreen(
                        userId = userId,
                        onBack = { page = 5 },
                        onPayment = { id ->
                            consultationId = id
                            page = 16
                        }
                    )
                    13 -> HistoryScreen(
                        userId = userId,
                        onBack = { page = 5 },
                        onOpenChat = { id ->
                            consultationId = id
                            page = 10
                        }
                    )

                    14 -> NewConsultationScreen(
                        userId = userId,
                        onBack = { page = 5 },
                        onSuccess = { id ->
                            consultationId = id
                            page = 16
                        }
                    )
                    15 -> DoctorDashboardScreen(
                        psychologistId = psychologistId,
                        userName = userName,
                        userEmail = userEmail,
                        onOpenChat = { id ->
                            consultationId = id
                            page = 10
                        },
                        onVideoCall = { id ->
                            consultationId = id
                            page = 11
                        },
                        onLogout = {
                            userId = 0
                            userName = ""
                            userEmail = ""
                            userRole = "pasien"
                            psychologistId = 0
                            consultationId = 0
                            page = 2
                        }
                    )
                    16 -> PaymentScreen(
                        consultationId = consultationId,
                        onSuccess = {
                            page = 10
                        },
                        onBack = {
                            page = 5
                        }
                    )
                }
            }
        }
    }
}

// ================= KOMPONEN UMUM =================

@Composable
private fun ScreenColumn(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreen)
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        content = content
    )
}

@Composable
private fun PrimaryButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(25.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Green
        )
    ) {
        Text(
            text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun PageHeader(
    title: String,
    onBack: () -> Unit
) {
    TextButton(onClick = onBack) {
        Text(
            "← Kembali",
            color = Green,
            fontWeight = FontWeight.Bold
        )
    }

    Text(
        title,
        fontSize = 25.sp,
        fontWeight = FontWeight.Bold,
        color = DarkGreen
    )

    Spacer(Modifier.height(16.dp))
}

@Composable
private fun CenterScreen(
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(LightGreen),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            content = content
        )
    }
}

// ================= SPLASH SCREEN =================

@Composable
fun SplashScreen(onStart: () -> Unit) {
    CenterScreen {
        Text("♡", fontSize = 90.sp, color = Green)

        Text(
            "PsyCare",
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Peduli Pikiran,\nRaih Keseimbangan",
            fontSize = 18.sp,
            color = DarkGreen,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(45.dp))

        PrimaryButton("Mulai", onClick = onStart)

        Spacer(Modifier.height(20.dp))

        Text(
            "Teman perjalanan kesehatan mental Anda",
            fontSize = 12.sp,
            color = DarkGreen
        )
    }
}

// ================= WELCOME SCREEN =================

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    CenterScreen {
        Text("♡", fontSize = 75.sp, color = Green)

        Spacer(Modifier.height(20.dp))

        Text(
            "Selamat Datang di PsyCare",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(15.dp))

        Text(
            "Mari mulai perjalanan menjaga kesehatan mental Anda.",
            fontSize = 15.sp,
            color = DarkGreen,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(35.dp))

        PrimaryButton("Mulai", onClick = onStart)
    }
}

// ================= LOGIN SCREEN =================

@Composable
fun LoginScreen(
    onLoginSuccess: (Int, String, String, String, Int) -> Unit,
    onRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        Modifier
            .fillMaxSize()
            .background(LightGreen)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("♡", fontSize = 65.sp, color = Green)

        Text(
            "PsyCare",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Selamat Datang!",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Text(
            "Masuk untuk memulai perjalanan menjaga kesehatan mentalmu.",
            fontSize = 14.sp,
            color = DarkGreen,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(25.dp))

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    "Email",
                    color = DarkGreen,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        message = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Masukkan email kamu") },
                    singleLine = true
                )

                Spacer(Modifier.height(15.dp))

                Text(
                    "Password",
                    color = DarkGreen,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        message = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Masukkan password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )

                if (message.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        message,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.height(20.dp))

                PrimaryButton(
                    if (loading) "Memeriksa..." else "Masuk",
                    enabled = !loading
                ) {
                    if (email.isBlank() || password.isBlank()) {
                        message = "Email dan password wajib diisi."
                    } else {
                        loading = true
                        message = ""

                        scope.launch {
                            try {
                                val result = withContext(Dispatchers.IO) {
                                    val json = JSONObject().apply {
                                        put("email", email.trim())
                                        put("password", password)
                                    }

                                    postJson("login.php", json)
                                }

                                if (result.optBoolean("status")) {
                                    val data = result.optJSONObject("data")

                                    if (data == null) {
                                        message = "Data pengguna tidak ditemukan."
                                    } else {
                                        val id = data.optInt("id", 0)
                                        val name = data.optString("nama", "")
                                        val userEmail = data.optString("email", "")
                                        val role = data.optString("role", "pasien")
                                        val psychologistId =
                                            data.optInt("psychologist_id", 0)

                                        if (id > 0) {
                                            if (role == "pasien" ||
                                                (role == "psikolog" && psychologistId > 0)
                                            ) {
                                                onLoginSuccess(
                                                    id,
                                                    name,
                                                    userEmail,
                                                    role,
                                                    psychologistId
                                                )
                                            } else {
                                                message =
                                                    "Akun dokter belum terhubung dengan profil psikolog."
                                            }
                                        } else {
                                            message = "ID pengguna tidak valid."
                                        }
                                    }
                                } else {
                                    message = result.optString(
                                        "pesan",
                                        "Login gagal."
                                    )
                                }
                            } catch (e: Exception) {
                                message = "Gagal menghubungi server: ${e.message}"
                            } finally {
                                loading = false
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Belum punya akun?",
                        fontSize = 13.sp,
                        color = DarkGreen
                    )

                    TextButton(onClick = onRegister) {
                        Text("Daftar", color = Green)
                    }
                }
            }
        }
    }
}

// ================= REGISTER SCREEN =================

@Composable
fun RegisterScreen(onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    ScreenColumn {
        PageHeader("Buat Akun PsyCare", onBack)

        OutlinedTextField(
            name,
            { name = it },
            label = { Text("Nama lengkap") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            email,
            { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            password,
            { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(18.dp))

        PrimaryButton(
            if (loading) "Mendaftarkan..." else "Daftar",
            enabled = !loading
        ) {
            if (name.isBlank() || email.isBlank() || password.isBlank()) {
                message = "Lengkapi semua data terlebih dahulu."
            } else {
                loading = true
                message = ""

                scope.launch {
                    try {
                        val result = withContext(Dispatchers.IO) {
                            val json = JSONObject().apply {
                                put("nama", name.trim())
                                put("email", email.trim())
                                put("password", password)
                            }

                            postJson("register.php", json)
                        }

                        val success = result.optBoolean(
                            "status",
                            result.optBoolean("success", false)
                        )

                        message = result.optString(
                            "pesan",
                            result.optString(
                                "message",
                                "Pendaftaran selesai."
                            )
                        )

                        if (success) {
                            name = ""
                            email = ""
                            password = ""
                        }

                    } catch (e: Exception) {
                        message = "Pendaftaran gagal: ${e.message}"
                    } finally {
                        loading = false
                    }
                }
            }
        }

        if (message.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(message, color = DarkGreen)
        }

        TextButton(onClick = onBack) {
            Text("Kembali ke Login", color = Green)
        }
    }
}

// ================= HOME SCREEN =================

@Composable
fun HomeScreen(
    userName: String,
    onOpen: (Int) -> Unit
) {
    ScreenColumn {
        Text(
            "Halo, ${userName.ifBlank { "Selamat Datang" }}! ♡",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Bagaimana perasaanmu hari ini?",
            color = DarkGreen,
            fontSize = 15.sp
        )

        Spacer(Modifier.height(22.dp))

        HomeMenu(
            "♡",
            "Konsultasi Psikologi",
            "Chat, video call, atau tatap muka"
        ) {
            onOpen(0)
        }

        HomeMenu(
            "☺",
            "Tes Kesehatan Mental",
            "Kenali perasaanmu melalui pertanyaan sederhana"
        ) {
            onOpen(1)
        }

        HomeMenu(
            "▤",
            "Artikel Kesehatan Mental",
            "Baca informasi dan tips kesehatan"
        ) {
            onOpen(2)
        }

        HomeMenu(
            "☀",
            "Catatan Suasana Hati",
            "Catat perasaanmu setiap hari"
        ) {
            onOpen(3)
        }

        HomeMenu(
            "♙",
            "Profil Pengguna",
            "Lihat informasi akunmu"
        ) {
            onOpen(4)
        }
    }
}

@Composable
fun HomeMenu(
    icon: String,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 30.sp, color = Green)

            Spacer(Modifier.width(15.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen,
                    fontSize = 16.sp
                )

                Text(
                    description,
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            Text("›", fontSize = 28.sp, color = Green)
        }
    }
}

// ================= MENU KONSULTASI =================

@Composable
fun ConsultationScreen(
    onHome: () -> Unit,
    onNewChat: () -> Unit,
    onHistory: () -> Unit,
    onVideo: () -> Unit,
    onFace: () -> Unit
) {
    ScreenColumn {
        PageHeader("Konsultasi Psikologi", onHome)

        Text(
            "Pilih layanan konsultasi yang kamu inginkan.",
            color = DarkGreen,
            fontSize = 16.sp
        )

        Spacer(Modifier.height(15.dp))

        ConsultationCard(
            "💬",
            "Mulai Konsultasi Baru",
            "Buat ruang chat baru dengan psikolog",
            onNewChat
        )

        ConsultationCard(
            "📋",
            "Riwayat Konsultasi",
            "Lihat dan buka percakapan sebelumnya",
            onHistory
        )

        ConsultationCard(
            "📹",
            "Video Call",
            "Konsultasi melalui panggilan video",
            onVideo
        )

        ConsultationCard(
            "🤝",
            "Tatap Muka",
            "Konsultasi bertemu langsung",
            onFace
        )
    }
}

@Composable
fun ConsultationCard(
    icon: String,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 35.sp)

            Spacer(Modifier.width(15.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Text(
                    description,
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            Text("›", fontSize = 28.sp, color = Green)
        }
    }
}

// ================= KONSULTASI BARU =================

@Composable
fun NewConsultationScreen(
    userId: Int,
    onBack: () -> Unit,
    onSuccess: (Int) -> Unit
) {
    var keluhan by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    ScreenColumn {
        PageHeader("Konsultasi Baru", onBack)

        Text(
            "Psikolog: Dr. Andini Putri",
            color = DarkGreen,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Metode konsultasi: Chat Online",
            color = Green
        )

        Spacer(Modifier.height(15.dp))

        OutlinedTextField(
            value = keluhan,
            onValueChange = {
                keluhan = it
                message = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Ceritakan keluhanmu") },
            placeholder = {
                Text("Tuliskan hal yang ingin kamu konsultasikan...")
            },
            minLines = 4
        )

        Spacer(Modifier.height(15.dp))

        PrimaryButton(
            text = if (loading) "Membuat konsultasi..."
            else "Mulai Chat",
            enabled = !loading
        ) {
            if (userId <= 0) {
                message = "Silakan login kembali."
            } else if (keluhan.isBlank()) {
                message = "Keluhan harus diisi terlebih dahulu."
            } else {
                loading = true
                message = ""

                scope.launch {
                    try {
                        val jadwal = withContext(Dispatchers.IO) {
                            SimpleDateFormat(
                                "yyyy-MM-dd HH:mm:ss",
                                Locale.getDefault()
                            ).format(Date())
                        }

                        val json = JSONObject().apply {
                            put("user_id", userId)
                            put("psychologist_id", 1)
                            put("jenis", "online")
                            put("jadwal", jadwal)
                            put("keluhan", keluhan.trim())
                        }

                        val result = withContext(Dispatchers.IO) {
                            postJson("tambah_konsultasi.php", json)
                        }

                        if (result.optBoolean("success")) {
                            val id = result.optInt("id", 0)

                            if (id > 0) {
                                onSuccess(id)
                            } else {
                                message = "ID konsultasi tidak ditemukan."
                            }
                        } else {
                            message = result.optString(
                                "message",
                                "Gagal membuat konsultasi."
                            )
                        }

                    } catch (e: Exception) {
                        message = "Gagal membuat konsultasi: ${e.message}"
                    } finally {
                        loading = false
                    }
                }
            }
        }

        if (message.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(message, color = Color.Red)
        }
    }
}
// ================= RIWAYAT KONSULTASI =================

@Composable
fun HistoryScreen(
    userId: Int,
    onBack: () -> Unit,
    onOpenChat: (Int) -> Unit
) {
    var consultations by remember {
        mutableStateOf<List<JSONObject>>(emptyList())
    }

    var message by remember {
        mutableStateOf("Memuat riwayat...")
    }

    var loading by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(userId) {
        try {
            val result = withContext(Dispatchers.IO) {
                getJson("riwayat_konsultasi.php?user_id=$userId")
            }

            if (result.optBoolean("success")) {
                val data = result.optJSONArray("data") ?: JSONArray()
                val list = mutableListOf<JSONObject>()

                for (i in 0 until data.length()) {
                    list.add(data.getJSONObject(i))
                }

                consultations = list

                message = if (list.isEmpty()) {
                    "Belum ada riwayat konsultasi."
                } else {
                    ""
                }
            } else {
                message = result.optString(
                    "message",
                    "Gagal mengambil riwayat."
                )
            }

        } catch (e: Exception) {
            message = "Gagal mengambil riwayat: ${e.message}"
        } finally {
            loading = false
        }
    }

    ScreenColumn {
        PageHeader("Riwayat Konsultasi", onBack)

        if (loading || consultations.isEmpty()) {
            Text(message, color = DarkGreen)
        }

        consultations.forEach { item ->
            val id = item.optInt("id")
            val jenis = item.optString("jenis")
            val jadwal = item.optString("jadwal")
            val keluhan = item.optString("keluhan")
            val status = item.optString("status")

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 7.dp)
                    .clickable {
                        if (id > 0) {
                            onOpenChat(id)
                        }
                    },
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Konsultasi #$id",
                        color = DarkGreen,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(5.dp))

                    Text("Metode: $jenis", color = Green)
                    Text("Tanggal: $jadwal", color = Color.Gray)
                    Text("Keluhan: $keluhan", color = DarkGreen)
                    Text("Status: $status", color = Color.Gray)

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Buka Percakapan →",
                        color = Green,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ================= CHAT PSIKOLOG =================

@Composable
fun ChatScreen(
    userId: Int,
    consultationId: Int,
    onBack: () -> Unit
) {
    var message by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val messages = remember(consultationId) {
        mutableStateListOf<ChatMessage>()
    }

    val scope = rememberCoroutineScope()

    suspend fun loadMessages() {
        try {
            val result = withContext(Dispatchers.IO) {
                getJson(
                    "ambil_pesan.php?consultation_id=$consultationId"
                )
            }

            if (result.optBoolean("success")) {
                val data = result.optJSONArray("data") ?: JSONArray()
                val updatedMessages = mutableListOf<ChatMessage>()

                for (i in 0 until data.length()) {
                    val item = data.getJSONObject(i)

                    updatedMessages.add(
                        ChatMessage(
                            nama = item.optString("nama_pengirim"),
                            role = item.optString("role_pengirim"),
                            pesan = item.optString("pesan"),
                            waktu = item.optString("waktu")
                        )
                    )
                }

                messages.clear()
                messages.addAll(updatedMessages)
                status = ""
            } else {
                status = result.optString(
                    "message",
                    "Gagal mengambil pesan."
                )
            }

        } catch (e: Exception) {
            status = "Gagal mengambil pesan: ${e.message}"
        }
    }

    LaunchedEffect(userId, consultationId) {
        while (true) {
            loadMessages()
            delay(5000)
        }
    }

    ScreenColumn {
        PageHeader("Chat Psikolog", onBack)

        Text(
            "Psikolog PsyCare - Dr. Andini Putri",
            color = DarkGreen,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Nomor konsultasi: #$consultationId",
            color = Green,
            fontSize = 12.sp
        )

        Text(
            "Pesan tersimpan di database PsyCare",
            color = Green,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(15.dp))

        if (messages.isEmpty()) {
            Text(
                "Belum ada pesan. Silakan mulai percakapan.",
                color = DarkGreen
            )
        }

        messages.forEach { msg ->
            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (msg.role == "pasien") {
                        LightGreen
                    } else {
                        Color.White
                    }
                )
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        msg.nama,
                        color = Green,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )

                    Text(
                        msg.pesan,
                        color = DarkGreen
                    )

                    Text(
                        msg.waktu,
                        color = Color.Gray,
                        fontSize = 10.sp
                    )
                }
            }
        }

        if (status.isNotBlank()) {
            Text(
                status,
                color = Color.Red,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Tulis pesan...") },
            minLines = 2
        )

        Spacer(Modifier.height(10.dp))

        PrimaryButton(
            text = if (loading) "Mengirim..." else "Kirim Pesan",
            enabled = !loading && message.isNotBlank()
        ) {
            if (userId > 0 && consultationId > 0 && message.isNotBlank()) {
                loading = true
                status = ""

                scope.launch {
                    try {
                        val result = withContext(Dispatchers.IO) {
                            val json = JSONObject().apply {
                                put("consultation_id", consultationId)
                                put("sender_id", userId)
                                put("pesan", message.trim())
                            }

                            postJson("kirim_pesan.php", json)
                        }

                        if (result.optBoolean("success")) {
                            message = ""
                            status = "Pesan berhasil dikirim."
                            loadMessages()
                        } else {
                            status = result.optString(
                                "message",
                                "Pesan gagal dikirim."
                            )
                        }

                    } catch (e: Exception) {
                        status = "Gagal mengirim pesan: ${e.message}"
                    } finally {
                        loading = false
                    }
                }
            } else {
                status = "Data pengguna atau konsultasi tidak valid."
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            "Pesan dan balasan diperbarui otomatis setiap 5 detik.",
            color = Color.Gray,
            fontSize = 11.sp
        )
    }
}

// ================= VIDEO CALL DEMO =================


@Composable
fun VideoCallScreen(
    consultationId: Int,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as? android.app.Activity
    var message by remember { mutableStateOf("") }

    ScreenColumn {
        PageHeader("Video Call PsyCare", onBack)

        Spacer(Modifier.height(16.dp))

        if (consultationId <= 0) {
            Text(
                "Pilih konsultasi terlebih dahulu.",
                color = Color.Red
            )
        } else {
            Text(
                "Ruang Konsultasi #$consultationId",
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            Spacer(Modifier.height(12.dp))

            Text(
                "Tekan tombol di bawah untuk memulai konsultasi video bersama psikolog."
            )

            Spacer(Modifier.height(20.dp))

            PrimaryButton("Mulai Video Call") {
                if (activity == null) {
                    message = "Tidak dapat membuka video call."
                } else {
                    try {
                        val options =
                            org.jitsi.meet.sdk.JitsiMeetConferenceOptions.Builder()
                                .setServerURL(
                                    java.net.URL("https://meet.jit.si")
                                )
                                .setRoom("PsyCareKonsultasi$consultationId")
                                .setAudioMuted(false)
                                .setVideoMuted(false)
                                .setFeatureFlag(
                                    "welcomepage.enabled",
                                    false
                                )
                                .build()

                        org.jitsi.meet.sdk.JitsiMeetActivity.launch(
                            activity,
                            options
                        )
                    } catch (e: Exception) {
                        message = "Video call gagal dibuka: ${e.message}"
                    }
                }
            }

            if (message.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(message, color = Color.Red)
            }
        }
    }
}

// ================= TES KESEHATAN MENTAL =================

@Composable
fun TestScreen(onHome: () -> Unit) {
    var answer by remember { mutableStateOf("") }
    var result by remember { mutableStateOf(false) }

    ScreenColumn {
        PageHeader("Tes Kesehatan Mental", onHome)

        Text(
            "Bagaimana perasaanmu akhir-akhir ini?",
            fontSize = 17.sp,
            color = DarkGreen
        )

        Spacer(Modifier.height(12.dp))

        listOf(
            "Sangat baik",
            "Cukup baik",
            "Sering merasa cemas",
            "Sering merasa sedih"
        ).forEach { option ->
            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clickable {
                        answer = option
                        result = false
                    },
                colors = CardDefaults.cardColors(
                    containerColor = if (answer == option) {
                        Color(0xFFD0E9D9)
                    } else {
                        Color.White
                    }
                )
            ) {
                Text(
                    option,
                    Modifier.padding(18.dp),
                    color = DarkGreen
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        PrimaryButton("Lihat Jawaban") {
            result = answer.isNotBlank()
        }

        if (result) {
            Spacer(Modifier.height(12.dp))

            Text(
                "Terima kasih sudah mengisi. Jawabanmu: $answer",
                color = DarkGreen
            )

            Text(
                "Ini hanya refleksi sederhana, bukan diagnosis medis.",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}

// ================= ARTIKEL =================

@Composable
fun ArticleScreen(onHome: () -> Unit) {
    ScreenColumn {
        PageHeader("Artikel Kesehatan Mental", onHome)

        ArticleCard(
            "Pentingnya Menjaga Kesehatan Mental",
            "Kesehatan mental membantu kita mengelola emosi, menghadapi tekanan, dan menjalani aktivitas sehari-hari."
        )

        ArticleCard(
            "Cara Mengelola Stres",
            "Cobalah istirahat cukup, melakukan aktivitas yang disukai, mengatur waktu, dan bercerita kepada orang terpercaya."
        )

        ArticleCard(
            "Pentingnya Istirahat",
            "Tidur yang cukup membantu tubuh dan pikiran memulihkan energi."
        )
    }
}

@Composable
fun ArticleCard(
    title: String,
    description: String
) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            Spacer(Modifier.height(8.dp))

            Text(description, color = Color.DarkGray)
        }
    }
}

// ================= CATATAN SUASANA HATI =================

@Composable
fun MoodScreen(
    userId: Int,
    onHome: () -> Unit
) {
    var mood by remember { mutableStateOf("Senang") }
    var note by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    ScreenColumn {
        TextButton(onClick = onHome) {
            Text(
                "← Kembali ke Beranda",
                color = Green,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            "Catatan Suasana Hati",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(Modifier.height(16.dp))

        Text(
            "Bagaimana perasaanmu hari ini?",
            fontSize = 17.sp,
            color = DarkGreen
        )

        Spacer(Modifier.height(10.dp))

        listOf("Senang", "Sedih", "Cemas", "Marah", "Tenang").forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { mood = option }
                    .padding(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = mood == option,
                    onClick = { mood = option }
                )

                Text(option, color = DarkGreen)
            }
        }

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = note,
            onValueChange = {
                note = it
                message = ""
            },
            label = { Text("Ceritakan perasaanmu hari ini") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(Modifier.height(15.dp))

        PrimaryButton(
            text = if (loading) "Menyimpan..." else "Simpan Catatan",
            enabled = !loading
        ) {
            if (userId <= 0) {
                message = "ID pengguna tidak ditemukan. Silakan login kembali."
            } else if (note.isBlank()) {
                message = "Catatan tidak boleh kosong."
            } else {
                loading = true
                message = ""

                scope.launch {
                    try {
                        val result = withContext(Dispatchers.IO) {
                            val json = JSONObject().apply {
                                put("user_id", userId)
                                put("mood", mood)
                                put("catatan", note.trim())
                            }

                            postJson("tambah_mood.php", json)
                        }

                        if (result.optBoolean("success")) {
                            message = result.optString(
                                "message",
                                "Catatan berhasil disimpan."
                            )
                            note = ""
                        } else {
                            message = result.optString(
                                "message",
                                "Gagal menyimpan catatan."
                            )
                        }

                    } catch (e: Exception) {
                        message = "ERROR: ${e.message}"
                    } finally {
                        loading = false
                    }
                }
            }
        }

        if (message.isNotBlank()) {
            Spacer(Modifier.height(12.dp))

            Text(
                text = message,
                color = if (message.contains("berhasil", true)) {
                    Green
                } else {
                    Color.Red
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ================= PROFIL PENGGUNA =================

@Composable
fun ProfileScreen(
    userName: String,
    userEmail: String,
    onHome: () -> Unit
) {
    ScreenColumn {
        PageHeader("Profil Pengguna", onHome)

        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("♙", fontSize = 65.sp, color = Green)

                Text(
                    userName.ifBlank { "Pengguna PsyCare" },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Spacer(Modifier.height(15.dp))

                Text("Nama: $userName", color = DarkGreen)
                Text("Email: $userEmail", color = DarkGreen)
                Text("Aplikasi: PsyCare", color = DarkGreen)
            }
        }
    }
}

// ================= DASHBOARD PSIKOLOG =================

@Composable
fun DoctorDashboardScreen(
    psychologistId: Int,
    userName: String,
    userEmail: String,
    onOpenChat: (Int) -> Unit,
    onVideoCall: (Int) -> Unit,
    onLogout: () -> Unit
) {
    var consultations by remember {
        mutableStateOf<List<JSONObject>>(emptyList())
    }

    var message by remember {
        mutableStateOf("Memuat konsultasi pasien...")
    }

    var loading by remember {
        mutableStateOf(true)
    }

    var refreshKey by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(psychologistId, refreshKey) {
        loading = true

        if (psychologistId <= 0) {
            message = "ID psikolog tidak valid. Periksa hubungan akun psikolog di database."
            consultations = emptyList()
            loading = false
            return@LaunchedEffect
        }

        try {
            val result = withContext(Dispatchers.IO) {
                getJson(
                    "daftar_konsultasi_psikolog.php?psychologist_id=$psychologistId"
                )
            }

            if (result.optBoolean("success")) {
                val data = result.optJSONArray("data") ?: JSONArray()
                val list = mutableListOf<JSONObject>()

                for (i in 0 until data.length()) {
                    list.add(data.getJSONObject(i))
                }

                consultations = list

                message = if (list.isEmpty()) {
                    "Belum ada konsultasi pasien."
                } else {
                    ""
                }
            } else {
                message = result.optString(
                    "message",
                    "Gagal mengambil konsultasi pasien."
                )
                consultations = emptyList()
            }
        } catch (e: Exception) {
            message = "Gagal menghubungi server: ${e.message}"
            consultations = emptyList()
        } finally {
            loading = false
        }
    }

    ScreenColumn {
        Text(
            "Dashboard Psikolog",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Selamat datang, $userName ♡",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    "Informasi Akun",
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Spacer(Modifier.height(8.dp))

                Text("Nama: $userName", color = DarkGreen)
                Text("Email: $userEmail", color = DarkGreen)
                Text("ID Psikolog: $psychologistId", color = DarkGreen)
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Daftar Konsultasi Pasien",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(Modifier.height(10.dp))

        PrimaryButton(
            text = if (loading) "Memuat..." else "Muat Ulang Konsultasi",
            enabled = !loading
        ) {
            refreshKey++
        }

        Spacer(Modifier.height(12.dp))

        if (loading) {
            CircularProgressIndicator(color = Green)
        } else if (consultations.isEmpty()) {
            Text(message, color = DarkGreen)
        }

        consultations.forEach { item ->
            val id = item.optInt("id")
            val nama = item.optString("nama_pasien")
            val email = item.optString("email_pasien")
            val keluhan = item.optString("keluhan")
            val jadwal = item.optString("jadwal")
            val status = item.optString("status")

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 7.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Konsultasi #$id",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = DarkGreen
                    )

                    Spacer(Modifier.height(8.dp))

                    Text("Pasien: $nama", color = DarkGreen)
                    Text("Email: $email", color = Color.Gray)
                    Text("Keluhan: $keluhan", color = DarkGreen)
                    Text("Tanggal: $jadwal", color = Color.Gray)
                    Text("Status: $status", color = Green)

                    Spacer(Modifier.height(12.dp))

                    PrimaryButton("Buka Chat Pasien") {
                        if (id > 0) {
                            onOpenChat(id)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    PrimaryButton("Video Call Pasien") {
                        if (id > 0) {
                            onVideoCall(id)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(25.dp))

        PrimaryButton(
            text = "Keluar",
            onClick = onLogout
        )
    }
}

@Composable
fun FaceToFaceScreen(
    userId: Int,
    onBack: () -> Unit,
    onPayment: (Int) -> Unit
) {
    var selectedTime by remember { mutableStateOf("09.00") }
    var booked by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var consultationId by remember { mutableIntStateOf(0) }

    val scope = rememberCoroutineScope()

    ScreenColumn {
        PageHeader("Konsultasi Tatap Muka", onBack)

        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("♡", fontSize = 45.sp, color = Green)

                Text(
                    "Psikolog PsyCare",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Text(
                    "Layanan konsultasi secara langsung dengan psikolog.",
                    color = Color.Gray
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    "Psikolog: Dr. Andini Putri",
                    color = DarkGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Pilih jadwal konsultasi",
            color = DarkGreen,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
        )

        Spacer(Modifier.height(8.dp))

        listOf("09.00", "11.00", "13.00", "15.00").forEach { time ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedTime = time
                        booked = false
                        message = ""
                    }
                    .padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedTime == time,
                    onClick = {
                        selectedTime = time
                        booked = false
                        message = ""
                    },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = Green
                    )
                )

                Text("$time WIB", color = DarkGreen)
            }
        }

        Spacer(Modifier.height(15.dp))

        PrimaryButton(
            text = if (loading) "Mengirim Pemesanan..."
            else "Pesan Jadwal Konsultasi",
            enabled = !loading && !booked
        ) {
            if (userId <= 0) {
                message = "Silakan login kembali."
            } else {
                loading = true
                message = ""

                scope.launch {
                    try {
                        val tanggal = withContext(Dispatchers.IO) {
                            SimpleDateFormat(
                                "yyyy-MM-dd",
                                Locale.getDefault()
                            ).format(Date())
                        }

                        val jadwal = "$tanggal ${selectedTime.replace(".", ":")}:00"

                        val json = JSONObject().apply {
                            put("user_id", userId)
                            put("psychologist_id", 1)
                            put("jenis", "offline")
                            put("jadwal", jadwal)
                            put(
                                "keluhan",
                                "Pemesanan konsultasi tatap muka"
                            )
                        }

                        val result = withContext(Dispatchers.IO) {
                            postJson("tambah_konsultasi.php", json)
                        }

                        if (result.optBoolean("success")) {
                            consultationId = result.optInt("id", 0)

                            if (consultationId > 0) {
                                booked = true
                                onPayment(consultationId)
                            } else {
                                message = "ID konsultasi tidak ditemukan."
                            }
                        } else {
                            message = result.optString(
                                "message",
                                "Pemesanan gagal. Silakan coba lagi."
                            )
                        }

                    } catch (e: Exception) {
                        message = "Gagal mengirim pemesanan: ${e.message}"
                    } finally {
                        loading = false
                    }
                }
            }
        }

        if (message.isNotBlank()) {
            Spacer(Modifier.height(15.dp))

            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(15.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        message,
                        color = if (booked) Green else Color.Red,
                        fontWeight = FontWeight.Bold
                    )

                    if (booked) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Nomor konsultasi: #$consultationId",
                            color = DarkGreen
                        )
                        Text(
                            "Jadwal: $selectedTime WIB",
                            color = DarkGreen
                        )
                        Text(
                            "Status: Menunggu konfirmasi psikolog",
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun PaymentScreen(
    consultationId: Int,
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var selectedMethod by remember {
        mutableStateOf("QRIS")
    }

    var message by remember {
        mutableStateOf("")
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var showConfirmDialog by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    // Data QR demo PsyCare
    val qrData = """
        PSYCARE DEMO PAYMENT
        Merchant: PsyCare
        Consultation ID: $consultationId
        Amount: Rp75000
        Method: QRIS DEMO
        Status: MENUNGGU PEMBAYARAN
    """.trimIndent()

    val qrBitmap = remember(consultationId) {
        generateDemoQr(qrData)
    }

    ScreenColumn {
        PageHeader("Pembayaran Konsultasi", onBack)

        Text(
            "Rincian Pembayaran",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = LightGreen
            )
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Nomor konsultasi: #$consultationId")
                Spacer(Modifier.height(8.dp))
                Text("Biaya konsultasi")
                Text(
                    "Rp75.000",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "Pilih Metode Pembayaran",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        listOf(
            "QRIS",
            "Transfer Bank",
            "E-Wallet",
            "Bayar di Tempat"
        ).forEach { method ->
            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clickable {
                        selectedMethod = method
                        message = ""
                    },
                colors = CardDefaults.cardColors(
                    containerColor =
                        if (selectedMethod == method)
                            LightGreen else Color.White
                )
            ) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedMethod == method,
                        onClick = {
                            selectedMethod = method
                            message = ""
                        }
                    )

                    Text(
                        method,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // TAMPILAN QR DEMO
        if (selectedMethod == "QRIS") {
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "QRIS DEMO PSYCARE",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )

                    Spacer(Modifier.height(12.dp))

                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "QR Pembayaran Demo PsyCare",
                        modifier = Modifier.size(230.dp)
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Rp75.000",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )

                    Text(
                        "Pindai menggunakan kamera untuk melihat data demo",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "STATUS: MENUNGGU PEMBAYARAN",
                        fontSize = 12.sp,
                        color = Color(0xFFE69500),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (selectedMethod == "Transfer Bank") {
            Card(
                Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Transfer Bank BCA")
                    Text(
                        "Nomor rekening demo: 1234567890"
                    )
                    Text("Atas nama: PsyCare Demo")
                }
            }
        }

        if (selectedMethod == "E-Wallet") {
            Card(
                Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("E-Wallet Demo")
                    Text("DANA / OVO")
                    Text("Nomor demo: 081234567890")
                }
            }
        }

        if (selectedMethod == "Bayar di Tempat") {
            Card(
                Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Pembayaran dilakukan langsung di tempat konsultasi."
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            "Pembayaran ini merupakan simulasi untuk demonstrasi aplikasi PsyCare. Tidak ada uang sungguhan yang ditransfer.",
            color = Color.Gray,
            fontSize = 12.sp
        )

        if (message.isNotBlank()) {
            Text(
                message,
                color = Color.Red
            )
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (consultationId <= 0) {
                    message = "Nomor konsultasi tidak valid"
                } else {
                    showConfirmDialog = true
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
        ) {
            Text(
                if (loading) "Memproses..."
                else "Konfirmasi Pembayaran"
            )
        }
    }

    // KONFIRMASI PEMBAYARAN
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = {
                showConfirmDialog = false
            },
            title = {
                Text("Konfirmasi Pembayaran")
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menyelesaikan pembayaran sebesar Rp75.000 melalui $selectedMethod? Ini merupakan pembayaran simulasi dan tidak ada uang sungguhan yang ditransfer."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmDialog = false

                        scope.launch {
                            loading = true
                            message = ""

                            try {
                                val data = JSONObject().apply {
                                    put("consultation_id", consultationId)
                                    put("metode", selectedMethod)
                                    put("jumlah", 75000)
                                }

                                val response = withContext(Dispatchers.IO) {
                                    postJson(
                                        "buat_pembayaran.php",
                                        data
                                    )
                                }

                                if (response.optBoolean("success")) {
                                    val id = response.optInt("payment_id")

                                    if (id <= 0) {
                                        message = "ID pembayaran tidak valid"
                                    } else {
                                        val confirmData = JSONObject().apply {
                                            put("payment_id", id)
                                        }

                                        val confirmResponse =
                                            withContext(Dispatchers.IO) {
                                                postJson(
                                                    "konfirmasi_pembayaran.php",
                                                    confirmData
                                                )
                                            }

                                        if (confirmResponse.optBoolean("success")) {
                                            onSuccess()
                                        } else {
                                            message = confirmResponse.optString(
                                                "message",
                                                "Gagal mengonfirmasi pembayaran"
                                            )
                                        }
                                    }
                                } else {
                                    message = response.optString(
                                        "message",
                                        "Gagal membuat pembayaran"
                                    )
                                }
                            } catch (e: Exception) {
                                message = "Terjadi kesalahan: ${e.message}"
                            } finally {
                                loading = false
                            }
                        }
                    }
                ) {
                    Text("Ya, Konfirmasi")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showConfirmDialog = false
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

// FUNGSI PEMBUAT QR DEMO
fun generateDemoQr(text: String): android.graphics.Bitmap {
    val writer = com.google.zxing.qrcode.QRCodeWriter()

    val matrix = writer.encode(
        text,
        com.google.zxing.BarcodeFormat.QR_CODE,
        500,
        500
    )

    val bitmap = android.graphics.Bitmap.createBitmap(
        500,
        500,
        android.graphics.Bitmap.Config.RGB_565
    )

    for (x in 0 until 500) {
        for (y in 0 until 500) {
            bitmap.setPixel(
                x,
                y,
                if (matrix[x, y])
                    android.graphics.Color.BLACK
                else
                    android.graphics.Color.WHITE
            )
        }
    }

    return bitmap
}