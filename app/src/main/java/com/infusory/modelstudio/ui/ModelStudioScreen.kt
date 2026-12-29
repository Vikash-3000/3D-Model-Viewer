package com.infusory.modelstudio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sceneview.SceneView
import io.github.sceneview.collision.Vector3
import io.github.sceneview.node.CameraNode
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberModelLoader
import com.infusory.modelstudio.data.GlbLabelParser
import com.infusory.modelstudio.data.ModelAsset
import com.infusory.modelstudio.data.ModelCatalog
import com.infusory.modelstudio.data.ModelLabel
import kotlin.math.roundToInt

private val InkBackground = Color(0xFF0B0E14)
private val HeaderBg = Color(0xFF131A26)
private val PanelBg = Color(0xFF1A2232)
private val WindowHeaderBg = Color(0xFF222C3D)
private val AccentBlue = Color(0xFF70A3FF)
private val AccentGlow = Color(0xFF3B82F6)
private val ActiveOrange = Color(0xFFFF9D42)
private val MutedText = Color(0xFF94A3B8)

private data class OpenModel(
    val asset: ModelAsset,
    val x: Float,
    val y: Float,
    val scale: Float = 1f,
    val interaction: Boolean = false,
    val labelsVisible: Boolean = false,
    val labels: List<ModelLabel> = emptyList()
)

private data class ProjectedLabelData(
    val text: String,
    val anchorX: Float,
    val anchorY: Float,
    val isVisible: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelStudioScreen() {
    val context = LocalContext.current
    val availableAssets = remember { context.assets.list("models")?.toSet().orEmpty() }
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val models = remember { mutableStateListOf<OpenModel>() }
    var pickerOpen by remember { mutableStateOf(false) }
    var nextPosition by remember { mutableIntStateOf(0) }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(InkBackground)
    ) {
        val screenWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val screenHeightPx = with(LocalDensity.current) { maxHeight.toPx() }

        Column(Modifier.fillMaxSize()) {
            // Main Top Bar
            Surface(
                color = HeaderBg,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "MODEL STUDIO",
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.6.sp
                            )
                            Spacer(Modifier.width(10.dp))
                            Surface(
                                color = AccentGlow.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, AccentGlow.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    "${models.size}/5 Models",
                                    color = AccentBlue,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            "Multi-model 3D canvas workspace",
                            color = MutedText,
                            fontSize = 12.sp
                        )
                    }

                    Button(
                        onClick = { pickerOpen = true },
                        enabled = models.size < 5,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGlow,
                            disabledContainerColor = Color(0xFF2A364F)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Model", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Canvas Workspace Area
            Box(
                Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                if (models.isEmpty()) {
                    Column(
                        Modifier
                            .align(Alignment.Center)
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = AccentGlow.copy(alpha = 0.15f),
                            border = BorderStroke(1.5.dp, AccentGlow.copy(alpha = 0.4f)),
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.OpenWith,
                                    contentDescription = null,
                                    tint = AccentBlue,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Your 3D Canvas is Empty",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Add up to 5 GLB models simultaneously. Move, resize, interact, and view part labels independently.",
                            color = MutedText,
                            fontSize = 13.sp,
                            modifier = Modifier.widthIn(max = 320.dp)
                        )
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = { pickerOpen = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGlow),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Add First Model", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Render active floating model windows
                models.forEach { item ->
                    key(item.asset.id) {
                        ModelWindow(
                            item = item,
                            engine = engine,
                            modelLoader = modelLoader,
                            available = item.asset.fileName in availableAssets,
                            onFocus = {
                                // Bring window to top of z-stack
                                val currentIndex = models.indexOfFirst { it.asset.id == item.asset.id }
                                if (currentIndex in 0 until models.size && currentIndex != models.lastIndex) {
                                    val target = models.removeAt(currentIndex)
                                    models.add(target)
                                }
                            },
                            onUpdate = { updated ->
                                val currentIndex = models.indexOfFirst { it.asset.id == item.asset.id }
                                if (currentIndex >= 0) {
                                    val windowW = 240f * updated.scale
                                    val windowH = 280f * updated.scale
                                    // Smooth viewport clamping to keep windows accessible on screen
                                    val clampedX = updated.x.coerceIn(-windowW * 0.3f, screenWidthPx - windowW * 0.7f)
                                    val clampedY = updated.y.coerceIn(0f, (screenHeightPx - 120f).coerceAtLeast(50f))
                                    models[currentIndex] = updated.copy(x = clampedX, y = clampedY)
                                }
                            },
                            onClose = {
                                models.removeAll { it.asset.id == item.asset.id }
                            },
                            modifier = Modifier
                                .offset { IntOffset(item.x.roundToInt(), item.y.roundToInt()) }
                                .width((240 * item.scale).dp)
                                .height((280 * item.scale).dp)
                        )
                    }
                }
            }
        }
    }

    // Add Model Bottom Sheet Picker
    if (pickerOpen) {
        ModalBottomSheet(
            onDismissRequest = { pickerOpen = false },
            containerColor = PanelBg,
            scrimColor = Color.Black.copy(alpha = 0.6f)
        ) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(
                    "Choose 3D Model to Add",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Select a model to place onto the canvas workspace (${models.size}/5 active)",
                    color = MutedText,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(14.dp))

                ModelCatalog.all.forEach { asset ->
                    val alreadyOpen = models.any { it.asset.id == asset.id }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131A26)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (alreadyOpen) AccentGlow.copy(alpha = 0.4f) else Color(0xFF2A364F))
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = AccentGlow.copy(alpha = 0.15f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.OpenWith,
                                        contentDescription = null,
                                        tint = AccentBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    asset.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    asset.fileName,
                                    color = MutedText,
                                    fontSize = 11.sp
                                )
                            }
                            Button(
                                enabled = !alreadyOpen && models.size < 5,
                                onClick = {
                                    val col = nextPosition % 2
                                    val row = nextPosition / 2
                                    val labels = if (asset.fileName in availableAssets) {
                                        GlbLabelParser.parse(context, asset.assetPath)
                                    } else emptyList()
                                    val startX = 20f + col * 130f
                                    val startY = 30f + row * 110f
                                    models.add(OpenModel(asset, startX, startY, labels = labels))
                                    nextPosition++
                                    pickerOpen = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentGlow,
                                    disabledContainerColor = Color(0xFF222C3D)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    if (alreadyOpen) "In Canvas" else "Add",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ModelWindow(
    item: OpenModel,
    engine: com.google.android.filament.Engine,
    modelLoader: io.github.sceneview.loaders.ModelLoader,
    available: Boolean,
    onFocus: () -> Unit,
    onUpdate: (OpenModel) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var projectedLabels by remember { mutableStateOf<List<ProjectedLabelData>>(emptyList()) }
    var activeCameraNode by remember { mutableStateOf<CameraNode?>(null) }
    var activeModelNode by remember { mutableStateOf<ModelNode?>(null) }

    // Smooth header drag modifier for 1-finger window container drag
    val headerDragModifier = if (!item.interaction) {
        Modifier.pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                onUpdate(
                    item.copy(
                        x = item.x + dragAmount.x,
                        y = item.y + dragAmount.y
                    )
                )
            }
        }
    } else {
        Modifier
    }

    Card(
        modifier = modifier.clickable(onClick = onFocus),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PanelBg),
        border = BorderStroke(
            1.5.dp,
            if (item.interaction) ActiveOrange else AccentGlow.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Column(Modifier.fillMaxSize()) {
            // Window Title Bar (Header with Drag Handle & 3 Action Buttons)
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(WindowHeaderBg)
                    .then(headerDragModifier)
                    .padding(start = 8.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!item.interaction) {
                    Icon(
                        Icons.Default.DragHandle,
                        contentDescription = "Drag window",
                        tint = MutedText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                }

                Text(
                    item.asset.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )

                // Mode pill indicator
                Surface(
                    color = if (item.interaction) ActiveOrange.copy(alpha = 0.2f) else AccentGlow.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (item.interaction) ActiveOrange.copy(alpha = 0.6f) else AccentGlow.copy(alpha = 0.4f)
                    )
                ) {
                    Text(
                        if (item.interaction) "3D INTERACT" else "LAYOUT",
                        color = if (item.interaction) ActiveOrange else AccentBlue,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Spacer(Modifier.width(4.dp))

                // Always-Visible Button 1: Interaction Mode Toggle
                IconButton(
                    onClick = {
                        onFocus()
                        onUpdate(item.copy(interaction = !item.interaction))
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.TouchApp,
                        contentDescription = "Toggle 3D interaction mode",
                        tint = if (item.interaction) ActiveOrange else MutedText,
                        modifier = Modifier.size(17.dp)
                    )
                }

                // Always-Visible Button 2: Part Labels Toggle
                IconButton(
                    onClick = {
                        onFocus()
                        onUpdate(item.copy(labelsVisible = !item.labelsVisible))
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Label,
                        contentDescription = "Toggle part labels",
                        tint = if (item.labelsVisible) AccentBlue else MutedText,
                        modifier = Modifier.size(17.dp)
                    )
                }

                // Always-Visible Button 3: Close Window & Free Resources
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close model window",
                        tint = MutedText,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            // 3D Viewport & Gesture Area
            val bodyGestureModifier = if (!item.interaction) {
                // NORMAL LAYOUT MODE: 1-finger drag moves container, 2-finger pinch resizes container
                Modifier.pointerInput(item.interaction, item.scale) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (item.scale * zoom).coerceIn(0.6f, 2.0f)
                        onUpdate(
                            item.copy(
                                x = item.x + pan.x,
                                y = item.y + pan.y,
                                scale = nextScale
                            )
                        )
                    }
                }
            } else {
                // INTERACTION MODE: Container gestures disabled; camera handles 3D orbit & zoom
                Modifier
            }

            Box(
                Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                    .background(Color(0xFF0F1520))
                    .then(bodyGestureModifier)
            ) {
                if (available) {
                    val cameraNode = rememberCameraNode(engine) {
                        activeCameraNode = this
                    }
                    val cameraManipulator = if (item.interaction) {
                        // INTERACTION MODE: 1-finger orbit rotation & 2-finger pinch zoom on 3D model
                        rememberCameraManipulator()
                    } else {
                        // NORMAL LAYOUT MODE: camera fixed, touches do NOT move/orbit camera
                        null
                    }

                    SceneView(
                        modifier = Modifier.fillMaxSize(),
                        engine = engine,
                        modelLoader = modelLoader,
                        cameraNode = cameraNode,
                        cameraManipulator = cameraManipulator,
                        onFrame = { _ ->
                            // Calculate world-space label 3D -> 2D screen projection every presented frame
                            if (item.labelsVisible && item.labels.isNotEmpty()) {
                                val cam = activeCameraNode
                                val modelNode = activeModelNode
                                if (cam != null && modelNode != null) {
                                    val projected = item.labels.mapNotNull { label ->
                                        val matchedChild = modelNode.nodes.firstOrNull { node ->
                                            (node as? ModelNode.ChildNode)?.let { child ->
                                                val cName = child.name
                                                val cExtras = child.extras
                                                (cName != null && label.nodeName != null && cName.equals(label.nodeName, ignoreCase = true)) ||
                                                (cExtras != null && cExtras.contains(label.text))
                                            } == true
                                        }

                                        val worldPos = if (matchedChild != null) {
                                            matchedChild.worldPosition
                                        } else {
                                            val localVec = dev.romainguy.kotlin.math.Float4(label.x, label.y, label.z, 1f)
                                            val trans = modelNode.worldTransform * localVec
                                            dev.romainguy.kotlin.math.Float3(trans.x, trans.y, trans.z)
                                        }

                                        val screenPt = cam.worldToScreenPoint(Vector3(worldPos.x, worldPos.y, worldPos.z))
                                        if (screenPt.z > 0.001f) {
                                            ProjectedLabelData(
                                                text = label.text,
                                                anchorX = screenPt.x,
                                                anchorY = screenPt.y,
                                                isVisible = true
                                            )
                                        } else null
                                    }
                                    projectedLabels = projected
                                }
                            }
                        }
                    ) {
                        rememberModelInstance(modelLoader, item.asset.assetPath)?.let { instance ->
                            ModelNode(
                                modelInstance = instance,
                                scaleToUnits = 1.0f,
                                apply = {
                                    activeModelNode = this
                                }
                            )
                        }
                    }

                    // World-Space Labels with Connector Lines Overlaid on Viewport
                    if (item.labelsVisible && projectedLabels.isNotEmpty()) {
                        val density = LocalDensity.current
                        Box(Modifier.fillMaxSize()) {
                            Canvas(Modifier.fillMaxSize()) {
                                projectedLabels.forEachIndexed { idx, lbl ->
                                    if (lbl.isVisible) {
                                        val anchor = Offset(lbl.anchorX, lbl.anchorY)
                                        val labelOffsetX = 32.dp.toPx()
                                        val labelOffsetY = (-18.dp + (idx * 22).dp).toPx()
                                        val badgeTarget = Offset(lbl.anchorX + labelOffsetX, lbl.anchorY + labelOffsetY)

                                        // Part anchor dot
                                        drawCircle(
                                            color = AccentGlow,
                                            radius = 4.dp.toPx(),
                                            center = anchor
                                        )
                                        drawCircle(
                                            color = Color.White,
                                            radius = 2.dp.toPx(),
                                            center = anchor
                                        )

                                        // Dashed connector line
                                        drawLine(
                                            color = AccentBlue,
                                            start = anchor,
                                            end = badgeTarget,
                                            strokeWidth = 1.5.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
                                        )
                                    }
                                }
                            }

                            // 2D Text Badges
                            projectedLabels.forEachIndexed { idx, lbl ->
                                if (lbl.isVisible) {
                                    val offsetXDp = with(density) { (lbl.anchorX + 32.dp.toPx()).toDp() }
                                    val offsetYDp = with(density) { (lbl.anchorY - 18.dp.toPx() + (idx * 22).dp.toPx()).toDp() }

                                    Surface(
                                        modifier = Modifier
                                            .offset(x = offsetXDp, y = offsetYDp)
                                            .widthIn(max = 130.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xEE0B0E14),
                                        border = BorderStroke(1.dp, AccentGlow.copy(alpha = 0.8f)),
                                        shadowElevation = 4.dp
                                    ) {
                                        Text(
                                            text = lbl.text,
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        Modifier
                            .align(Alignment.Center)
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("GLB Missing", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Add ${item.asset.fileName} to assets/models/",
                            color = MutedText,
                            fontSize = 10.sp
                        )
                    }
                }

                // Mode Banner Indicator
                Surface(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(6.dp),
                    color = Color(0xDD0B0E14),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        if (item.interaction) ActiveOrange.copy(alpha = 0.4f) else Color(0xFF2A364F)
                    )
                ) {
                    Text(
                        if (item.interaction) "INTERACT · 1-finger orbit · 2-finger zoom"
                        else "LAYOUT · drag move · pinch resize",
                        color = if (item.interaction) ActiveOrange else MutedText,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}
