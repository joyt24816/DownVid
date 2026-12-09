package com.joyt.downvid

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.URLUtil
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF172033)
private val Blue = Color(0xFF3267E8)
private val Pale = Color(0xFFF4F7FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DownVidScreen(this) }
    }
}

@Composable
private fun DownVidScreen(context: Context) {
    var url by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("الصق رابط ملف الفيديو المباشر للبدء") }
    var success by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue,
            background = Pale,
            surface = Color.White,
            onBackground = Ink,
            onSurface = Ink
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Pale) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(28.dp))
                Box(
                    modifier = Modifier.size(76.dp).background(Blue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.VideoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text("DownVid", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Text("نزّل فيديوهاتك بسهولة", fontSize = 15.sp, color = Color(0xFF68748A))
                Spacer(Modifier.height(34.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text("رابط الفيديو", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = url,
                            onValueChange = { url = it; message = "راجع الرابط ثم اضغط تحميل"; success = false },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("https://example.com/video.mp4") },
                            leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                val cleaned = url.trim()
                                val parsed = runCatching { Uri.parse(cleaned) }.getOrNull()
                                if (parsed == null || parsed.scheme !in listOf("http", "https") || parsed.host.isNullOrBlank()) {
                                    message = "اكتب رابطاً صحيحاً يبدأ بـ https:// أو http://"
                                    success = false
                                } else {
                                    runCatching {
                                        val request = DownloadManager.Request(parsed)
                                            .setTitle(URLUtil.guessFileName(cleaned, null, "video/mp4"))
                                            .setDescription("جارٍ تنزيل الفيديو باستخدام DownVid")
                                            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                            .setAllowedOverMetered(true)
                                            .setAllowedOverRoaming(false)
                                            .setDestinationInExternalPublicDir(
                                                Environment.DIRECTORY_DOWNLOADS,
                                                URLUtil.guessFileName(cleaned, null, "video.mp4")
                                            )
                                        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                        manager.enqueue(request)
                                    }.onSuccess {
                                        message = "بدأ التنزيل. ستجد الملف في مجلد Downloads."
                                        success = true
                                    }.onFailure {
                                        message = "تعذر بدء التنزيل. تأكد من الرابط واتصال الإنترنت."
                                        success = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("تحميل الفيديو", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (success) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF18864B), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(message, color = if (success) Color(0xFF18864B) else Color(0xFF68748A), fontSize = 13.sp)
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF0FF))
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text("طريقة الاستخدام", fontWeight = FontWeight.Bold, color = Ink, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("١. انسخ رابط ملف الفيديو المباشر.\n٢. الصقه في الخانة واضغط تحميل.\n٣. تابع التنزيل من إشعارات الهاتف.", color = Color(0xFF46536B), lineHeight = 23.sp)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "ملاحظة: يعمل مع روابط ملفات الفيديو المباشرة التي تملك حق تنزيلها. روابط صفحات YouTube وTikTok وغيرها لا تتحول تلقائياً إلى ملفات فيديو.",
                    color = Color(0xFF7A8496),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
