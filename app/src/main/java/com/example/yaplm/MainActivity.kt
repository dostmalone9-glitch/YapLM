package com.example.yaplm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.yaplm.ui.theme.YapLMTheme
import kotlinx.coroutines.launch

data class ThemeConfig(
    val baseBackgroundColor: Color,
    val textColor: Color,
    val cardContainerColor: Color,
    val userBubbleColor: Color,
    val userBubbleBorderColor: Color,
    val aiBubbleColor: Color,
    val aiBubbleBorderColor: Color,
    val inputContainerColor: Color,
    val topBarContainerColor: Color
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            YapLMTheme {
                YapLMScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun YapLMScreen(viewModel: YapViewModel = viewModel()) {
    val messages by viewModel.messages.collectAsState()
    val modelState by viewModel.modelState.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()

    // Sessions and settings state
    val sessions by viewModel.sessions.collectAsState()
    val currentSessionId by viewModel.currentSessionId.collectAsState()
    val theme by viewModel.theme.collectAsState()
    val usageMode by viewModel.usageMode.collectAsState()

    // Slide sheet state
    var showSettingsSheet by remember { mutableStateOf(false) }

    // Dialog state
    var renameSessionId by remember { mutableStateOf<Long?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteSessionId by remember { mutableStateOf<Long?>(null) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val importModelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importModel(uri)
    }

    val importDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importDocument(uri)
    }

    LaunchedEffect(messages.size, isGenerating) {
        if (messages.isNotEmpty()) {
            scope.launch {
                listState.animateScrollToItem(messages.lastIndex)
            }
        }
    }

    // Dynamic Theme Configuration
    val themeConfig = when (theme) {
        "MINIMALIST_DARK" -> ThemeConfig(
            baseBackgroundColor = Color(0xFF121212),
            textColor = Color.White,
            cardContainerColor = Color(0xFF1C1C1E),
            userBubbleColor = Color(0xFF007AFF),
            userBubbleBorderColor = Color(0xFF007AFF),
            aiBubbleColor = Color(0xFF2C2C2E),
            aiBubbleBorderColor = Color(0xFF2C2C2E),
            inputContainerColor = Color(0xFF1C1C1E),
            topBarContainerColor = Color(0xFF1A1A1A)
        )
        "MINIMALIST_LIGHT" -> ThemeConfig(
            baseBackgroundColor = Color(0xFFF2F2F7),
            textColor = Color.Black,
            cardContainerColor = Color.White,
            userBubbleColor = Color(0xFF007AFF),
            userBubbleBorderColor = Color(0xFF007AFF),
            aiBubbleColor = Color(0xFFE5E5EA),
            aiBubbleBorderColor = Color(0xFFE5E5EA),
            inputContainerColor = Color.White,
            topBarContainerColor = Color(0xFFF9F9F9)
        )
        "OLED_BLACK" -> ThemeConfig(
            baseBackgroundColor = Color(0xFF000000),
            textColor = Color.White,
            cardContainerColor = Color(0xFF121212),
            userBubbleColor = Color(0xFF000000),
            userBubbleBorderColor = Color(0xFF007AFF),
            aiBubbleColor = Color(0xFF000000),
            aiBubbleBorderColor = Color(0xFF2C2C2E),
            inputContainerColor = Color(0xFF000000),
            topBarContainerColor = Color(0xFF000000)
        )
        else -> ThemeConfig(
            baseBackgroundColor = Color(0xFF090714),
            textColor = Color.White,
            cardContainerColor = Color(0x0CFFFFFF),
            userBubbleColor = Color(0x33007AFF),
            userBubbleBorderColor = Color(0x80007AFF),
            aiBubbleColor = Color(0x12FFFFFF),
            aiBubbleBorderColor = Color(0x20FFFFFF),
            inputContainerColor = Color(0x0CFFFFFF),
            topBarContainerColor = Color(0x0CFFFFFF)
        )
    }

    val baseBackgroundColor = themeConfig.baseBackgroundColor
    val textColor = themeConfig.textColor
    val cardContainerColor = themeConfig.cardContainerColor
    val userBubbleColor = themeConfig.userBubbleColor
    val userBubbleBorderColor = themeConfig.userBubbleBorderColor
    val aiBubbleColor = themeConfig.aiBubbleColor
    val aiBubbleBorderColor = themeConfig.aiBubbleBorderColor
    val inputContainerColor = themeConfig.inputContainerColor
    val topBarContainerColor = themeConfig.topBarContainerColor

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = if (theme == "MINIMALIST_LIGHT") Color(0xFFF2F2F7) else Color(0xFF121212),
                modifier = Modifier.width(280.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Chat Sessions",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    
                    Divider(color = textColor.copy(alpha = 0.1f), thickness = 1.dp)
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Button(
                        onClick = {
                            viewModel.createSession(usageMode)
                            scope.launch { drawerState.close() }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF007AFF)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "New Session", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "New Session", color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f)
                    ) {
                        items(sessions) { session ->
                            val isSelected = session.id == currentSessionId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) {
                                            Color(0xFF007AFF).copy(alpha = 0.15f)
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) Color(0xFF007AFF).copy(alpha = 0.4f) else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .combinedClickable(
                                        onClick = {
                                            viewModel.selectSession(session.id)
                                            scope.launch { drawerState.close() }
                                        },
                                        onLongClick = {
                                            renameSessionId = session.id
                                            renameText = session.title
                                        }
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.ChatBubble else Icons.Default.ChatBubbleOutline,
                                    contentDescription = "Session",
                                    tint = if (isSelected) Color(0xFF007AFF) else textColor.copy(alpha = 0.6f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = session.title,
                                        fontSize = 15.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = textColor
                                    )
                                    Text(
                                        text = session.mode,
                                        fontSize = 11.sp,
                                        color = textColor.copy(alpha = 0.4f)
                                    )
                                }
                                if (sessions.size > 1) {
                                    IconButton(
                                        onClick = {
                                            deleteSessionId = session.id
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = Color.Red.copy(alpha = 0.6f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (theme == "CYBER_GLASS") {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF090714),
                                Color(0xFF140E28),
                                Color(0xFF090714)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(baseBackgroundColor, baseBackgroundColor)
                        )
                    }
                )
        ) {
            // Glowing aurora blobs in the background (only on Cyber-Glassmorphism theme)
            if (theme == "CYBER_GLASS") {
                Box(
                    modifier = Modifier
                        .size(300.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 80.dp, y = (-80).dp)
                        .background(Color(0xFF00D2FF).copy(alpha = 0.22f), CircleShape)
                        .blur(90.dp)
                )
                Box(
                    modifier = Modifier
                        .size(360.dp)
                        .align(Alignment.CenterStart)
                        .offset(x = (-100).dp, y = 80.dp)
                        .background(Color(0xFFD300C5).copy(alpha = 0.18f), CircleShape)
                        .blur(110.dp)
                )
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 80.dp, y = 100.dp)
                        .background(Color(0xFF6B11FF).copy(alpha = 0.18f), CircleShape)
                        .blur(90.dp)
                )
            }

            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    Surface(
                        color = topBarContainerColor,
                        modifier = Modifier.fillMaxWidth(),
                        border = if (theme == "OLED_BLACK") {
                            androidx.compose.foundation.BorderStroke(
                                width = 0.5.dp,
                                color = Color(0xFF222222)
                            )
                        } else if (theme == "CYBER_GLASS") {
                            androidx.compose.foundation.BorderStroke(
                                width = 0.5.dp,
                                color = Color.White.copy(alpha = 0.08f)
                            )
                        } else {
                            null
                        }
                    ) {
                        CenterAlignedTopAppBar(
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Menu,
                                        contentDescription = "Menu Drawer",
                                        tint = if (theme == "MINIMALIST_LIGHT") Color.Black else Color.White
                                    )
                                }
                            },
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    val sessionTitle = sessions.find { it.id == currentSessionId }?.title ?: "YapLM"
                                    Text(
                                        text = sessionTitle,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = textColor
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusPill(modelState)
                                }
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = Color.Transparent
                            ),
                            actions = {
                                IconButton(
                                    onClick = {
                                        importModelLauncher.launch(arrayOf("application/octet-stream", "*/*"))
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FolderOpen,
                                        contentDescription = "Import Gemma model",
                                        tint = Color(0xFF007AFF)
                                    )
                                }
                                IconButton(
                                    onClick = { showSettingsSheet = true }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Settings Panel",
                                        tint = if (theme == "MINIMALIST_LIGHT") Color.Black else Color.White
                                    )
                                }
                            }
                        )
                    }
                },
                bottomBar = {
                    Surface(
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Column {
                            Surface(
                                color = inputContainerColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(
                                        width = if (theme == "OLED_BLACK") 1.dp else 0.5.dp,
                                        color = if (theme == "OLED_BLACK") Color(0xFF222222) else if (theme == "CYBER_GLASS") Color.White.copy(alpha = 0.12f) else Color.Transparent,
                                        shape = RoundedCornerShape(24.dp)
                                    ),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 6.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            importDocLauncher.launch(arrayOf("text/plain", "text/*"))
                                        },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AttachFile,
                                            contentDescription = "Import Document",
                                            tint = Color(0xFF007AFF)
                                        )
                                    }

                                    TextField(
                                        value = inputText,
                                        onValueChange = { inputText = it },
                                        placeholder = {
                                            Text(
                                                text = "Zero-ping yapping starts here...",
                                                color = textColor.copy(alpha = 0.4f),
                                                fontSize = 15.sp
                                            )
                                        },
                                        enabled = !isGenerating,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 40.dp),
                                        shape = RoundedCornerShape(20.dp),
                                        singleLine = false,
                                        maxLines = 4,
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            disabledContainerColor = Color.Transparent,
                                            focusedTextColor = textColor,
                                            unfocusedTextColor = textColor,
                                            disabledTextColor = textColor.copy(alpha = 0.5f),
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent,
                                            disabledIndicatorColor = Color.Transparent
                                        ),
                                        trailingIcon = {
                                            val canSend = inputText.isNotBlank() && !isGenerating &&
                                                    modelState is ModelState.Ready
                                            IconButton(
                                                onClick = {
                                                    if (canSend) {
                                                        viewModel.sendMessage(inputText)
                                                        inputText = ""
                                                    }
                                                },
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (canSend) {
                                                            Brush.linearGradient(
                                                                colors = listOf(Color(0xFF007AFF), Color(0xFF00C7FF))
                                                            )
                                                        } else {
                                                            Brush.linearGradient(
                                                                colors = listOf(Color(0xFF3A3A3C), Color(0xFF2C2C2E))
                                                            )
                                                        }
                                                    ),
                                                enabled = canSend
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ArrowUpward,
                                                    contentDescription = "Send",
                                                    tint = if (canSend) Color.White else Color.Gray,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            ) { paddingValues ->
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    reverseLayout = false
                ) {
                    items(messages) { msg ->
                        ChatBubble(
                            message = msg,
                            textColor = textColor,
                            userBubbleColor = userBubbleColor,
                            userBubbleBorderColor = userBubbleBorderColor,
                            aiBubbleColor = aiBubbleColor,
                            aiBubbleBorderColor = aiBubbleBorderColor,
                            theme = theme
                        )
                    }
                    if (isGenerating) {
                        item {
                            Text(
                                text = "Gemma is thinking…",
                                modifier = Modifier.padding(8.dp),
                                color = textColor.copy(alpha = 0.6f),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Rename Session Dialog
    if (renameSessionId != null) {
        AlertDialog(
            onDismissRequest = { renameSessionId = null },
            title = { Text(text = "Rename Session", color = textColor) },
            text = {
                TextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sId = renameSessionId
                        if (sId != null) {
                            viewModel.renameSession(sId, renameText)
                        }
                        renameSessionId = null
                    }
                ) {
                    Text("Rename")
                }
            },
            dismissButton = {
                TextButton(onClick = { renameSessionId = null }) {
                    Text("Cancel")
                }
            },
            containerColor = if (theme == "MINIMALIST_LIGHT") Color.White else Color(0xFF1E1E1E)
        )
    }

    // Delete Session Confirmation Dialog
    if (deleteSessionId != null) {
        AlertDialog(
            onDismissRequest = { deleteSessionId = null },
            title = { Text(text = "Delete Session", color = textColor) },
            text = { Text(text = "Are you sure you want to delete this chat session? All its messages will be permanently lost.", color = textColor.copy(alpha = 0.8f)) },
            confirmButton = {
                Button(
                    onClick = {
                        val sId = deleteSessionId
                        if (sId != null) {
                            viewModel.deleteSession(sId)
                        }
                        deleteSessionId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteSessionId = null }) {
                    Text("Cancel")
                }
            },
            containerColor = if (theme == "MINIMALIST_LIGHT") Color.White else Color(0xFF1E1E1E)
        )
    }

    // Settings Bottom Sheet
    if (showSettingsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = sheetState,
            containerColor = if (theme == "MINIMALIST_LIGHT") Color.White else Color(0xFF151517)
        ) {
            SettingsContent(
                viewModel = viewModel,
                textColor = textColor,
                importDocLauncher = importDocLauncher
            )
        }
    }
}

@Composable
fun SettingsContent(
    viewModel: YapViewModel,
    textColor: Color,
    importDocLauncher: androidx.activity.result.ActivityResultLauncher<Array<String>>
) {
    val theme by viewModel.theme.collectAsState()
    val usageMode by viewModel.usageMode.collectAsState()
    val temp by viewModel.temperature.collectAsState()
    val repPenalty by viewModel.repetitionPenalty.collectAsState()
    val contextSize by viewModel.contextSize.collectAsState()
    val maxOutput by viewModel.maxOutput.collectAsState()
    val topP by viewModel.topP.collectAsState()
    val topK by viewModel.topK.collectAsState()

    val textDbProvider by viewModel.textDbProvider.collectAsState()
    val searchIncludesHistory by viewModel.searchIncludesContextHistory.collectAsState()
    val numSearchResults by viewModel.numSearchResults.collectAsState()
    val extraTextForSearch by viewModel.extraTextForSearch.collectAsState()
    val snippetSize by viewModel.snippetSize.collectAsState()
    val customSystemInstruction by viewModel.customSystemInstruction.collectAsState()
    val cachedChunksCount by viewModel.cachedChunksCount.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = "Customization Settings",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 1. Theme Selector
        Text(text = "Theme", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = textColor)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "MINIMALIST_DARK" to "Minimalist Dark",
                "MINIMALIST_LIGHT" to "Minimalist Light",
                "CYBER_GLASS" to "Cyber Glass",
                "OLED_BLACK" to "OLED Black"
            ).forEach { (value, label) ->
                val selected = theme == value
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.setTheme(value) },
                    label = { Text(label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        labelColor = textColor.copy(alpha = 0.7f),
                        selectedLabelColor = Color.White,
                        selectedContainerColor = Color(0xFF007AFF)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = textColor.copy(alpha = 0.1f))
        Spacer(modifier = Modifier.height(16.dp))

        // 2. Usage Mode Selector
        Text(text = "Usage Mode", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = textColor)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Chat", "Story", "Instruct", "Adventure", "Custom").forEach { mode ->
                val selected = usageMode == mode
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.setUsageMode(mode) },
                    label = { Text(mode, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        labelColor = textColor.copy(alpha = 0.7f),
                        selectedLabelColor = Color.White,
                        selectedContainerColor = Color(0xFF007AFF)
                    )
                )
            }
        }

        if (usageMode == "Custom") {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = customSystemInstruction,
                onValueChange = { viewModel.setCustomSystemInstruction(it) },
                label = { Text("Custom System Instructions", color = textColor.copy(alpha = 0.6f)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = textColor,
                    unfocusedTextColor = textColor,
                    focusedBorderColor = Color(0xFF007AFF),
                    unfocusedBorderColor = textColor.copy(alpha = 0.2f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = textColor.copy(alpha = 0.1f))
        Spacer(modifier = Modifier.height(16.dp))

        // 3. Generation Parameters
        Text(text = "Generation Settings", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
        Spacer(modifier = Modifier.height(12.dp))

        // Temperature Slider
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Temperature", fontSize = 13.sp, color = textColor.copy(alpha = 0.8f))
            Text(text = String.format("%.2f", temp), fontSize = 13.sp, color = textColor)
        }
        Slider(
            value = temp,
            onValueChange = { viewModel.setTemperature(it) },
            valueRange = 0.1f..2.0f,
            colors = SliderDefaults.colors(thumbColor = Color(0xFF007AFF), activeTrackColor = Color(0xFF007AFF))
        )
        Text(
            text = "Tip: Lower values (e.g. 0.1 - 0.3) generate more focused, deterministic, and hallucination-free outputs.",
            fontSize = 11.sp,
            color = textColor.copy(alpha = 0.5f),
            modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
        )

        // Repetition Penalty Slider
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Repetition Penalty", fontSize = 13.sp, color = textColor.copy(alpha = 0.8f))
            Text(text = String.format("%.2f", repPenalty), fontSize = 13.sp, color = textColor)
        }
        Slider(
            value = repPenalty,
            onValueChange = { viewModel.setRepetitionPenalty(it) },
            valueRange = 1.0f..2.0f,
            colors = SliderDefaults.colors(thumbColor = Color(0xFF007AFF), activeTrackColor = Color(0xFF007AFF))
        )

        // Unrestricted Mode Switch
        val unrestricted by viewModel.unrestricted.collectAsState()
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Unrestricted Mode", fontSize = 13.sp, color = textColor.copy(alpha = 0.8f))
                Text(
                    text = "Bypasses safety filters, alignment constraints, and refusals for testing.",
                    fontSize = 11.sp,
                    color = textColor.copy(alpha = 0.5f)
                )
            }
            Switch(
                checked = unrestricted,
                onCheckedChange = { viewModel.setUnrestricted(it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFFFF3B30)
                )
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Context Size Slider
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Context Size (Max Tokens)", fontSize = 13.sp, color = textColor.copy(alpha = 0.8f))
            Text(text = "$contextSize", fontSize = 13.sp, color = textColor)
        }
        Slider(
            value = contextSize.toFloat(),
            onValueChange = { viewModel.setContextSize(it.toInt()) },
            valueRange = 512f..1024f,
            steps = 7,
            colors = SliderDefaults.colors(thumbColor = Color(0xFF007AFF), activeTrackColor = Color(0xFF007AFF))
        )
        Text(
            text = "Tip: Lower values (e.g. 1024) load much faster and prevent Low Memory crashes.",
            fontSize = 11.sp,
            color = textColor.copy(alpha = 0.5f),
            modifier = Modifier.padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Max Output Slider
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Max Output (Word Limit)", fontSize = 13.sp, color = textColor.copy(alpha = 0.8f))
            Text(text = "$maxOutput", fontSize = 13.sp, color = textColor)
        }
        Slider(
            value = maxOutput.toFloat(),
            onValueChange = { viewModel.setMaxOutput(it.toInt()) },
            valueRange = 16f..1024f,
            colors = SliderDefaults.colors(thumbColor = Color(0xFF007AFF), activeTrackColor = Color(0xFF007AFF))
        )

        // Top-P Slider
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Top-P Sampling", fontSize = 13.sp, color = textColor.copy(alpha = 0.8f))
            Text(text = String.format("%.2f", topP), fontSize = 13.sp, color = textColor)
        }
        Slider(
            value = topP,
            onValueChange = { viewModel.setTopP(it) },
            valueRange = 0.0f..1.0f,
            colors = SliderDefaults.colors(thumbColor = Color(0xFF007AFF), activeTrackColor = Color(0xFF007AFF))
        )

        // Top-K Slider
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Top-K Sampling", fontSize = 13.sp, color = textColor.copy(alpha = 0.8f))
            Text(text = "$topK", fontSize = 13.sp, color = textColor)
        }
        Slider(
            value = topK.toFloat(),
            onValueChange = { viewModel.setTopK(it.toInt()) },
            valueRange = 1f..100f,
            colors = SliderDefaults.colors(thumbColor = Color(0xFF007AFF), activeTrackColor = Color(0xFF007AFF))
        )

        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = textColor.copy(alpha = 0.1f))
        Spacer(modifier = Modifier.height(16.dp))

        // 4. Context Data Settings (RAG TextDB)
        Text(text = "Context / RAG Customization (TextDB)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
        Spacer(modifier = Modifier.height(12.dp))

        // Provider Selector
        Text(text = "TextDB Provider", fontSize = 13.sp, color = textColor.copy(alpha = 0.8f))
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Disabled", "ObjectBox").forEach { provider ->
                val selected = textDbProvider == provider
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.setTextDbProvider(provider) },
                    label = { Text(provider) },
                    colors = FilterChipDefaults.filterChipColors(
                        labelColor = textColor.copy(alpha = 0.7f),
                        selectedLabelColor = Color.White,
                        selectedContainerColor = Color(0xFF007AFF)
                    )
                )
            }
        }

        if (textDbProvider == "ObjectBox") {
            Spacer(modifier = Modifier.height(12.dp))

            // Num Search Results Slider
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Num. Search Results", fontSize = 13.sp, color = textColor.copy(alpha = 0.8f))
                Text(text = "$numSearchResults", fontSize = 13.sp, color = textColor)
            }
            Slider(
                value = numSearchResults.toFloat(),
                onValueChange = { viewModel.setNumSearchResults(it.toInt()) },
                valueRange = 1f..10f,
                steps = 8,
                colors = SliderDefaults.colors(thumbColor = Color(0xFF007AFF), activeTrackColor = Color(0xFF007AFF))
            )

            // Extra Text for Search Slider
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Extra Text For Search (Chars)", fontSize = 13.sp, color = textColor.copy(alpha = 0.8f))
                Text(text = "$extraTextForSearch", fontSize = 13.sp, color = textColor)
            }
            Slider(
                value = extraTextForSearch.toFloat(),
                onValueChange = { viewModel.setExtraTextForSearch(it.toInt()) },
                valueRange = 50f..500f,
                colors = SliderDefaults.colors(thumbColor = Color(0xFF007AFF), activeTrackColor = Color(0xFF007AFF))
            )

            // Snippet Size Slider
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Snippet Size", fontSize = 13.sp, color = textColor.copy(alpha = 0.8f))
                Text(text = "$snippetSize", fontSize = 13.sp, color = textColor)
            }
            Slider(
                value = snippetSize.toFloat(),
                onValueChange = { viewModel.setSnippetSize(it.toInt()) },
                valueRange = 100f..3000f,
                colors = SliderDefaults.colors(thumbColor = Color(0xFF007AFF), activeTrackColor = Color(0xFF007AFF))
            )

            // History inclusion toggle
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Search Includes Context History", fontSize = 13.sp, color = textColor.copy(alpha = 0.8f))
                Switch(
                    checked = searchIncludesHistory,
                    onCheckedChange = { viewModel.setSearchIncludesContextHistory(it) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF007AFF))
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Context Usage Tokens estimate
            val estimateTokens = (numSearchResults * snippetSize) / 4
            val estimateChars = numSearchResults * snippetSize
            Surface(
                color = textColor.copy(alpha = 0.05f),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, textColor.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "Estimate of context usage: ~$estimateTokens tokens (~$estimateChars characters).",
                        fontSize = 12.sp,
                        color = textColor.copy(alpha = 0.8f),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Total cached chunks: $cachedChunksCount.",
                        fontSize = 12.sp,
                        color = textColor.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Please note, as with world info this can cause context reprocessing. It is recommended to have at least 8K context size and a good prompt processing speed to use this feature.",
                        fontSize = 11.sp,
                        color = textColor.copy(alpha = 0.5f),
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Database Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { importDocLauncher.launch(arrayOf("text/plain", "text/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Add Document", color = Color.White, fontSize = 13.sp)
                }
                Button(
                    onClick = { viewModel.deleteEmbeddingCache() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3B30)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Delete Cache", color = Color.White, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun ChatBubble(
    message: ChatMessage,
    textColor: Color,
    userBubbleColor: Color,
    userBubbleBorderColor: Color,
    aiBubbleColor: Color,
    aiBubbleBorderColor: Color,
    theme: String
) {
    if (message.text.isEmpty()) return

    val shape = if (message.isUser) {
        RoundedCornerShape(18.dp, 18.dp, 2.dp, 18.dp)
    } else {
        RoundedCornerShape(18.dp, 18.dp, 18.dp, 2.dp)
    }

    val bubbleFill = if (message.isUser) userBubbleColor else aiBubbleColor
    val bubbleBorder = if (message.isUser) userBubbleBorderColor else aiBubbleBorderColor

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(shape)
                .background(bubbleFill)
                .border(
                    width = if (theme == "OLED_BLACK") 1.dp else 0.75.dp,
                    color = bubbleBorder,
                    shape = shape
                )
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = message.text,
                color = if (theme == "MINIMALIST_LIGHT" && !message.isUser) Color.Black else Color.White,
                fontSize = 16.sp,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
fun StatusPill(state: ModelState) {
    val (text, color) = when (state) {
        ModelState.Checking -> "Checking" to Color(0xFF8E8E93)
        ModelState.Loading -> "Loading" to Color(0xFFFF9500)
        is ModelState.Ready -> "Ready" to Color(0xFF34C759)
        is ModelState.Missing -> "No Model" to Color(0xFFFF3B30)
        is ModelState.Error -> "Error" to Color(0xFFFF3B30)
    }
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f)),
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = color
            )
        }
    }
}
