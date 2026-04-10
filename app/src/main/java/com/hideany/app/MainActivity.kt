package com.hideany.app

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import android.app.PictureInPictureParams
import android.os.Build
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.vibrancy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppInfo(
    val name: String,
    val packageName: String,
    val icon: Drawable,
    var isEnabled: Boolean,
    val isSystemApp: Boolean
)

class MainActivity : ComponentActivity() {
    @SuppressLint("WorldReadableFiles")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Ensure SharedPreferences is initialized with MODE_WORLD_READABLE
        getSharedPreferences("hideany_prefs", MODE_WORLD_READABLE)
        
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HideAnyScreen()
                }
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val isPipEnabled = PrefsHelper.isSelfPipEnabled(this)
            if (isPipEnabled) {
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(9, 16))
                    .build()
                enterPictureInPictureMode(params)
            }
        }
    }
}

@Composable
fun AnimatedGlassBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition()
    
    val xOffset1 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val yOffset1 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val xOffset2 by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val yOffset2 by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(modifier = modifier.fillMaxSize().background(Color(0xFFE8F5E9))) {
        Box(
            modifier = Modifier
                .fillMaxSize(0.8f)
                .offset(
                    x = (xOffset1 * 200).dp,
                    y = (yOffset1 * 300).dp
                )
                .background(Color(0x884FC3F7), CircleShape)
                .blur(100.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize(0.9f)
                .offset(
                    x = (xOffset2 * 150).dp,
                    y = (yOffset2 * 250).dp
                )
                .background(Color(0x88CE93D8), CircleShape)
                .blur(120.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize(0.7f)
                .align(Alignment.BottomEnd)
                .offset(
                    x = (-xOffset1 * 100).dp,
                    y = (-yOffset2 * 200).dp
                )
                .background(Color(0x8881C784), CircleShape)
                .blur(100.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HideAnyScreen() {
    val backdrop = rememberLayerBackdrop()
    var selectedTab by remember { mutableIntStateOf(0) }
    
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedGlassBackground(Modifier.layerBackdrop(backdrop))
        
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text(if (selectedTab == 0) "HideAny" else "关于", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0x33FFFFFF), // Transparent for glass effect
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.drawBackdrop(
                        backdrop = backdrop,
                        shape = { RectangleShape },
                        effects = {
                            blur(32f.dp.toPx())
                            vibrancy()
                        }
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0x33FFFFFF),
                    modifier = Modifier.drawBackdrop(
                        backdrop = backdrop,
                        shape = { RectangleShape },
                        effects = {
                            blur(32f.dp.toPx())
                            vibrancy()
                        }
                    )
                ) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Filled.Home, contentDescription = "主页") },
                        label = { Text("主页") },
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color(0x33000000)
                        )
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Filled.Info, contentDescription = "关于") },
                        label = { Text("关于") },
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color(0x33000000)
                        )
                    )
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                if (selectedTab == 0) {
                    HideAnyScreenContent(backdrop)
                } else {
                    AboutScreenContent(backdrop)
                }
            }
        }
    }
}

@Composable
fun AboutScreenContent(backdrop: LayerBackdrop) {
    val context = LocalContext.current
    var isHideMainWindow by remember { mutableStateOf(PrefsHelper.isHideMainWindowEnabled(context)) }
    var isSelfPipEnabled by remember { mutableStateOf(PrefsHelper.isSelfPipEnabled(context)) }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            
            Surface(
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "HA",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            
            Text(
                text = "HideAny",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = "版本 1.0.0",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        item {
            // Global Settings Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { RoundedCornerShape(12.dp) },
                        effects = {
                            blur(32f.dp.toPx())
                            vibrancy()
                        }
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0x33FFFFFF)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("全局设置", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("隐藏目标画中画/主窗口", fontSize = 16.sp)
                            Text("开启后，目标应用的画中画、小窗及主界面也会防截屏（需重启目标应用）", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = isHideMainWindow,
                            onCheckedChange = { 
                                isHideMainWindow = it
                                PrefsHelper.setHideMainWindowEnabled(context, it)
                            }
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("HideAny 画中画模式", fontSize = 16.sp)
                            Text("开启后，HideAny 切到后台时将以画中画窗口显示", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = isSelfPipEnabled,
                            onCheckedChange = { 
                                isSelfPipEnabled = it
                                PrefsHelper.setSelfPipEnabled(context, it)
                            }
                        )
                    }
                }
            }
        }
        
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { RoundedCornerShape(12.dp) },
                        effects = {
                            blur(32f.dp.toPx())
                            vibrancy()
                        }
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0x33FFFFFF)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("关于作者", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("作者：", modifier = Modifier.width(80.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("LMINYO")
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("开源许可：", modifier = Modifier.width(80.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("MIT License")
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("微信号：", modifier = Modifier.width(80.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("YLMINYO")
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("QQ交流：", modifier = Modifier.width(80.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(
                            onClick = {
                                try {
                                    val url = "mqqwpa://im/chat?chat_type=wpa&uin=2077943103"
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                } catch (e: Exception) {
                                    Toast.makeText(context, "未安装QQ或跳转失败", Toast.LENGTH_SHORT).show()
                                }
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("2077943103 (点击添加)", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HideAnyScreenContent(backdrop: LayerBackdrop) {
    val isActivated = isModuleActivated()
    val context = LocalContext.current
    var fullAppList by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var searchQuery by remember { mutableStateOf("") }
    var showSystemApps by remember { mutableStateOf(false) }

    var appToRestart by remember { mutableStateOf<AppInfo?>(null) }
    var isAppRestartDialogVisible by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            val prefs = PrefsHelper.getPrefs(context)
            
            val apps = packages.map {
                val isSystem = (it.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                AppInfo(
                    name = pm.getApplicationLabel(it).toString(),
                    packageName = it.packageName,
                    icon = pm.getApplicationIcon(it),
                    isEnabled = prefs.getBoolean(it.packageName, false),
                    isSystemApp = isSystem
                )
            }.sortedBy { it.name.lowercase() }
            
            withContext(Dispatchers.Main) {
                fullAppList = apps
                isLoading = false
            }
        }
    }

    val displayAppList = fullAppList.filter {
        val matchesSearch = it.name.contains(searchQuery, ignoreCase = true) || 
                            it.packageName.contains(searchQuery, ignoreCase = true)
        val matchesSystemFilter = showSystemApps || !it.isSystemApp || it.isEnabled
        matchesSearch && matchesSystemFilter
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
            // Status Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { RoundedCornerShape(12.dp) },
                        effects = {
                            blur(32f.dp.toPx())
                            vibrancy()
                        }
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isActivated) Color(0x334CAF50) else Color(0x33F44336)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isActivated) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                        contentDescription = "Status",
                        tint = if (isActivated) Color(0xFF4CAF50) else Color(0xFFF44336),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = if (isActivated) "模块已激活" else "模块未激活",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActivated) Color(0xFF2E7D32) else Color(0xFFC62828)
                        )
                        if (!isActivated) {
                            Text(
                                text = "请在 LSPosed 中启用本模块并重启手机。",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "在下方勾选应用可实时生效（需重启目标应用）",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Search & Filter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("搜索应用名或包名") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { 
                                searchQuery = ""
                                focusManager.clearFocus()
                            }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
                )
            }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "目标应用列表 (${displayAppList.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("显示系统应用", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = showSystemApps,
                        onCheckedChange = { showSystemApps = it }
                    )
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    items(displayAppList, key = { it.packageName }) { appInfo ->
                        AppListItem(appInfo = appInfo, backdrop = backdrop) { isChecked ->
                            // Update State
                            fullAppList = fullAppList.map {
                                if (it.packageName == appInfo.packageName) {
                                    it.copy(isEnabled = isChecked)
                                } else it
                            }
                            // Save to SharedPreferences
                            PrefsHelper.setAppEnabled(context, appInfo.packageName, isChecked)
                            
                            // Show Restart Dialog
                            appToRestart = appInfo
                            isAppRestartDialogVisible = true
                        }
                    }
                }
            }
        }
        
        // App Restart Dialog
        if (isAppRestartDialogVisible && appToRestart != null) {
            AlertDialog(
                onDismissRequest = { isAppRestartDialogVisible = false },
                title = { Text("需要重启应用") },
                text = { Text("您更改了 ${appToRestart!!.name} 的设置，需要重启该应用才能生效。是否现在重启？") },
                confirmButton = {
                    TextButton(onClick = {
                        isAppRestartDialogVisible = false
                        try {
                            val intent = context.packageManager.getLaunchIntentForPackage(appToRestart!!.packageName)
                            if (intent != null) {
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                context.startActivity(intent)
                            } else {
                                Toast.makeText(context, "无法启动应用", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "重启应用失败: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Text("重启")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { isAppRestartDialogVisible = false }) {
                        Text("稍后")
                    }
                }
            )
        }
    }

@Composable
fun AppListItem(appInfo: AppInfo, backdrop: LayerBackdrop, onCheckedChange: (Boolean) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { RoundedCornerShape(12.dp) },
                effects = {
                    blur(32f.dp.toPx())
                    vibrancy()
                }
            ),
        colors = CardDefaults.cardColors(
            containerColor = Color(0x33FFFFFF) // slightly visible transparent overlay
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = appInfo.name.take(1).uppercase(),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appInfo.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1
                )
                Text(
                    text = appInfo.packageName,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            
            Switch(
                checked = appInfo.isEnabled,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

private fun isModuleActivated(): Boolean {
    return false // This will be hooked by Xposed to return true
}
