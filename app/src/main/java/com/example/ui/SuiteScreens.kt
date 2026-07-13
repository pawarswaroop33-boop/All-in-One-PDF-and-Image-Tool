package com.example.ui

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.ui.theme.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.shadow
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.models.EditableTextBlock
import com.example.models.SlideItem
import com.example.utils.ImageProcessor
import com.example.utils.SampleDataGenerator
import com.example.viewmodel.SuiteViewModel
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

// ==========================================
// 1. DASHBOARD SCREEN
// ==========================================

@Composable
fun DashboardScreen(viewModel: SuiteViewModel) {
    val files by viewModel.historyFiles.collectAsStateWithLifecycle()
    val folders by viewModel.folders.collectAsStateWithLifecycle()
    val currentFolderId by viewModel.currentFolderId.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    val unassignedFiles = remember(files) { files.filter { it.folderId == null } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen")
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High Density Header App Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Bolt",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "DocuSmart Pro",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 20.sp
                            )
                        )
                        Text(
                            text = "LOCAL • 100% SECURE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                fontSize = 10.sp
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { viewModel.navigateTo("SETTINGS") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // System Performance / AI Engine Status Card
        item {
            Animated3DCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                borderColor = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "AI Engine Status",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Text(
                            text = "Active • 4K Neural Core",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Black
                            )
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Success Rate",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        )
                        Text(
                            text = "100%",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Black
                            )
                        )
                    }
                }
            }
        }

        // Section Title: Quick Actions
        item {
            Text(
                text = "DOCUMENT & IMAGE SUITE",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                ),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // Quick Actions Responsive Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionGridCard(
                        title = "PDF Canvas\nEditor",
                        description = "Drag text, images, filters",
                        icon = Icons.Default.PictureAsPdf,
                        color = Color(0xFFEC4899),
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo("PDF_EDITOR") }
                    )
                    ActionGridCard(
                        title = "4K Detail\nUpscaler",
                        description = "Lanczos enhancement",
                        icon = Icons.Default.HighQuality,
                        color = Color(0xFF3B82F6),
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo("IMAGE_UPSCALER") }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionGridCard(
                        title = "Background\nRemover",
                        description = "Tap to erase pixels",
                        icon = Icons.Default.ContentCut,
                        color = Color(0xFF10B981),
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo("BG_REMOVER") }
                    )
                    ActionGridCard(
                        title = "Office Word ↔\nExcel",
                        description = "Active formulas & reports",
                        icon = Icons.Default.TableChart,
                        color = Color(0xFFF59E0B),
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo("OFFICE_CONVERTER") }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionGridCard(
                        title = "PPT Slides\nSoftware",
                        description = "Interactive presentations",
                        icon = Icons.Default.PresentToAll,
                        color = Color(0xFF8B5CF6),
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo("PPT_SLIDES") }
                    )
                    ActionGridCard(
                        title = "OCR Scanner\nEngine",
                        description = "Offline zone extraction",
                        icon = Icons.Default.DocumentScanner,
                        color = Color(0xFF06B6D4),
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo("OCR_SCANNER") }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionGridCard(
                        title = "Batch File\nProcessor",
                        description = "Sequence queue console",
                        icon = Icons.Default.Layers,
                        color = Color(0xFF6366F1),
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo("BATCH_PROCESSOR") }
                    )
                    ActionGridCard(
                        title = "PDF Safe\nCabinet",
                        description = "Secure folders & files",
                        icon = Icons.Default.FolderSpecial,
                        color = Color(0xFF10B981),
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo("PDF_CABINET") }
                    )
                }
            }
        }
    }
}

@Composable
fun Animated3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = Color.White,
    shadowColor: Color = Color.Black.copy(alpha = 0.25f),
    shape: RoundedCornerShape = RoundedCornerShape(12.dp)
) {
    var isPressed by remember { mutableStateOf(false) }
    val contentOffset by animateDpAsState(
        targetValue = if (isPressed) 3.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
            stiffness = androidx.compose.animation.core.Spring.StiffnessLow
        ),
        label = "button_press_offset"
    )

    Box(
        modifier = modifier
            .padding(bottom = 4.dp, end = 4.dp)
            .height(48.dp)
    ) {
        // Shadow Layer (3D Depth)
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 4.dp)
                .clip(shape)
                .background(shadowColor)
        )

        // Main Button Surface
        Box(
            modifier = Modifier
                .offset(x = contentOffset, y = contentOffset)
                .fillMaxSize()
                .clip(shape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            containerColor,
                            containerColor.copy(alpha = 0.85f)
                        )
                    )
                )
                .border(BorderStroke(1.2.dp, contentColor.copy(alpha = 0.35f)), shape)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            tryAwaitRelease()
                            isPressed = false
                        },
                        onTap = {
                            onClick()
                        }
                    )
                }
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = text,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = contentColor,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                        fontSize = 13.sp
                    )
                )
            }
        }
    }
}

@Composable
fun Animated3DIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.primary,
    shadowColor: Color = Color.Black.copy(alpha = 0.15f),
    shape: RoundedCornerShape = RoundedCornerShape(12.dp)
) {
    var isPressed by remember { mutableStateOf(false) }
    val contentOffset by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 0.dp,
        label = "icon_button_press_offset"
    )

    Box(
        modifier = modifier
            .padding(bottom = 3.dp, end = 3.dp)
            .size(42.dp)
    ) {
        // Shadow Layer (3D depth)
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp)
                .clip(shape)
                .background(shadowColor)
        )

        // Main Surface
        Box(
            modifier = Modifier
                .offset(x = contentOffset, y = contentOffset)
                .fillMaxSize()
                .clip(shape)
                .background(containerColor)
                .border(BorderStroke(1.2.dp, contentColor.copy(alpha = 0.2f)), shape)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            tryAwaitRelease()
                            isPressed = false
                        },
                        onTap = {
                            onClick()
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun Animated3DCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    shadowColor: Color = Color.Black.copy(alpha = 0.12f),
    shape: RoundedCornerShape = RoundedCornerShape(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .padding(bottom = 4.dp, end = 4.dp)
    ) {
        // Shadow Layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 4.dp)
                .clip(shape)
                .background(shadowColor)
        )

        // Main Card Surface
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(containerColor)
                .border(BorderStroke(1.2.dp, borderColor), shape)
                .padding(14.dp)
        ) {
            content()
        }
    }
}

@Composable
fun ActionGridCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val contentOffset by animateDpAsState(
        targetValue = if (isPressed) 3.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
            stiffness = androidx.compose.animation.core.Spring.StiffnessLow
        ),
        label = "content_press_offset"
    )

    Box(
        modifier = modifier
            .padding(bottom = 5.dp, end = 5.dp)
            .height(135.dp)
    ) {
        // Shadow layer (3D depth effect)
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 4.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(color.copy(alpha = 0.2f))
        )

        // Main Interactive Face
        Card(
            modifier = Modifier
                .offset(x = contentOffset, y = contentOffset)
                .fillMaxSize()
                .let {
                    it.pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                isPressed = true
                                tryAwaitRelease()
                                isPressed = false
                            },
                            onTap = {
                                onClick()
                            }
                        )
                    }
                },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(20.dp))
                }

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Black,
                            lineHeight = 18.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            lineHeight = 13.sp
                        )
                    )
                }
            }
        }
    }
}

// ==========================================
// 2. PDF CANVAS & TEXT EDITOR SCREEN
// ==========================================

@Composable
fun PdfEditorScreen(viewModel: SuiteViewModel) {
    val pdfCanvas by viewModel.pdfCanvas.collectAsStateWithLifecycle()
    val name by viewModel.pdfCanvasName.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    // High resolution camera setup
    val tempFile = remember { java.io.File(context.cacheDir, "camera_capture_${System.currentTimeMillis()}.jpg") }
    val tempUri = remember(tempFile) {
        androidx.core.content.FileProvider.getUriForFile(context, "com.example.provider", tempFile)
    }

    val cameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            viewModel.addCapturedImageBlock(tempFile.absolutePath, 140f, 140f)
            android.widget.Toast.makeText(context, "Full-Res Photo added to canvas!", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(tempUri)
        } else {
            android.widget.Toast.makeText(context, "Camera permission denied.", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var dialogText by remember { mutableStateOf("") }
    var selectedBlockId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFF8FAFC), // Beautiful clean light slate background
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Row 1: Header title and action tools
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Animated3DIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            onClick = { viewModel.navigateTo("DASHBOARD") },
                            containerColor = Color.White,
                            contentColor = Color(0xFF0F172A)
                        )
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Text(
                            text = "Canvas Editor",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A),
                            modifier = Modifier.weight(1f)
                        )
                        
                        // Compact 3D icon actions
                        Animated3DIconButton(
                            icon = Icons.Default.FileDownload,
                            onClick = {
                                viewModel.exportActivePdfToDownloads(context) { msg ->
                                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                                }
                            },
                            containerColor = Color.White,
                            contentColor = BlueColor
                        )
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        Animated3DIconButton(
                            icon = Icons.Default.Share,
                            onClick = {
                                viewModel.exportAndShareActivePdf(context) { msg ->
                                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            containerColor = Color.White,
                            contentColor = OrangeColor
                        )
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        Animated3DButton(
                            text = "Save",
                            onClick = { viewModel.savePdfToHistory() },
                            icon = Icons.Default.Save,
                            containerColor = PinkColor,
                            modifier = Modifier.width(90.dp)
                        )
                    }
                    
                    // Row 2: Dedicated full-width renaming input box
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                            .border(BorderStroke(1.2.dp, Color(0xFFCBD5E1)), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Rename",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Name: ",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFF64748B),
                                fontWeight = FontWeight.Bold
                            )
                        )
                        androidx.compose.foundation.text.BasicTextField(
                            value = name,
                            onValueChange = { viewModel.updatePdfCanvasName(it) },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = Color(0xFF0F172A),
                                fontWeight = FontWeight.Black
                            ),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF1F5F9)) // Desk workspace color
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Document Control Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Animated3DButton(
                    text = "Add Text Block",
                    onClick = { showAddDialog = true },
                    icon = Icons.Default.Add,
                    containerColor = BlueColor,
                    modifier = Modifier.weight(1f)
                )
                
                Animated3DButton(
                    text = "Capture Photo",
                    onClick = {
                        val permissionCheck = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA)
                        if (permissionCheck == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                            cameraLauncher.launch(tempUri)
                        } else {
                            permissionLauncher.launch(android.Manifest.permission.CAMERA)
                        }
                    },
                    icon = Icons.Default.PhotoCamera,
                    containerColor = GreenColor,
                    modifier = Modifier.weight(1f)
                )
            }
            
            // 3D Segmented Filter Selection Tab Controller
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .border(BorderStroke(1.5.dp, Color(0xFFE2E8F0)), RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val filters = listOf("NONE", "B&W", "GRAYSCALE", "BOOST")
                filters.forEach { f ->
                    val active = pdfCanvas.filterType == f
                    
                    val offsetVal by animateDpAsState(
                        targetValue = if (active) 0.dp else 2.dp,
                        label = "filter_button_press"
                    )
                    
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                    ) {
                        if (!active) {
                            // Bottom shadow for unselected raised button
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .offset(y = 2.dp)
                                    .background(Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .offset(y = if (active) 0.dp else offsetVal)
                                .background(
                                    if (active) PinkColor else Color(0xFFF8FAFC),
                                    RoundedCornerShape(12.dp)
                                )
                                .border(
                                    BorderStroke(
                                        1.dp,
                                        if (active) PinkColor.copy(alpha = 0.2f) else Color(0xFFE2E8F0)
                                    ),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.setPdfFilter(f) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = f,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = if (active) Color.White else Color(0xFF475569)
                            )
                        }
                    }
                }
            }

            Text(
                text = "✨ DRAG blocks freely to adjust layout. Tap element to edit format.",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF64748B),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(10.dp))
            
            // Immersive Canvas Board Desk Sheet (Scrollable workspace to prevent layout distortion)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(360.dp, 540.dp)
                ) {
                    // Realistic Desk Shadow for page canvas
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(x = 6.dp, y = 6.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.08f))
                    )
                    
                    // Pure textured document paper face
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                        .background(
                            when (pdfCanvas.filterType) {
                                "B&W" -> Color.White
                                "GRAYSCALE" -> Color(0xFFF1F5F9)
                                "BOOST" -> Color(0xFFFAFAFA)
                                else -> Color.White
                            }
                        )
                        .border(
                            BorderStroke(
                                1.5.dp,
                                if (pdfCanvas.filterType == "B&W") Color.Black else Color(0xFFCBD5E1)
                            ),
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    // Render high fidelity coordinate grids for scan boosts
                    if (pdfCanvas.filterType == "BOOST") {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 1f
                            val step = 45f
                            for (x in 0..size.width.toInt() step step.toInt()) {
                                drawLine(Color(0xFFE2E8F0), Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), stroke)
                            }
                            for (y in 0..size.height.toInt() step step.toInt()) {
                                drawLine(Color(0xFFE2E8F0), Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), stroke)
                            }
                        }
                    }
                    
                    // Empty state visual inside paper card
                    if (pdfCanvas.textBlocks.isEmpty() && pdfCanvas.imageBlocks.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Gesture,
                                contentDescription = null,
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Workspace Empty",
                                color = Color(0xFF475569),
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                            Text(
                                "Insert text or photos to craft pages locally",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                    
                    // Render editable image blocks with 100% synchronized coordinates
                    pdfCanvas.imageBlocks.forEach { block ->
                        var offsetX by remember(block.id) { mutableStateOf(block.x) }
                        var offsetY by remember(block.id) { mutableStateOf(block.y) }
                        var blockWidth by remember(block.id) { mutableStateOf(block.width) }
                        var blockHeight by remember(block.id) { mutableStateOf(block.height) }
                        
                        LaunchedEffect(block.x, block.y) {
                            offsetX = block.x
                            offsetY = block.y
                        }
                        
                        val imageBitmap = remember(block.imagePath, block.filterType) {
                            try {
                                if (block.imagePath != null) {
                                    val rawBmp = android.graphics.BitmapFactory.decodeFile(block.imagePath)
                                    if (rawBmp != null) {
                                        val filtered = ImageProcessor.applyFilter(rawBmp, block.filterType)
                                        filtered.asImageBitmap()
                                    } else null
                                } else null
                            } catch (e: Exception) {
                                null
                            }
                        }
                        
                        val isSelected = selectedBlockId == block.id
                        val density = androidx.compose.ui.platform.LocalDensity.current
                        
                        Box(
                            modifier = Modifier
                                .offset {
                                    with(density) {
                                        IntOffset(offsetX.dp.roundToPx(), offsetY.dp.roundToPx())
                                    }
                                }
                                .pointerInput(Unit) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        val dragDpX = dragAmount.x / density.density
                                        val dragDpY = dragAmount.y / density.density
                                        offsetX += dragDpX
                                        offsetY += dragDpY
                                        viewModel.updateImageBlockPosition(block.id, offsetX, offsetY)
                                    }
                                }
                                .size(blockWidth.dp, blockHeight.dp)
                                .let {
                                    if (isSelected) {
                                        it.border(BorderStroke(2.dp, PinkColor), RoundedCornerShape(12.dp))
                                    } else {
                                        it.border(BorderStroke(1.2.dp, Color(0xFFE2E8F0)), RoundedCornerShape(12.dp))
                                    }
                                }
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedBlockId = if (selectedBlockId == block.id) null else block.id }
                        ) {
                            if (imageBitmap != null) {
                                androidx.compose.foundation.Image(
                                    bitmap = imageBitmap,
                                    contentDescription = "Captured Image",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFFE2E8F0)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.BrokenImage, contentDescription = "Error loading image", tint = Color.Gray)
                                }
                            }
                            
                            if (isSelected) {
                                // Design studio corner handle nodes
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(PinkColor, RoundedCornerShape(5.dp))
                                        .border(BorderStroke(1.5.dp, Color.White), RoundedCornerShape(5.dp))
                                        .align(Alignment.TopStart)
                                        .offset((-3).dp, (-3).dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(PinkColor, RoundedCornerShape(5.dp))
                                        .border(BorderStroke(1.5.dp, Color.White), RoundedCornerShape(5.dp))
                                        .align(Alignment.TopEnd)
                                        .offset(3.dp, (-3).dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(PinkColor, RoundedCornerShape(5.dp))
                                        .border(BorderStroke(1.5.dp, Color.White), RoundedCornerShape(5.dp))
                                        .align(Alignment.BottomStart)
                                        .offset((-3).dp, 3.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(PinkColor, RoundedCornerShape(5.dp))
                                        .border(BorderStroke(1.5.dp, Color.White), RoundedCornerShape(5.dp))
                                        .align(Alignment.BottomEnd)
                                        .offset(3.dp, 3.dp)
                                )
                            }
                        }
                    }
                    
                    // Render editable text blocks with perfect coordinate synchronization
                    pdfCanvas.textBlocks.forEach { block ->
                        var offsetX by remember(block.id) { mutableStateOf(block.x) }
                        var offsetY by remember(block.id) { mutableStateOf(block.y) }
                        
                        LaunchedEffect(block.x, block.y) {
                            offsetX = block.x
                            offsetY = block.y
                        }
                        
                        val isSelected = selectedBlockId == block.id
                        
                        val density = androidx.compose.ui.platform.LocalDensity.current
                        
                        Box(
                            modifier = Modifier
                                .offset {
                                    with(density) {
                                        IntOffset(offsetX.dp.roundToPx(), offsetY.dp.roundToPx())
                                    }
                                }
                                .pointerInput(Unit) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        val dragDpX = dragAmount.x / density.density
                                        val dragDpY = dragAmount.y / density.density
                                        offsetX += dragDpX
                                        offsetY += dragDpY
                                        viewModel.updateTextBlockPosition(block.id, offsetX, offsetY)
                                    }
                                }
                                .let {
                                    if (isSelected) {
                                        it.border(BorderStroke(2.dp, PinkColor), RoundedCornerShape(8.dp))
                                            .background(PinkColor.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                    } else {
                                        it.border(BorderStroke(1.dp, Color.Transparent), RoundedCornerShape(8.dp))
                                    }
                                }
                                .clickable { selectedBlockId = if (selectedBlockId == block.id) null else block.id }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = block.text,
                                fontSize = block.fontSize.sp,
                                fontWeight = if (block.isBold) FontWeight.Black else FontWeight.Bold,
                                color = Color(android.graphics.Color.parseColor(block.colorHex))
                            )
                            
                            if (isSelected) {
                                // Precision visual nodes
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(PinkColor, RoundedCornerShape(4.dp))
                                        .border(BorderStroke(1.2.dp, Color.White), RoundedCornerShape(4.dp))
                                        .align(Alignment.TopStart)
                                        .offset((-4).dp, (-4).dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(PinkColor, RoundedCornerShape(4.dp))
                                        .border(BorderStroke(1.2.dp, Color.White), RoundedCornerShape(4.dp))
                                        .align(Alignment.TopEnd)
                                        .offset(4.dp, (-4).dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(PinkColor, RoundedCornerShape(4.dp))
                                        .border(BorderStroke(1.2.dp, Color.White), RoundedCornerShape(4.dp))
                                        .align(Alignment.BottomStart)
                                        .offset((-4).dp, 4.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(PinkColor, RoundedCornerShape(4.dp))
                                        .border(BorderStroke(1.2.dp, Color.White), RoundedCornerShape(4.dp))
                                        .align(Alignment.BottomEnd)
                                        .offset(4.dp, 4.dp)
                                )
                            }
                        }
                    }
                }
            }
            }
            
            // Floating Settings Panel hub for selected elements
            AnimatedVisibility(visible = selectedBlockId != null) {
                val activeId = selectedBlockId
                if (activeId != null) {
                    val block = pdfCanvas.textBlocks.find { it.id == activeId }
                    val imageBlock = pdfCanvas.imageBlocks.find { it.id == activeId }
                    
                    if (block != null) {
                        Animated3DCard(
                            containerColor = Color.White,
                            borderColor = Color(0xFFCBD5E1),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        "Size",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        color = Color(0xFF475569)
                                    )
                                    
                                    Animated3DIconButton(
                                        icon = Icons.Default.RemoveCircleOutline,
                                        onClick = {
                                            viewModel.updateTextBlock(block.id, block.text, block.fontSize - 2f, block.isBold, block.colorHex)
                                        },
                                        containerColor = Color(0xFFF1F5F9),
                                        contentColor = Color(0xFF334155),
                                        modifier = Modifier.size(34.dp)
                                    )
                                    
                                    Text(
                                        "${block.fontSize.toInt()}sp",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                    
                                    Animated3DIconButton(
                                        icon = Icons.Default.AddCircleOutline,
                                        onClick = {
                                            viewModel.updateTextBlock(block.id, block.text, block.fontSize + 2f, block.isBold, block.colorHex)
                                        },
                                        containerColor = Color(0xFFF1F5F9),
                                        contentColor = Color(0xFF334155),
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Animated3DIconButton(
                                        icon = Icons.Default.FormatBold,
                                        onClick = {
                                            viewModel.updateTextBlock(block.id, block.text, block.fontSize, !block.isBold, block.colorHex)
                                        },
                                        containerColor = if (block.isBold) PinkColor.copy(alpha = 0.15f) else Color(0xFFF1F5F9),
                                        contentColor = if (block.isBold) PinkColor else Color(0xFF334155),
                                        modifier = Modifier.size(34.dp)
                                    )
                                    
                                    Animated3DIconButton(
                                        icon = Icons.Default.Delete,
                                        onClick = {
                                            viewModel.removeTextBlock(block.id)
                                            selectedBlockId = null
                                        },
                                        containerColor = Color(0xFFFEE2E2),
                                        contentColor = Color(0xFFEF4444),
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                        }
                    } else if (imageBlock != null) {
                        Animated3DCard(
                            containerColor = Color.White,
                            borderColor = Color(0xFFCBD5E1),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("W", fontWeight = FontWeight.Black, fontSize = 11.sp, color = Color(0xFF475569))
                                        
                                        Animated3DIconButton(
                                            icon = Icons.Default.Remove,
                                            onClick = {
                                                viewModel.updateImageBlockSize(imageBlock.id, maxOf(40f, imageBlock.width - 20f), imageBlock.height)
                                            },
                                            containerColor = Color(0xFFF1F5F9),
                                            contentColor = Color(0xFF334155),
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Text("${imageBlock.width.toInt()}dp", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        Animated3DIconButton(
                                            icon = Icons.Default.Add,
                                            onClick = {
                                                viewModel.updateImageBlockSize(imageBlock.id, minOf(400f, imageBlock.width + 20f), imageBlock.height)
                                            },
                                            containerColor = Color(0xFFF1F5F9),
                                            contentColor = Color(0xFF334155),
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("H", fontWeight = FontWeight.Black, fontSize = 11.sp, color = Color(0xFF475569))
                                        
                                        Animated3DIconButton(
                                            icon = Icons.Default.Remove,
                                            onClick = {
                                                viewModel.updateImageBlockSize(imageBlock.id, imageBlock.width, maxOf(40f, imageBlock.height - 20f))
                                            },
                                            containerColor = Color(0xFFF1F5F9),
                                            contentColor = Color(0xFF334155),
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Text("${imageBlock.height.toInt()}dp", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        Animated3DIconButton(
                                            icon = Icons.Default.Add,
                                            onClick = {
                                                viewModel.updateImageBlockSize(imageBlock.id, imageBlock.width, minOf(600f, imageBlock.height + 20f))
                                            },
                                            containerColor = Color(0xFFF1F5F9),
                                            contentColor = Color(0xFF334155),
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    
                                    Animated3DIconButton(
                                        icon = Icons.Default.Delete,
                                        onClick = {
                                            viewModel.removeImageBlock(imageBlock.id)
                                            selectedBlockId = null
                                        },
                                        containerColor = Color(0xFFFEE2E2),
                                        contentColor = Color(0xFFEF4444),
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                
                                // Image Filters Row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF1F5F9), RoundedCornerShape(10.dp))
                                        .padding(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("Filter", fontWeight = FontWeight.Black, fontSize = 11.sp, color = Color(0xFF475569), modifier = Modifier.padding(horizontal = 6.dp))
                                    val imgFilters = listOf("NORMAL", "B&W", "GRAYSCALE", "BOOST", "SEPIA", "RETRO")
                                    imgFilters.forEach { f ->
                                        val active = imageBlock.filterType == f
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (active) PinkColor else Color.Transparent)
                                                .clickable { viewModel.updateImageBlockFilter(imageBlock.id, f) }
                                                .padding(vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = f,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = if (active) Color.White else Color(0xFF64748B)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add block popup
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Insert Text Block") },
            text = {
                OutlinedTextField(
                    value = dialogText,
                    onValueChange = { dialogText = it },
                    label = { Text("Enter text content") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (dialogText.isNotEmpty()) {
                            viewModel.addTextBlock(dialogText, 150f, 250f)
                            dialogText = ""
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ==========================================
// 3. 4K IMAGE UP SCALER SCREEN
// ==========================================

@Composable
fun ImageUpscalerScreen(viewModel: SuiteViewModel) {
    val input by viewModel.inputImage.collectAsStateWithLifecycle()
    val output by viewModel.upscaledImage.collectAsStateWithLifecycle()
    val isUpscaling by viewModel.isUpscaling.collectAsStateWithLifecycle()
    val stats by viewModel.upscaleStats.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current
    var showComparison by remember { mutableStateOf(false) }

    // Native photo picker launcher
    val pickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            val bitmap = loadBitmapFromUri(context, it)
            if (bitmap != null) {
                viewModel.setInputImage(bitmap)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("upscaler_screen")
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // App bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo("DASHBOARD") }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("4K Local Super Resolution", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Image comparison slots
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (input == null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Image, contentDescription = "Placeholder", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(56.dp))
                    
                    Animated3DButton(
                        text = "Pick Photo from Device",
                        onClick = {
                            pickerLauncher.launch(
                                androidx.activity.result.PickVisualMediaRequest(
                                    androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        icon = Icons.Default.PhotoLibrary,
                        containerColor = GreenColor,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    Animated3DButton(
                        text = "Load Sample Photo",
                        onClick = { viewModel.setInputImage(SampleDataGenerator.createSampleLowResPhoto()) },
                        icon = Icons.Default.Image,
                        containerColor = BlueColor,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Text("Fully secure offline AI upscaling.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    val activeImage = if (showComparison && output != null) output else input
                    activeImage?.let {
                        androidx.compose.foundation.Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = "Preview",
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Before/After slide badge
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.75f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val label = if (showComparison && output != null) "4K UPSCALED (3840p)" else "ORIGINAL (256p)"
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (showComparison && output != null) GreenColor else OrangeColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Performance Logs Console
        if (stats.isNotEmpty() || isUpscaling) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("ENGINE DIAGNOSTIC CONSOLE:", color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isUpscaling) "Processing local upscaler matrices..." else stats,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }

        if (isUpscaling) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outline
            )
        }

        // Action panel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (input != null) {
                Animated3DButton(
                    text = "Reset",
                    onClick = { viewModel.setInputImage(null) },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }

            if (output != null) {
                Animated3DButton(
                    text = if (showComparison) "See Original" else "See 4K details",
                    onClick = { showComparison = !showComparison },
                    containerColor = GreenColor,
                    modifier = Modifier.weight(1f)
                )
                Animated3DButton(
                    text = "Download 4K",
                    onClick = {
                        viewModel.downloadBitmapToDevice(context, output!!, "upscaled_4k") { msg ->
                            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                        }
                    },
                    icon = Icons.Default.FileDownload,
                    containerColor = Color(0xFF6366F1),
                    modifier = Modifier.weight(1f)
                )
            } else if (input != null) {
                Animated3DButton(
                    text = if (isUpscaling) "Upscaling..." else "Upscale to 4K",
                    onClick = { viewModel.process4KUpscale() },
                    icon = Icons.Default.AutoAwesome,
                    containerColor = BlueColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ==========================================
// 4. BACKGROUND REMOVER SCREEN
// ==========================================

@Composable
fun BgRemoverScreen(viewModel: SuiteViewModel) {
    val input by viewModel.bgRemoveInput.collectAsStateWithLifecycle()
    val output by viewModel.bgRemovedImage.collectAsStateWithLifecycle()
    val tolerance by viewModel.bgTolerance.collectAsStateWithLifecycle()
    val isRemoving by viewModel.isRemovingBg.collectAsStateWithLifecycle()
    val targetColor by viewModel.selectedBgColor.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current

    // Native photo picker launcher
    val pickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            val bitmap = loadBitmapFromUri(context, it)
            if (bitmap != null) {
                viewModel.setBgRemoveInput(bitmap)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("bg_remover_screen")
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // App bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo("DASHBOARD") }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Chroma-Cut Background Eraser", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Image canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (input == null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.ContentCut, contentDescription = "Cutout placeholder", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(56.dp))
                    
                    Animated3DButton(
                        text = "Pick Image from Device",
                        onClick = {
                            pickerLauncher.launch(
                                androidx.activity.result.PickVisualMediaRequest(
                                    androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        icon = Icons.Default.PhotoLibrary,
                        containerColor = GreenColor,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    Animated3DButton(
                        text = "Load Sample Logo",
                        onClick = { viewModel.setBgRemoveInput(SampleDataGenerator.createSampleBgRemovalLogo()) },
                        icon = Icons.Default.ContentCut,
                        containerColor = BlueColor,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Text("Fully local threshold background eraser.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    val renderImage = output ?: input
                    renderImage?.let {
                        androidx.compose.foundation.Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = "Chroma Preview",
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Instruction badge overlays
                    Card(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.8f))
                    ) {
                        Text(
                            text = "💡 Tap background inside image or adjust tolerance below.",
                            color = Color.White,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cutout sensitivity slider
        if (input != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Erase Sensitivity Tolerance:", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("${(tolerance * 100).toInt()}%", color = GreenColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = tolerance,
                        onValueChange = { viewModel.updateBgTolerance(it) },
                        colors = SliderDefaults.colors(
                            thumbColor = GreenColor,
                            activeTrackColor = GreenColor,
                            inactiveTrackColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
            }
        }

        // Progress bar
        if (isRemoving) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                color = GreenColor,
                trackColor = MaterialTheme.colorScheme.outline
            )
        }

        // Action Panel
        if (input != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Animated3DButton(
                    text = "Clear",
                    onClick = { viewModel.setBgRemoveInput(null) },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (output != null) {
                    Animated3DButton(
                        text = "Save to Vault",
                        onClick = { viewModel.saveBgRemovedToHistory() },
                        icon = Icons.Default.Save,
                        containerColor = GreenColor,
                        modifier = Modifier.weight(1.2f)
                    )
                    Animated3DButton(
                        text = "Download",
                        onClick = {
                            viewModel.downloadBitmapToDevice(context, output!!, "nobg") { msg ->
                                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                            }
                        },
                        icon = Icons.Default.FileDownload,
                        containerColor = Color(0xFF6366F1),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// ==========================================
// 5. OFFICE CONVERTER SCREEN (WORD ↔ EXCEL)
// ==========================================

@Composable
fun OfficeConverterScreen(viewModel: SuiteViewModel) {
    val spreadsheet by viewModel.activeSpreadsheet.collectAsStateWithLifecycle()
    val wordDoc by viewModel.activeWordDoc.collectAsStateWithLifecycle()
    val sheetName by viewModel.spreadsheetName.collectAsStateWithLifecycle()
    val docName by viewModel.wordDocName.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("SPREADSHEET") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("office_converter_screen")
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // App header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo("DASHBOARD") }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Office Workbook & Converters", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }

        // Work Space Tabs
        TabRow(
            selectedTabIndex = if (activeTab == "SPREADSHEET") 0 else 1,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = activeTab == "SPREADSHEET",
                onClick = { activeTab = "SPREADSHEET" },
                text = { Text("Excel Spreadsheet Grid", color = if (activeTab == "SPREADSHEET") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
            )
            Tab(
                selected = activeTab == "WORD",
                onClick = { activeTab = "WORD" },
                text = { Text("Word Document Report", color = if (activeTab == "WORD") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeTab == "SPREADSHEET") {
            // Excel sheet panel
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // Name & Convert
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedTextField(
                        value = sheetName,
                        onValueChange = { viewModel.updateSpreadsheetName(it) },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.weight(1.2f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { viewModel.convertExcelToWord() },
                        colors = ButtonDefaults.buttonColors(containerColor = OrangeColor),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Transform, contentDescription = "Convert")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export to Word", fontSize = 10.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "💡 Type numbers in cells. Row 6 calculates totals dynamically via =SUM().",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Interactive Grid Table (6 Columns x 10 Rows)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        // Header Letters Column row
                        item {
                            Row(modifier = Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 40.dp, height = 30.dp)
                                        .border(0.5.dp, MaterialTheme.colorScheme.outline),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("#", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                for (colIdx in 0 until 6) {
                                    val colChar = ('A'.toInt() + colIdx).toChar().toString()
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(30.dp)
                                            .border(0.5.dp, MaterialTheme.colorScheme.outline),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(colChar, color = MaterialTheme.colorScheme.onSurface, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Matrix grid rows
                        items(10) { rowIdx ->
                            val rowNum = rowIdx + 1
                            Row {
                                // Row numbering header cell
                                Box(
                                    modifier = Modifier
                                        .size(width = 40.dp, height = 40.dp)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                        .border(0.5.dp, MaterialTheme.colorScheme.outline),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(rowNum.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }

                                // Interactive Cells columns
                                for (colIdx in 0 until 6) {
                                    val colChar = ('A'.toInt() + colIdx).toChar().toString()
                                    val cellId = "$colChar$rowNum"
                                    val cellVal = spreadsheet.cells[cellId] ?: ""
                                    val evaluated = viewModel.getCellEvaluatedValue(cellId)

                                    var isEditing by remember { mutableStateOf(false) }
                                    var textState by remember { mutableStateOf(cellVal) }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                            .border(0.5.dp, MaterialTheme.colorScheme.outline)
                                            .background(if (cellId.endsWith("6")) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                            .clickable { isEditing = true },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isEditing) {
                                            OutlinedTextField(
                                                value = textState,
                                                onValueChange = {
                                                    textState = it
                                                    viewModel.updateSpreadsheetCell(cellId, it)
                                                },
                                                textStyle = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                                ),
                                                modifier = Modifier.fillMaxSize(),
                                                singleLine = true,
                                                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { isEditing = false })
                                            )
                                        } else {
                                            Text(
                                                text = evaluated,
                                                color = if (cellId.endsWith("6")) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                                fontSize = 11.sp,
                                                fontWeight = if (cellId.endsWith("6")) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.saveOfficeDocToHistory("SPREADSHEET") },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Spreadsheet Workbook")
                }
            }
        } else {
            // Word document panel
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // Name & Convert Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedTextField(
                        value = docName,
                        onValueChange = { viewModel.updateWordDocName(it) },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.weight(1.2f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { viewModel.convertWordToExcel() },
                        colors = ButtonDefaults.buttonColors(containerColor = OrangeColor),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Transform, contentDescription = "Convert")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export to Excel", fontSize = 10.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Word Doc Editor Paper Workspace
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                        .padding(16.dp)
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Title
                        item {
                            Text(
                                text = wordDoc.title,
                                style = MaterialTheme.typography.headlineSmall.copy(color = Color.Black, fontWeight = FontWeight.Bold)
                            )
                        }

                        // Paragraphs list
                        itemsIndexed(wordDoc.paragraphs) { idx, p ->
                            var editedText by remember { mutableStateOf(p) }
                            var isFocusEd by remember { mutableStateOf(false) }

                            Column {
                                if (isFocusEd) {
                                    OutlinedTextField(
                                        value = editedText,
                                        onValueChange = {
                                            editedText = it
                                            viewModel.updateWordParagraph(idx, it)
                                        },
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.Black),
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.DarkGray),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(onClick = { isFocusEd = false }) {
                                            Text("Save paragraph", color = Color.Black)
                                        }
                                        TextButton(onClick = { viewModel.removeWordParagraph(idx) }) {
                                            Text("Remove", color = Color.Red)
                                        }
                                    }
                                } else {
                                    Text(
                                        text = p,
                                        color = Color.DarkGray,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { isFocusEd = true }
                                            .padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // Styled Extracted report table grid inside Word Page
                        if (wordDoc.tableRows.isNotEmpty()) {
                            item {
                                Column(modifier = Modifier.padding(top = 12.dp)) {
                                    Text("Operational Metrics Grid Table:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            wordDoc.tableRows.forEach { row ->
                                                Row(modifier = Modifier.fillMaxWidth()) {
                                                    row.forEach { text ->
                                                        Text(
                                                            text = text,
                                                            color = Color.Black,
                                                            fontSize = 11.sp,
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .border(0.5.dp, Color.LightGray)
                                                                .padding(4.dp),
                                                            fontWeight = if (row == wordDoc.tableRows.first()) FontWeight.Bold else FontWeight.Normal
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.saveOfficeDocToHistory("WORD") },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Word Document Report")
                }
            }
        }
    }
}

// ==========================================
// 6. PPT SLIDES software SCREEN
// ==========================================

@Composable
fun PptSlidesScreen(viewModel: SuiteViewModel) {
    val deck by viewModel.presentationDeck.collectAsStateWithLifecycle()
    val activeIdx by viewModel.currentSlideIndex.collectAsStateWithLifecycle()
    val isSlideshow by viewModel.isSlideshowMode.collectAsStateWithLifecycle()
    val deckName by viewModel.presentationName.collectAsStateWithLifecycle()

    val currentSlide = if (activeIdx in deck.slides.indices) deck.slides[activeIdx] else null

    if (isSlideshow && currentSlide != null) {
        // FULL SCREEN PRESENTATION MODE WITH ANIMATIONS
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(android.graphics.Color.parseColor(currentSlide.backgroundGradientStart)),
                            Color(android.graphics.Color.parseColor(currentSlide.backgroundGradientEnd))
                        )
                    )
                    drawRect(brush)
                }
                .clickable { viewModel.nextSlide() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = currentSlide.title,
                    style = MaterialTheme.typography.displayMedium.copy(color = Color.White, fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = currentSlide.bodyText,
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.LightGray),
                    textAlign = TextAlign.Center
                )

                // Optional floating visual shape overlay
                if (currentSlide.shapeType != "NONE") {
                    Spacer(modifier = Modifier.height(48.dp))
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(
                                when (currentSlide.shapeType) {
                                    "CIRCLE" -> CircleShape
                                    "RECTANGLE" -> RoundedCornerShape(12.dp)
                                    else -> RoundedCornerShape(0.dp)
                                }
                            )
                            .background(Color(android.graphics.Color.parseColor(currentSlide.shapeColor)))
                    )
                }
            }

            // Close Presentation button
            IconButton(
                onClick = { viewModel.setSlideshowMode(false) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close Slideshow", tint = Color.White)
            }

            // Swipe/Navigation controls
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IconButton(
                    onClick = { viewModel.prevSlide() },
                    modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous", tint = Color.White)
                }
                IconButton(
                    onClick = { viewModel.nextSlide() },
                    modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next", tint = Color.White)
                }
            }
        }
    } else {
        // STANDARD DECK BUILDER EDITOR WORKSPACE
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("ppt_slides_screen")
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            // Header bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo("DASHBOARD") }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = deckName,
                    onValueChange = { viewModel.updatePresentationName(it) },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        focusedBorderColor = VioletColor,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = { viewModel.setSlideshowMode(true) },
                    colors = ButtonDefaults.buttonColors(containerColor = VioletColor)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Present")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Present")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Slides list thumbnail strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Presentation Slides:", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = { viewModel.addSlide() }) {
                    Icon(Icons.Default.Add, contentDescription = "Add slide", tint = VioletColor)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Slide miniatures strip row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                deck.slides.forEachIndexed { idx, slide ->
                    val active = activeIdx == idx
                    Box(
                        modifier = Modifier
                            .size(width = 90.dp, height = 60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                2.dp,
                                if (active) VioletColor else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(8.dp)
                            )
                            .drawBehind {
                                val brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(android.graphics.Color.parseColor(slide.backgroundGradientStart)),
                                        Color(android.graphics.Color.parseColor(slide.backgroundGradientEnd))
                                    )
                                )
                                drawRect(brush)
                            }
                            .clickable { viewModel.selectSlide(idx) }
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = slide.title,
                            color = Color.White,
                            fontSize = 8.sp,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Active visual workspace
            if (currentSlide != null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .drawBehind {
                            val brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(android.graphics.Color.parseColor(currentSlide.backgroundGradientStart)),
                                    Color(android.graphics.Color.parseColor(currentSlide.backgroundGradientEnd))
                                )
                            )
                            drawRect(brush)
                        }
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = currentSlide.title,
                            style = MaterialTheme.typography.headlineMedium.copy(color = Color.White, fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = currentSlide.bodyText,
                            style = MaterialTheme.typography.bodyLarge.copy(color = Color.LightGray),
                            textAlign = TextAlign.Center
                        )

                        if (currentSlide.shapeType != "NONE") {
                            Spacer(modifier = Modifier.height(24.dp))
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(
                                        when (currentSlide.shapeType) {
                                            "CIRCLE" -> CircleShape
                                            "RECTANGLE" -> RoundedCornerShape(8.dp)
                                            else -> RoundedCornerShape(0.dp)
                                        }
                                    )
                                    .background(Color(android.graphics.Color.parseColor(currentSlide.shapeColor)))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Editing control forms
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            OutlinedTextField(
                                value = currentSlide.title,
                                onValueChange = {
                                    viewModel.updateActiveSlide(
                                        it,
                                        currentSlide.bodyText,
                                        currentSlide.layoutType,
                                        currentSlide.shapeType,
                                        currentSlide.backgroundGradientStart,
                                        currentSlide.backgroundGradientEnd
                                    )
                                },
                                label = { Text("Slide Heading") },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedBorderColor = VioletColor,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = currentSlide.bodyText,
                                onValueChange = {
                                    viewModel.updateActiveSlide(
                                        currentSlide.title,
                                        it,
                                        currentSlide.layoutType,
                                        currentSlide.shapeType,
                                        currentSlide.backgroundGradientStart,
                                        currentSlide.backgroundGradientEnd
                                    )
                                },
                                label = { Text("Slide Body Content") },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedBorderColor = VioletColor,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Shapes selection row
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Geometric Shape:", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("NONE", "CIRCLE", "RECTANGLE").forEach { shape ->
                                        val active = currentSlide.shapeType == shape
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (active) VioletColor else MaterialTheme.colorScheme.outline)
                                                .clickable {
                                                    viewModel.updateActiveSlide(
                                                        currentSlide.title,
                                                        currentSlide.bodyText,
                                                        currentSlide.layoutType,
                                                        shape,
                                                        currentSlide.backgroundGradientStart,
                                                        currentSlide.backgroundGradientEnd
                                                    )
                                                }
                                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Text(shape, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        // Save Slide deck
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.removeSlide(activeIdx) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Delete Slide")
                                }
                                Button(
                                    onClick = { viewModel.saveDeckToHistory() },
                                    colors = ButtonDefaults.buttonColors(containerColor = GreenColor),
                                    modifier = Modifier.weight(1.5f)
                                ) {
                                    Text("Save Presentation")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. OCR SCANNER SCREEN
// ==========================================

@Composable
fun OcrScannerScreen(viewModel: SuiteViewModel) {
    val img by viewModel.ocrImage.collectAsStateWithLifecycle()
    val status by viewModel.ocrStatus.collectAsStateWithLifecycle()
    val text by viewModel.extractedText.collectAsStateWithLifecycle()
    val isScanning by viewModel.isOcrScanning.collectAsStateWithLifecycle()
    val zones by viewModel.ocrZones.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current
    val clipboard = LocalClipboardManager.current

    // Native photo picker launcher
    val pickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            val bitmap = loadBitmapFromUri(context, it)
            if (bitmap != null) {
                viewModel.setOcrImage(bitmap)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ocr_scanner_screen")
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // App header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo("DASHBOARD") }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Offline OCR Text Recognition", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Document viewport board
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (img == null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.DocumentScanner, contentDescription = "Scanner", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(56.dp))
                    
                    Animated3DButton(
                        text = "Pick Document from Device",
                        onClick = {
                            pickerLauncher.launch(
                                androidx.activity.result.PickVisualMediaRequest(
                                    androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        icon = Icons.Default.PhotoLibrary,
                        containerColor = GreenColor,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    Animated3DButton(
                        text = "Load Sample Invoice",
                        onClick = { viewModel.setOcrImage(SampleDataGenerator.createSampleInvoice()) },
                        icon = Icons.Default.DocumentScanner,
                        containerColor = BlueColor,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Text("Perform offline scanner segmentation", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    androidx.compose.foundation.Image(
                        bitmap = img!!.asImageBitmap(),
                        contentDescription = "Ocr Target",
                        modifier = Modifier.fillMaxSize()
                    )

                    // Bounding Box zone overlays!
                    zones.forEach { zone ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .drawBehind {
                                    // Render a translucent highlighted green rectangle over recognized text coordinates
                                    val leftPx = zone.left * size.width
                                    val topPx = zone.top * size.height
                                    val rightPx = zone.right * size.width
                                    val bottomPx = zone.bottom * size.height

                                    drawRect(
                                        color = Color(0x3310B981),
                                        topLeft = Offset(leftPx, topPx),
                                        size = androidx.compose.ui.geometry.Size(rightPx - leftPx, bottomPx - topPx)
                                    )
                                    // Boundary lines
                                    drawRect(
                                        color = Color(0xFF10B981),
                                        topLeft = Offset(leftPx, topPx),
                                        size = androidx.compose.ui.geometry.Size(rightPx - leftPx, bottomPx - topPx),
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                                    )
                                }
                        )
                    }

                    // Scan lines dynamic animation effect
                    if (isScanning) {
                        var scanY by remember { mutableStateOf(0f) }
                        LaunchedEffect(key1 = isScanning) {
                            while (isScanning) {
                                scanY = 0f
                                while (scanY < 1f) {
                                    scanY += 0.05f
                                    delay(40)
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.01f)
                                .offset(y = 300.dp * scanY) // Simple scan-line offset movement
                                .background(CyanColor)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Diagnostic logger Console
        if (status.isNotEmpty() || isScanning) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = CyanColor,
                        strokeWidth = 2.dp,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(end = 4.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(status, color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Copied Text / Result editor pane
        if (text.isNotEmpty() && !isScanning) {
            Card(
                modifier = Modifier
                    .weight(0.7f)
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recognized Document Text:", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        IconButton(onClick = { clipboard.setText(AnnotatedString(text)) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy text", tint = CyanColor)
                        }
                    }
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        item {
                            Text(text = text, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }

        // Action controls
        if (img != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.setOcrImage(null) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Clear")
                }
                if (text.isEmpty()) {
                    Button(
                        onClick = { viewModel.runOcrEngine() },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanColor),
                        modifier = Modifier.weight(1.5f),
                        enabled = !isScanning
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Perform OCR Extraction")
                    }
                }
            }
        }
    }
}

// ==========================================
// 8. BATCH FILE PROCESSOR SCREEN
// ==========================================

@Composable
fun BatchProcessorScreen(viewModel: SuiteViewModel) {
    val queue by viewModel.batchQueue.collectAsStateWithLifecycle()
    val isBatching by viewModel.isBatchProcessing.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    // Launcher for selecting multiple upscaling images from device
    val upscalerPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val fileNames = uris.map { getFileName(context, it) }
            viewModel.addFilesToBatch(fileNames, "4K Upscale")
        }
    }

    // Launcher for selecting multiple background removal images from device
    val bgPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val fileNames = uris.map { getFileName(context, it) }
            viewModel.addFilesToBatch(fileNames, "Chroma Cut Bg")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("batch_processor_screen")
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top app header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo("DASHBOARD") }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("High-Speed Batch Queue Console", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Batch Queue Controller cards
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Select Queue Tasks Actions:", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            upscalerPickerLauncher.launch(
                                androidx.activity.result.PickVisualMediaRequest(
                                    androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoColor),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Pick Upscales", fontSize = 10.sp)
                    }

                    Button(
                        onClick = {
                            bgPickerLauncher.launch(
                                androidx.activity.result.PickVisualMediaRequest(
                                    androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenColor),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Pick Bg Cuts", fontSize = 10.sp)
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Secondary demo triggers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = {
                            viewModel.addFilesToBatch(
                                listOf("demo_shot_A.png", "demo_shot_B.png"),
                                "4K Upscale"
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("+ Demo Upscales", fontSize = 9.sp, color = IndigoColor)
                    }
                    
                    TextButton(
                        onClick = {
                            viewModel.addFilesToBatch(
                                listOf("demo_logo_1.png", "demo_logo_2.png"),
                                "Chroma Cut Bg"
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("+ Demo Bg Cuts", fontSize = 9.sp, color = GreenColor)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main Queue list monitor console
        Card(
            modifier = Modifier
                .height(300.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ACTIVE PROCESSING CONSOLE LOGS:", color = IndigoColor, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                    if (queue.isNotEmpty() && !isBatching) {
                        TextButton(onClick = { viewModel.clearBatchQueue() }) {
                            Text("Clear log", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (queue.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Dvr, contentDescription = "Terminal empty", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Console stream idle.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(queue) { task ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(0.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Terminal, contentDescription = "Cli", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${task.name} -> ${task.action}",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = task.progress,
                                        modifier = Modifier.fillMaxWidth(),
                                        color = IndigoColor,
                                        trackColor = MaterialTheme.colorScheme.outline
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = task.status,
                                    color = if (task.status == "Completed") GreenColor else OrangeColor,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Batch launcher panel
        if (queue.isNotEmpty()) {
            Button(
                onClick = { viewModel.runBatchProcessing() },
                colors = ButtonDefaults.buttonColors(containerColor = IndigoColor),
                modifier = Modifier.fillMaxWidth(),
                enabled = !isBatching
            ) {
                Icon(Icons.Default.PlayCircle, contentDescription = "Run batch")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Process Queue Sequence")
            }
        }
    }
}

// ==========================================
// 9. PDF SAFE-CABINET SCREEN
// ==========================================

@Composable
fun PdfCabinetScreen(viewModel: SuiteViewModel) {
    val files by viewModel.historyFiles.collectAsStateWithLifecycle()
    val folders by viewModel.folders.collectAsStateWithLifecycle()
    val currentFolderId by viewModel.currentFolderId.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var showNewFolderInput by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var showNewPdfInput by remember { mutableStateOf(false) }
    var newPdfName by remember { mutableStateOf("") }

    var showFolderCreateDialog by remember { mutableStateOf(false) }

    // File launcher for importing external PDFs
    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.importExternalPdfToFolder(context, it, currentFolderId)
            Toast.makeText(context, "Imported external PDF into cabinet", Toast.LENGTH_SHORT).show()
        }
    }

    // Breadcrumbs computation
    val breadcrumbs = remember(folders, currentFolderId) {
        val list = mutableListOf<com.example.data.Folder>()
        var currentId = currentFolderId
        while (currentId != null) {
            val f = folders.find { it.id == currentId }
            if (f != null) {
                list.add(0, f)
                currentId = f.parentId
            } else {
                break
            }
        }
        list
    }

    val currentFolderName = breadcrumbs.lastOrNull()?.name ?: "Root Cabinet"

    if (showFolderCreateDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { 
                showFolderCreateDialog = false
                newFolderName = ""
            },
            title = {
                Text(
                    text = "Create Subfolder",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter a name for the new folder inside '${currentFolderName}':",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it },
                        placeholder = { Text("e.g. Work, Study, Receipts") },
                        modifier = Modifier.fillMaxWidth().testTag("folder_name_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF10B981),
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newFolderName.isNotBlank()) {
                            viewModel.createFolder(newFolderName, currentFolderId)
                            newFolderName = ""
                            showFolderCreateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Text("Create", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showFolderCreateDialog = false
                        newFolderName = ""
                    }
                ) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            androidx.compose.material3.ExtendedFloatingActionButton(
                onClick = { showFolderCreateDialog = true },
                icon = { Icon(Icons.Default.CreateNewFolder, contentDescription = "Create New Folder", tint = Color.White) },
                text = { Text("New Folder", color = Color.White, fontWeight = FontWeight.Black) },
                containerColor = Color(0xFF10B981),
                elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                modifier = Modifier.testTag("new_folder_fab")
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // High density Header with back navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Back Button with 3D shadow effect
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { viewModel.navigateTo("DASHBOARD") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column {
                    Text(
                        text = "PDF Safe-Cabinet",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )
                    Text(
                        text = "SECURE LOCAL STORAGE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF10B981),
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }

            // Folder icon with neon green background
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF10B981).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FolderSpecial,
                    contentDescription = "Cabinet",
                    tint = Color(0xFF10B981)
                )
            }
        }

        // Global Search Bar with Neon Green Theme
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth().testTag("global_search_input"),
            placeholder = { 
                Text(
                    text = "Search PDFs by name, content, or metadata...",
                    style = MaterialTheme.typography.bodyMedium
                ) 
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = if (searchQuery.isNotEmpty()) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF10B981),
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)
            ),
            textStyle = MaterialTheme.typography.bodyMedium
        )

        // Main content list
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (searchQuery.isNotBlank()) {
                // GLOBAL SEARCH MODE
                val query = searchQuery.trim().lowercase()
                val matchingFiles = files.filter { 
                    it.type == "PDF" && (
                        it.name.lowercase().contains(query) || 
                        it.details.lowercase().contains(query)
                    )
                }
                val matchingFolders = folders.filter { 
                    it.name.lowercase().contains(query)
                }

                item {
                    Text(
                        text = "GLOBAL SEARCH RESULTS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF10B981),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                if (matchingFolders.isEmpty() && matchingFiles.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "No results",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "No folders or files match '$searchQuery'",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Matching Folders
                if (matchingFolders.isNotEmpty()) {
                    item {
                        Text(
                            text = "Matching Folders (${matchingFolders.size})",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    items(matchingFolders.size) { index ->
                        val folder = matchingFolders[index]
                        val path = remember(folders, folder) {
                            val bread = mutableListOf<String>()
                            var parentId = folder.parentId
                            while (parentId != null) {
                                val p = folders.find { it.id == parentId }
                                if (p != null) {
                                    bread.add(0, p.name)
                                    parentId = p.parentId
                                } else break
                            }
                            if (bread.isEmpty()) "Root" else bread.joinToString(" > ")
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)), RoundedCornerShape(10.dp))
                                .clickable {
                                    searchQuery = "" // Reset search to enter context
                                    viewModel.setCurrentFolderId(folder.id)
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Folder,
                                    contentDescription = "Folder",
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = folder.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "Location: $path",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Go to",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Matching PDFs
                if (matchingFiles.isNotEmpty()) {
                    item {
                        Text(
                            text = "Matching Documents (${matchingFiles.size})",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    items(matchingFiles.size) { index ->
                        val file = matchingFiles[index]
                        val path = remember(folders, file) {
                            if (file.folderId == null) "Root"
                            else {
                                val bread = mutableListOf<String>()
                                var parentId = file.folderId
                                while (parentId != null) {
                                    val p = folders.find { it.id == parentId }
                                    if (p != null) {
                                        bread.add(0, p.name)
                                        parentId = p.parentId
                                    } else break
                                }
                                bread.joinToString(" > ")
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)), RoundedCornerShape(10.dp))
                                .clickable { viewModel.handleFileClickInCabinet(context, file) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = "PDF",
                                    tint = Color(0xFFEC4899),
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = file.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "Location: $path • ${file.details}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = { viewModel.loadPdfFromHistory(context, file) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit",
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.deleteHistoryItem(file.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

            } else {
                // STANDARD HIERARCHICAL FOLDER BROWSER
                item {
                    // Header Card with active location info & action row
                    Animated3DCard(
                        containerColor = MaterialTheme.colorScheme.surface,
                        borderColor = Color(0xFF10B981),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FolderSpecial,
                                            contentDescription = "Folder",
                                            tint = Color(0xFF10B981),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = currentFolderName,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.onSurface
                                            ),
                                            maxLines = 1
                                        )
                                    }

                                    // Interactive Breadcrumbs
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        Text(
                                            text = "Root",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.clickable { viewModel.setCurrentFolderId(null) }
                                        )
                                        breadcrumbs.forEachIndexed { index, folder ->
                                            Text(
                                                text = ">",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                            )
                                            Text(
                                                text = folder.name,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (index == breadcrumbs.lastIndex) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                modifier = Modifier.clickable { viewModel.setCurrentFolderId(folder.id) }
                                            )
                                        }
                                    }
                                }

                                // Quick action buttons
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (currentFolderId != null) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                                .clickable {
                                                    val parentId = breadcrumbs.getOrNull(breadcrumbs.size - 2)?.id
                                                    viewModel.setCurrentFolderId(parentId)
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = "Up",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    // Add Folder toggle
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF10B981).copy(alpha = 0.15f))
                                            .clickable { 
                                                showFolderCreateDialog = true
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CreateNewFolder,
                                            contentDescription = "New Folder",
                                            tint = Color(0xFF10B981),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    // Create PDF toggle
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFEC4899).copy(alpha = 0.15f))
                                            .clickable { 
                                                showNewPdfInput = !showNewPdfInput 
                                                showNewFolderInput = false
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PictureAsPdf,
                                            contentDescription = "New PDF",
                                            tint = Color(0xFFEC4899),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    // Import PDF External
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF3B82F6).copy(alpha = 0.15f))
                                            .clickable { pdfLauncher.launch("application/pdf") },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CloudUpload,
                                            contentDescription = "Import external PDF",
                                            tint = Color(0xFF3B82F6),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            // Dynamic inputs (New Folder / New PDF)
                            AnimatedVisibility(visible = showNewFolderInput) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = newFolderName,
                                        onValueChange = { newFolderName = it },
                                        placeholder = { Text("New folder name...") },
                                        modifier = Modifier.weight(1f),
                                        textStyle = MaterialTheme.typography.bodyMedium,
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF10B981),
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                        )
                                    )
                                    Animated3DButton(
                                        text = "Create",
                                        onClick = {
                                            if (newFolderName.isNotBlank()) {
                                                viewModel.createFolder(newFolderName, currentFolderId)
                                                newFolderName = ""
                                                showNewFolderInput = false
                                            }
                                        },
                                        containerColor = Color(0xFF10B981),
                                        modifier = Modifier.height(44.dp)
                                    )
                                }
                            }

                            AnimatedVisibility(visible = showNewPdfInput) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = newPdfName,
                                        onValueChange = { newPdfName = it },
                                        placeholder = { Text("New PDF canvas name...") },
                                        modifier = Modifier.weight(1f),
                                        textStyle = MaterialTheme.typography.bodyMedium,
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFFEC4899),
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                        )
                                    )
                                    Animated3DButton(
                                        text = "Open Canvas",
                                        onClick = {
                                            if (newPdfName.isNotBlank()) {
                                                viewModel.startNewPdfCanvas(newPdfName, currentFolderId)
                                                newPdfName = ""
                                                showNewPdfInput = false
                                            }
                                        },
                                        containerColor = Color(0xFFEC4899),
                                        modifier = Modifier.height(44.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // SUBFOLDERS IN ACTIVE FOLDER
                val activeFolders = folders.filter { it.parentId == currentFolderId }
                if (activeFolders.isNotEmpty()) {
                    item {
                        Text(
                            text = "Folders in ${if (currentFolderId == null) "Root" else currentFolderName}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                    }
                    items(activeFolders.size) { index ->
                        val folder = activeFolders[index]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)), RoundedCornerShape(10.dp))
                                .clickable { viewModel.setCurrentFolderId(folder.id) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Folder,
                                    contentDescription = "Folder",
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = folder.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                            IconButton(
                                onClick = { viewModel.deleteFolder(folder.id) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete Folder",
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // PDF FILES IN ACTIVE FOLDER
                val activeFiles = files.filter { it.folderId == currentFolderId && it.type == "PDF" }
                if (activeFiles.isNotEmpty()) {
                    item {
                        Text(
                            text = "Documents in ${if (currentFolderId == null) "Root" else currentFolderName}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        )
                    }
                    items(activeFiles.size) { index ->
                        val file = activeFiles[index]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)), RoundedCornerShape(10.dp))
                                .clickable { viewModel.handleFileClickInCabinet(context, file) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = "PDF",
                                    tint = Color(0xFFEC4899),
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = file.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = file.details,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                // Load in Editor Action
                                IconButton(
                                    onClick = { viewModel.loadPdfFromHistory(context, file) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit in Canvas",
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                if (currentFolderId != null) {
                                    // Move out of folder
                                    IconButton(
                                        onClick = { viewModel.moveFileToFolder(file.id, null) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DriveFileMove,
                                            contentDescription = "Move out to Root",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                // Delete file action
                                IconButton(
                                    onClick = { viewModel.deleteHistoryItem(file.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete File",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // EMPTY ACTIVE DIRECTORY STATE
                if (activeFolders.isEmpty() && activeFiles.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AllInbox,
                                contentDescription = "Empty",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No folders or files here yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // FILE-AWAY ORGANIZER
                val rootUnassignedFiles = files.filter { it.folderId == null && it.type == "PDF" }
                if (currentFolderId != null && rootUnassignedFiles.isNotEmpty()) {
                    item {
                        var expandOrganizer by remember { mutableStateOf(false) }
                        
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandOrganizer = !expandOrganizer },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoveToInbox,
                                        contentDescription = "Organize",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Organize Root Files Here (${rootUnassignedFiles.size})",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                }
                                Icon(
                                    imageVector = if (expandOrganizer) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = "Expand",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            AnimatedVisibility(visible = expandOrganizer) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rootUnassignedFiles.forEach { pdfFile ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(MaterialTheme.colorScheme.surface)
                                                .padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = pdfFile.name,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = MaterialTheme.colorScheme.onSurface
                                                ),
                                                maxLines = 1,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "FILE AWAY",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = Color(0xFF10B981),
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                modifier = Modifier
                                                    .clickable {
                                                        viewModel.moveFileToFolder(pdfFile.id, currentFolderId)
                                                    }
                                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

enum class ReadingFilter {
    NORMAL,
    NIGHT_INVERTED,
    SEPIA,
    DARK_DIM
}

@Composable
fun ZoomablePage(
    bitmap: android.graphics.Bitmap,
    contentDescription: String,
    colorFilter: ColorFilter?,
    modifier: Modifier = Modifier,
    onSingleTap: () -> Unit
) {
    var scale by remember(bitmap) { mutableStateOf(1f) }
    var offset by remember(bitmap) { mutableStateOf(Offset.Zero) }

    val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .pointerInput(bitmap) {
                detectTapGestures(
                    onDoubleTap = {
                        if (scale > 1f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 3f
                            offset = Offset.Zero
                        }
                    },
                    onTap = {
                        onSingleTap()
                    }
                )
            }
            .pointerInput(scale, bitmap) {
                if (scale > 1f) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val maxOffsetX = (size.width.toFloat() * (scale - 1f)) / 2f
                        val maxOffsetY = (size.height.toFloat() * (scale - 1f)) / 2f
                        offset = Offset(
                            x = (offset.x + dragAmount.x).coerceIn(-maxOffsetX, maxOffsetX),
                            y = (offset.y + dragAmount.y).coerceIn(-maxOffsetY, maxOffsetY)
                        )
                    }
                }
            }
            .pointerInput(bitmap) {
                detectTransformGestures { _, _, zoom, _ ->
                    if (zoom != 1f) {
                        val newScale = (scale * zoom).coerceIn(1f, 5f)
                        if (newScale == 1f) {
                            offset = Offset.Zero
                        }
                        scale = newScale
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Image(
            bitmap = imageBitmap,
            contentDescription = contentDescription,
            colorFilter = colorFilter,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                ),
            contentScale = androidx.compose.ui.layout.ContentScale.Fit
        )
    }
}

@Composable
fun PdfViewerScreen(viewModel: SuiteViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val name by viewModel.pdfViewerName.collectAsStateWithLifecycle()
    val pages by viewModel.pdfViewerPages.collectAsStateWithLifecycle()
    val isRendering by viewModel.isRenderingViewer.collectAsStateWithLifecycle()
    val localPath by viewModel.pdfViewerLocalFilePath.collectAsStateWithLifecycle()

    // Interactive States matching the native Google Files experience
    var isVerticalScroll by remember { mutableStateOf(true) }
    var readingFilter by remember { mutableStateOf(ReadingFilter.NORMAL) }
    var showUiControls by remember { mutableStateOf(true) }
    var showComfortMenu by remember { mutableStateOf(false) }
    var activePageIndex by remember { mutableStateOf(0) }
    var showJumpDialog by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    // Scroll States
    val lazyListState = rememberLazyListState()
    val pagerState = rememberPagerState(pageCount = { pages.size })

    // Synchronize page states
    if (isVerticalScroll) {
        val firstVisibleItemIndex = lazyListState.firstVisibleItemIndex
        LaunchedEffect(firstVisibleItemIndex) {
            if (pages.isNotEmpty() && firstVisibleItemIndex < pages.size) {
                activePageIndex = firstVisibleItemIndex
            }
        }
    } else {
        val currentPage = pagerState.currentPage
        LaunchedEffect(currentPage) {
            if (pages.isNotEmpty() && currentPage < pages.size) {
                activePageIndex = currentPage
            }
        }
    }

    // Scroll to synced index when toggling layout
    LaunchedEffect(isVerticalScroll) {
        if (pages.isNotEmpty()) {
            if (isVerticalScroll) {
                lazyListState.scrollToItem(activePageIndex)
            } else {
                pagerState.scrollToPage(activePageIndex)
            }
        }
    }

    // Color matrix configurations for Eye Comfort reading filters
    val invertMatrix = remember {
        ColorMatrix(floatArrayOf(
            -1f,  0f,  0f,  0f, 255f,
             0f, -1f,  0f,  0f, 255f,
             0f,  0f, -1f,  0f, 255f,
             0f,  0f,  0f,  1f,   0f
        ))
    }
    val sepiaMatrix = remember {
        ColorMatrix(floatArrayOf(
            0.393f, 0.769f, 0.189f, 0f, 0f,
            0.349f, 0.686f, 0.168f, 0f, 0f,
            0.272f, 0.534f, 0.131f, 0f, 0f,
            0f,     0f,     0f,     1f, 0f
        ))
    }
    val dimMatrix = remember {
        ColorMatrix(floatArrayOf(
            0.6f,  0f,   0f,  0f,  0f,
             0f, 0.6f,   0f,  0f,  0f,
             0f,  0f,  0.6f,  0f,  0f,
             0f,  0f,    0f,  1f,  0f
        ))
    }

    val colorFilter = when (readingFilter) {
        ReadingFilter.NORMAL -> null
        ReadingFilter.NIGHT_INVERTED -> ColorFilter.colorMatrix(invertMatrix)
        ReadingFilter.SEPIA -> ColorFilter.colorMatrix(sepiaMatrix)
        ReadingFilter.DARK_DIM -> ColorFilter.colorMatrix(dimMatrix)
    }

    // Background Container theme adaptively matches Reading comfort filter
    val containerBgColor = when (readingFilter) {
        ReadingFilter.NORMAL -> Color(0xFF0F172A) // Dark space slate
        ReadingFilter.NIGHT_INVERTED -> Color(0xFF000000) // Immersive pure black
        ReadingFilter.SEPIA -> Color(0xFFF4ECD8) // Warm organic sepia paper
        ReadingFilter.DARK_DIM -> Color(0xFF1E293B) // Dim slate
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("pdf_viewer_screen"),
        containerColor = containerBgColor,
        topBar = {
            AnimatedVisibility(
                visible = showUiControls,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (readingFilter == ReadingFilter.SEPIA) Color(0xFFE4D3B0) else Color(0xFF0F172A))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.navigateTo("DASHBOARD") }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = name,
                            color = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                        Text(
                            text = "SMOOTH VIEWER • COMPRESSED RENDER",
                            color = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF8B5A2B) else Color(0xFF10B981),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }

                    // Share Button
                    IconButton(
                        onClick = {
                            localPath?.let { path ->
                                val file = java.io.File(path)
                                if (file.exists()) {
                                    try {
                                        val uri = androidx.core.content.FileProvider.getUriForFile(
                                            context,
                                            "com.example.provider",
                                            file
                                        )
                                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                            type = "application/pdf"
                                            putExtra(android.content.Intent.EXTRA_STREAM, uri)
                                            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(android.content.Intent.createChooser(intent, "Share PDF Document"))
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Error sharing file", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Convert to Canvas button!
                    Button(
                        onClick = {
                            localPath?.let { path ->
                                val processedFile = com.example.data.ProcessedFile(
                                    name = name,
                                    type = "PDF",
                                    details = "Original PDF document",
                                    contentJson = org.json.JSONObject().apply {
                                        put("pdfFilePath", path)
                                        put("isRawPdf", true)
                                    }.toString()
                                )
                                viewModel.convertRawPdfToEditableCanvas(context, processedFile)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF8B5A2B) else Color(0xFFEC4899),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            if (isRendering && pages.isEmpty()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF8B5A2B) else Color(0xFF10B981))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Rendering pages locally...",
                        color = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else if (pages.isEmpty()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.BrokenImage,
                        contentDescription = "Empty",
                        tint = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF8B5A2B).copy(alpha = 0.5f) else Color(0xFF64748B),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Unable to render PDF document.",
                        color = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color(0xFF94A3B8),
                        fontSize = 14.sp
                    )
                }
            } else {
                // Interactive Scroll Viewports
                Box(modifier = Modifier.fillMaxSize()) {
                    if (isVerticalScroll) {
                        // High Performance Vertical Continuous List Viewport
                        LazyColumn(
                            state = lazyListState,
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    var totalDragX = 0f
                                    detectHorizontalDragGestures(
                                        onDragStart = { totalDragX = 0f },
                                        onDragEnd = {
                                            if (totalDragX > 150f) {
                                                // Swipe right -> Go to previous page!
                                                if (activePageIndex > 0) {
                                                    val target = activePageIndex - 1
                                                    coroutineScope.launch {
                                                        lazyListState.animateScrollToItem(target)
                                                    }
                                                }
                                            } else if (totalDragX < -150f) {
                                                // Swipe left -> Go to next page!
                                                if (activePageIndex < pages.size - 1) {
                                                    val target = activePageIndex + 1
                                                    coroutineScope.launch {
                                                        lazyListState.animateScrollToItem(target)
                                                    }
                                                }
                                            }
                                        },
                                        onDragCancel = { totalDragX = 0f },
                                        onHorizontalDrag = { change, dragAmount ->
                                            change.consume()
                                            totalDragX += dragAmount
                                        }
                                    )
                                },
                            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            items(pages.size) { index ->
                                val path = pages[index]
                                val bitmap = remember(path) {
                                    try {
                                        android.graphics.BitmapFactory.decodeFile(path)
                                    } catch (e: Exception) {
                                        null
                                    }
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(if (readingFilter == ReadingFilter.SEPIA) 2.dp else 8.dp, RoundedCornerShape(4.dp)),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    if (bitmap != null) {
                                        ZoomablePage(
                                            bitmap = bitmap,
                                            contentDescription = "Page ${index + 1}",
                                            colorFilter = colorFilter,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 200.dp, max = 800.dp),
                                            onSingleTap = { showUiControls = !showUiControls }
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(450.dp)
                                                .background(Color.White),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(color = Color(0xFF10B981))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // High Performance Horizontal Paging Viewport
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            pageSpacing = 12.dp,
                            verticalAlignment = Alignment.CenterVertically
                        ) { pageIndex ->
                            val path = pages[pageIndex]
                            val bitmap = remember(path) {
                                try {
                                    android.graphics.BitmapFactory.decodeFile(path)
                                } catch (e: Exception) {
                                    null
                                }
                            }

                            // Vertically scrollable wrapper for horizontal page
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                contentAlignment = Alignment.Center
                            ) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp)
                                        .shadow(if (readingFilter == ReadingFilter.SEPIA) 2.dp else 8.dp, RoundedCornerShape(6.dp)),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    if (bitmap != null) {
                                        ZoomablePage(
                                            bitmap = bitmap,
                                            contentDescription = "Page ${pageIndex + 1}",
                                            colorFilter = colorFilter,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 400.dp, max = 1000.dp),
                                            onSingleTap = { showUiControls = !showUiControls }
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.White),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(color = Color(0xFF10B981))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Floating Bottom Controls Card matching native Google Files experience
                    AnimatedVisibility(
                        visible = showUiControls,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp, vertical = 20.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (readingFilter == ReadingFilter.SEPIA) Color(0xFFF0E4D0) else Color(0xE61E293B)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (readingFilter == ReadingFilter.SEPIA) Color(0xFFD4C2A3) else Color(0xFF334155)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Comfort Filter Selector Bar (if visible)
                                if (showComfortMenu) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 12.dp)
                                            .background(
                                                if (readingFilter == ReadingFilter.SEPIA) Color(0xFFE4D3B0).copy(alpha = 0.5f) else Color(0xFF0F172A).copy(alpha = 0.5f),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .padding(6.dp),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val filters = listOf(
                                            ReadingFilter.NORMAL to "Day",
                                            ReadingFilter.NIGHT_INVERTED to "Night",
                                            ReadingFilter.SEPIA to "Sepia",
                                            ReadingFilter.DARK_DIM to "Dim"
                                        )

                                        filters.forEach { (filterOption, label) ->
                                            val isSelected = readingFilter == filterOption
                                            val filterBg = when (filterOption) {
                                                ReadingFilter.NORMAL -> Color.White
                                                ReadingFilter.NIGHT_INVERTED -> Color.Black
                                                ReadingFilter.SEPIA -> Color(0xFFF4ECD8)
                                                ReadingFilter.DARK_DIM -> Color(0xFF475569)
                                            }
                                            val filterText = when (filterOption) {
                                                ReadingFilter.NORMAL -> Color.Black
                                                ReadingFilter.NIGHT_INVERTED -> Color.White
                                                ReadingFilter.SEPIA -> Color(0xFF5C4033)
                                                ReadingFilter.DARK_DIM -> Color.White
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                                    .clickable { readingFilter = filterOption }
                                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    // Miniature color dot showing filter color
                                                    Box(
                                                        modifier = Modifier
                                                            .size(10.dp)
                                                            .clip(CircleShape)
                                                            .background(filterBg)
                                                            .border(1.dp, Color.Gray, CircleShape)
                                                    )
                                                    Text(
                                                        text = label,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSelected) Color.White else (if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color.White)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Interactive Navigation Controls Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Layout Mode Toggle Button
                                    IconButton(
                                        onClick = { isVerticalScroll = !isVerticalScroll }
                                    ) {
                                        Icon(
                                            imageVector = if (isVerticalScroll) Icons.Default.ViewCarousel else Icons.Default.MenuBook,
                                            contentDescription = "Switch layout mode",
                                            tint = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color.White
                                        )
                                    }

                                    // Precise Jump Back Button
                                    IconButton(
                                        enabled = activePageIndex > 0,
                                        onClick = {
                                            val target = activePageIndex - 1
                                            activePageIndex = target
                                            coroutineScope.launch {
                                                if (isVerticalScroll) {
                                                    lazyListState.animateScrollToItem(target)
                                                } else {
                                                    pagerState.animateScrollToPage(target)
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Prev page",
                                            tint = if (activePageIndex > 0) (if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color.White) else Color.Gray
                                        )
                                    }

                                    // Center Interactive Clickable Page Pill
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (readingFilter == ReadingFilter.SEPIA) Color(0xFFE4D3B0) else Color(0xFF0F172A)
                                            )
                                            .clickable { showJumpDialog = true }
                                            .padding(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "Page ${activePageIndex + 1} / ${pages.size}",
                                            color = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    // Precise Jump Forward Button
                                    IconButton(
                                        enabled = activePageIndex < pages.size - 1,
                                        onClick = {
                                            val target = activePageIndex + 1
                                            activePageIndex = target
                                            coroutineScope.launch {
                                                if (isVerticalScroll) {
                                                    lazyListState.animateScrollToItem(target)
                                                } else {
                                                    pagerState.animateScrollToPage(target)
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Next page",
                                            tint = if (activePageIndex < pages.size - 1) (if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color.White) else Color.Gray
                                        )
                                    }

                                    // Comfort Menu Trigger Button
                                    IconButton(
                                        onClick = { showComfortMenu = !showComfortMenu }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Visibility,
                                            contentDescription = "Comfort eye configurations",
                                            tint = if (showComfortMenu) (if (readingFilter == ReadingFilter.SEPIA) Color(0xFF8B5A2B) else Color(0xFF10B981)) else (if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color.White)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Seamless scrub bar slider
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "1",
                                        fontSize = 10.sp,
                                        color = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color.LightGray,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Slider(
                                        value = activePageIndex.toFloat(),
                                        onValueChange = { targetVal ->
                                            val targetPage = targetVal.toInt().coerceIn(0, pages.size - 1)
                                            activePageIndex = targetPage
                                            coroutineScope.launch {
                                                if (isVerticalScroll) {
                                                    lazyListState.scrollToItem(targetPage)
                                                } else {
                                                    pagerState.scrollToPage(targetPage)
                                                }
                                            }
                                        },
                                        valueRange = 0f..(pages.size - 1).coerceAtLeast(1).toFloat(),
                                        steps = if (pages.size > 2) pages.size - 2 else 0,
                                        modifier = Modifier.weight(1f),
                                        colors = SliderDefaults.colors(
                                            activeTrackColor = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF8B5A2B) else Color(0xFF10B981),
                                            inactiveTrackColor = if (readingFilter == ReadingFilter.SEPIA) Color(0xFFD4C2A3) else Color(0xFF475569),
                                            thumbColor = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color.White
                                        )
                                    )

                                    Text(
                                        text = pages.size.toString(),
                                        fontSize = 10.sp,
                                        color = if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color.LightGray,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Interactive Quick Thumbnail ribbon
                                LazyRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    contentPadding = PaddingValues(horizontal = 2.dp)
                                ) {
                                    items(pages.size) { idx ->
                                        val isCurrentSelected = idx == activePageIndex
                                        Box(
                                            modifier = Modifier
                                                .width(42.dp)
                                                .height(55.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isCurrentSelected) {
                                                        if (readingFilter == ReadingFilter.SEPIA) Color(0xFF8B5A2B) else Color(0xFF10B981)
                                                    } else {
                                                        if (readingFilter == ReadingFilter.SEPIA) Color(0xFFD4C2A3).copy(alpha = 0.5f) else Color(0x33FFFFFF)
                                                    }
                                                )
                                                .border(
                                                    BorderStroke(
                                                        if (isCurrentSelected) 2.dp else 1.dp,
                                                        if (isCurrentSelected) Color.White else Color.Transparent
                                                    ),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .clickable {
                                                    activePageIndex = idx
                                                    coroutineScope.launch {
                                                        if (isVerticalScroll) {
                                                            lazyListState.animateScrollToItem(idx)
                                                        } else {
                                                            pagerState.animateScrollToPage(idx)
                                                        }
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${idx + 1}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCurrentSelected) Color.White else (if (readingFilter == ReadingFilter.SEPIA) Color(0xFF5C4033) else Color.White)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive Jump To Page Dialog
    if (showJumpDialog) {
        var inputPageText by remember { mutableStateOf("") }
        var errorMessage by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = {
                Text(
                    text = "Jump to Document Page",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column {
                    Text(
                        text = "Enter page index number to jump instantly (Range: 1 to ${pages.size}):",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputPageText,
                        onValueChange = {
                            inputPageText = it
                            errorMessage = ""
                        },
                        placeholder = { Text("e.g. 5") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        ),
                        singleLine = true,
                        isError = errorMessage.isNotEmpty()
                    )
                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pgNum = inputPageText.toIntOrNull()
                        if (pgNum != null && pgNum in 1..pages.size) {
                            val targetIndex = pgNum - 1
                            activePageIndex = targetIndex
                            coroutineScope.launch {
                                if (isVerticalScroll) {
                                    lazyListState.animateScrollToItem(targetIndex)
                                } else {
                                    pagerState.animateScrollToPage(targetIndex)
                                }
                            }
                            showJumpDialog = false
                        } else {
                            errorMessage = "Please enter a valid page number between 1 and ${pages.size}."
                        }
                    }
                ) {
                    Text("Go")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun loadBitmapFromUri(context: android.content.Context, uri: android.net.Uri): android.graphics.Bitmap? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            android.graphics.BitmapFactory.decodeStream(stream)
        }
    } catch (e: Exception) {
        null
    }
}

private fun getFileName(context: android.content.Context, uri: android.net.Uri): String {
    var result: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        try {
            if (cursor != null && cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    result = cursor.getString(index)
                }
            }
        } finally {
            cursor?.close()
        }
    }
    if (result == null) {
        result = uri.path
        val cut = result?.lastIndexOf('/') ?: -1
        if (cut != -1) {
            result = result?.substring(cut + 1)
        }
    }
    return result ?: "document.pdf"
}

@Composable
fun SettingsScreen(viewModel: SuiteViewModel) {
    val themeMode by viewModel.theme.collectAsStateWithLifecycle()
    val storageLocation by viewModel.storageLocation.collectAsStateWithLifecycle()
    val cacheSize by viewModel.cacheSizeState.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.calculateCacheSize(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen")
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top Toolbar Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable {
                        val handled = viewModel.navigateBack()
                        if (!handled) {
                            viewModel.navigateTo("DASHBOARD")
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Preferences & Settings",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Section 1: Appearance Theme Toggle
        Text(
            text = "APPEARANCE THEME",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.8.sp
            ),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Animated3DCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outline
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Configure your favorite interface appearance theme mode.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val themes = listOf(
                        Triple("LIGHT", "Light Mode", Icons.Default.LightMode),
                        Triple("DARK", "Dark Mode", Icons.Default.DarkMode),
                        Triple("SYSTEM", "System Default", Icons.Default.SettingsSuggest)
                    )

                    themes.forEach { (mode, label, icon) ->
                        val isSelected = themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(60.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                                .border(
                                    BorderStroke(
                                        if (isSelected) 2.dp else 1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                    ),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.updateTheme(mode) }
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 10.sp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Section 2: Storage Location Management
        Text(
            text = "STORAGE LOCATION MANAGEMENT",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.8.sp
            ),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Animated3DCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outline
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Select where generated PDF documents, upscaled photos, and slides are exported and saved.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Option A: Secure App Private
                val isPrivateSelected = storageLocation == "APP_INTERNAL"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isPrivateSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant)
                        .border(
                            BorderStroke(
                                if (isPrivateSelected) 1.8.dp else 1.dp,
                                if (isPrivateSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { viewModel.updateStorageLocation("APP_INTERNAL") }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isPrivateSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderSpecial,
                            contentDescription = "Secure",
                            tint = if (isPrivateSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Secure App Private Storage",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Saves sandbox files locally. Zero external access, 100% private. Best for sensitive financial records.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 14.sp
                        )
                    }
                    if (isPrivateSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Active",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }

                // Option B: Public Downloads
                val isPublicSelected = storageLocation == "PUBLIC_DOWNLOADS"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isPublicSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant)
                        .border(
                            BorderStroke(
                                if (isPublicSelected) 1.8.dp else 1.dp,
                                if (isPublicSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { viewModel.updateStorageLocation("PUBLIC_DOWNLOADS") }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isPublicSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = "Public Downloads",
                            tint = if (isPublicSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Public System Downloads",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Saves into /Downloads/DocuSmart. Instantly accessible with any file browser or PDF reader app.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 14.sp
                        )
                    }
                    if (isPublicSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Active",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Section 3: Cache Clearing
        Text(
            text = "CACHE & STORAGE MANAGEMENT",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.8.sp
            ),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Animated3DCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outline
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "DocuSmart processes scans, upscaled images, slides and temporary documents in a secure system cache.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Current App Cache",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = cacheSize,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(PinkColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clean cache",
                            tint = PinkColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Animated3DButton(
                    text = "Clear Cache Space",
                    onClick = {
                        viewModel.clearCache(context) { msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    icon = Icons.Default.CleaningServices,
                    containerColor = PinkColor,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Info: Engine specifications
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeveloperMode,
                        contentDescription = "DocuSmart Build Info",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "DocuSmart Desktop-Class Office Suite",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Build: v1.4.0 • Local AI Scanner Engine Active • Kotlin Compose M3 • Android 15 Platform Target",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}
