package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.MainViewModel
import com.startapp.sdk.adsbase.adlisteners.VideoListener
import com.startapp.sdk.adsbase.StartAppAd
import kotlinx.coroutines.delay

@Composable
fun RemoveAdsScreen(
    viewModel: MainViewModel,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val isAdFree = viewModel.isAdFree
    val adFreeExpiry by viewModel.adFreeExpiry.collectAsState()
    
    var timeRemainingText by remember { mutableStateOf("") }
    var isLoadingAd by remember { mutableStateOf(false) }
    var adsWatched by remember { mutableStateOf(0) }
    val requiredAds = 2

    // Helper to format remaining time
    fun formatRemainingTime(expiry: Long): String {
        val diff = expiry - System.currentTimeMillis()
        if (diff <= 0) return "انتهت فترة الحماية"
        val hours = (diff / (1000 * 60 * 60)).toInt()
        val mins = ((diff / (1000 * 60)) % 60).toInt()
        val secs = ((diff / 1000) % 60).toInt()
        return String.format("%02d:%02d:%02d", hours, mins, secs)
    }

    LaunchedEffect(adFreeExpiry) {
        while (true) {
            if (adFreeExpiry > System.currentTimeMillis()) {
                timeRemainingText = formatRemainingTime(adFreeExpiry)
            } else {
                timeRemainingText = "انتهت فترة الحماية من الإعلانات"
            }
            delay(1000)
        }
    }

    fun playRewardVideo() {
        if (isLoadingAd) return
        isLoadingAd = true
        
        val startAppAd = StartAppAd(context)
        startAppAd.setVideoListener(object : VideoListener {
            override fun onVideoCompleted() {
                adsWatched++
                if (adsWatched >= requiredAds) {
                    viewModel.grantAdFreeHours(24)
                    adsWatched = 0 // Reset
                    isLoadingAd = false
                } else {
                    // Automatically load the next one or let the user click again?
                    isLoadingAd = false
                }
            }
        })
        
        startAppAd.loadAd(com.startapp.sdk.adsbase.StartAppAd.AdMode.REWARDED_VIDEO, object : com.startapp.sdk.adsbase.adlisteners.AdEventListener {
            override fun onReceiveAd(ad: com.startapp.sdk.adsbase.Ad) {
                isLoadingAd = false
                startAppAd.showAd()
            }
            override fun onFailedToReceiveAd(ad: com.startapp.sdk.adsbase.Ad?) {
                isLoadingAd = false
            }
        })
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true, dismissOnClickOutside = true)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.8f))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        IconButton(onClick = onClose, modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.1f))) {
                            Icon(Icons.Default.Close, "Close", tint = Color.White)
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = "Premium",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(80.dp).padding(bottom = 16.dp)
                    )

                    Text(
                        text = "تجربة بدون إعلانات",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = "استمتع بمشاهدة خالية من الإعلانات! شاهد إعلانين قصيرين فقط واحصل على 24 ساعة كاملة من البث المستمر دون أي انقطاع.",
                        color = Color.LightGray,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    if (isAdFree) {
                        Text(
                            text = "تم تفعيل حجب الإعلانات",
                            color = Color(0xFF4CAF50),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "الوقت المتبقي: $timeRemainingText",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(bottom = 24.dp)
                        )
                    }

                    if (adsWatched > 0 && adsWatched < requiredAds) {
                        Text(
                            text = "أحسنت! شاهد إعلاناً واحداً إضافياً لتفعيل الميزة.",
                            color = Color(0xFF00BCD4),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }

                    Button(
                        onClick = { playRewardVideo() },
                        enabled = !isLoadingAd,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isAdFree) Color(0xFF4CAF50) else Color(0xFFE50914)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (isLoadingAd) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text(
                                text = if (isAdFree) "تجديد لمدة 24 ساعة أخرى" else "شاهد الإعلان ${adsWatched + 1}/2",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
