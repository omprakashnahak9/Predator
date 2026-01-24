package com.hackathon.predator.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.hackathon.predator.data.model.Camera
import com.hackathon.predator.data.streaming.MjpegStreamViewer
import com.hackathon.predator.navigation.Screen
import com.hackathon.predator.ui.theme.AppGradientBrush
import com.hackathon.predator.viewmodel.CameraViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    cameraViewModel: CameraViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    val cameras by cameraViewModel.cameras.collectAsState()
    var selectedCameraIndex by remember { mutableStateOf(0) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var cameraToDelete by remember { mutableStateOf<Camera?>(null) }
    var showAddCameraDialog by remember { mutableStateOf(false) }
    var newCameraName by remember { mutableStateOf("") }
    var newCameraIp by remember { mutableStateOf("") }
    var isAddingCamera by remember { mutableStateOf(false) }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradientBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Top Bar with Profile, Search, and Notifications
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Profile Picture
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                        .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                        .clickable { navController.navigate(Screen.Profile.route) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Profile",
                        modifier = Modifier.size(32.dp),
                        tint = Color.Black.copy(alpha = 0.7f)
                    )
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Search Button
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.85f))
                            .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                            .clickable { /* Search action */ },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            modifier = Modifier.size(24.dp),
                            tint = Color.Black.copy(alpha = 0.7f)
                        )
                    }
                    
                    // Notifications Button
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.85f))
                            .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                            .clickable { navController.navigate(Screen.Alerts.route) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            modifier = Modifier.size(24.dp),
                            tint = Color.Black.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            
            // Main Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // My Cameras Title
                item {
                    Text(
                        "My Cameras",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                
                // Camera Tabs
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (cameras.isNotEmpty()) {
                            LazyRow(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                itemsIndexed(cameras) { index, camera ->
                                    CameraTab(
                                        cameraName = camera.name,
                                        isSelected = index == selectedCameraIndex,
                                        onClick = { selectedCameraIndex = index },
                                        onDelete = {
                                            cameraToDelete = camera
                                            showDeleteDialog = true
                                        }
                                    )
                                }
                            }
                        }
                        
                        // Add Camera Button
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.85f))
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .clickable { showAddCameraDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Add Camera",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
                
                // Featured Camera Card
                item {
                    if (cameras.isNotEmpty() && selectedCameraIndex < cameras.size) {
                        FeaturedCameraCard(
                            camera = cameras[selectedCameraIndex],
                            onViewClick = {
                                navController.navigate(Screen.LiveView.createRoute(cameras[selectedCameraIndex].id))
                            },
                            onDeleteClick = {
                                cameraToDelete = cameras[selectedCameraIndex]
                                showDeleteDialog = true
                            }
                        )
                    } else {
                        EmptyStateCard(
                            onAddClick = { showAddCameraDialog = true }
                        )
                    }
                }
                
                // Alert Schedule Card
                item {
                    SuspiciousAlertScheduleCard(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                // Bottom spacing
                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
        
        // Add Camera Dialog
        if (showAddCameraDialog) {
            AlertDialog(
                onDismissRequest = { 
                    showAddCameraDialog = false
                    newCameraName = ""
                    newCameraIp = ""
                },
                title = { 
                    Text(
                        "Add New Camera",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ) 
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Camera Name Input
                        OutlinedTextField(
                            value = newCameraName,
                            onValueChange = { newCameraName = it },
                            label = { Text("Camera Name") },
                            placeholder = { Text("e.g., Front Door") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF00D4FF),
                                focusedLabelColor = Color(0xFF00D4FF)
                            )
                        )
                        
                        // Camera IP Input
                        OutlinedTextField(
                            value = newCameraIp,
                            onValueChange = { newCameraIp = it },
                            label = { Text("Camera Stream URL") },
                            placeholder = { Text("http://192.168.1.100:8080/video") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF00D4FF),
                                focusedLabelColor = Color(0xFF00D4FF)
                            )
                        )
                        
                        // Helper text
                        Text(
                            "Enter the full stream URL including /video at the end",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newCameraName.isNotBlank() && newCameraIp.isNotBlank()) {
                                isAddingCamera = true
                                scope.launch {
                                    cameraViewModel.addCamera(newCameraName, "", newCameraIp)
                                    isAddingCamera = false
                                    showAddCameraDialog = false
                                    newCameraName = ""
                                    newCameraIp = ""
                                }
                            }
                        },
                        enabled = !isAddingCamera && newCameraName.isNotBlank() && newCameraIp.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        )
                    ) {
                        if (isAddingCamera) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Add Camera")
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { 
                            showAddCameraDialog = false
                            newCameraName = ""
                            newCameraIp = ""
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
        
        // Delete confirmation dialog
        if (showDeleteDialog && cameraToDelete != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Camera?") },
                text = { Text("Are you sure you want to delete ${cameraToDelete?.name}?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                cameraToDelete?.let { cameraViewModel.deleteCamera(it) }
                                showDeleteDialog = false
                                cameraToDelete = null
                                selectedCameraIndex = 0
                            }
                        }
                    ) {
                        Text("Delete", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun CameraTab(
    cameraName: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val backgroundBrush = if (isSelected) {
        Brush.horizontalGradient(
            colors = listOf(Color.White.copy(alpha = 0.95f), Color.White.copy(alpha = 0.95f))
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.85f))
        )
    }
    
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundBrush)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color.White.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.3f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                cameraName,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Color.Black else Color.Black.copy(alpha = 0.7f)
            )
            
            // Delete button
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color.Red.copy(alpha = 0.1f))
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Delete Camera",
                    modifier = Modifier.size(14.dp),
                    tint = Color.Red.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun FeaturedCameraCard(
    camera: Camera,
    onViewClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val context = LocalContext.current
    var currentFrame by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    val streamViewer = remember { 
        MjpegStreamViewer(camera.streamUrl)
    }
    
    // Start streaming when card is displayed
    LaunchedEffect(camera.id) {
        if (camera.isActive) {
            streamViewer.startViewing(
                onFrameReceived = { bitmap ->
                    currentFrame = bitmap
                },
                onConnected = {
                    // Stream connected
                },
                onError = { _ ->
                    // Handle error silently
                }
            )
        }
    }
    
    // Stop streaming when card is disposed
    DisposableEffect(camera.id) {
        onDispose {
            streamViewer.stopViewing()
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .border(
                width = 1.5.dp,
                color = Color.White.copy(alpha = 0.4f),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onViewClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.85f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Camera Video Feed - Full Card
            if (currentFrame != null) {
                Image(
                    bitmap = currentFrame!!.asImageBitmap(),
                    contentDescription = "Live Camera Feed",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                // Placeholder when no video
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.05f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Videocam,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.Black.copy(alpha = 0.2f)
                    )
                }
            }
            
            // Live Badge - Top Right
            if (camera.isActive) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                    )
                    Text(
                        "Live",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    onAddClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .border(
                width = 1.5.dp,
                color = Color.White.copy(alpha = 0.4f),
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.85f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.Videocam,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Color.Black.copy(alpha = 0.3f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "No Cameras Added",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Add your first camera to start monitoring",
                fontSize = 14.sp,
                color = Color.Black.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00D4FF)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, "Add", modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Camera")
            }
        }
    }
}

@Composable
fun SuspiciousAlertScheduleCard(
    modifier: Modifier = Modifier
) {
    // TODO: This should be connected to actual alert data from ViewModel
    // For now, using sample data - replace with actual alert detection logic
    val alertDays = remember { mutableStateOf(setOf(2, 4)) } // Sample: Tuesday and Thursday have alerts
    
    Card(
        modifier = modifier
            .height(180.dp)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.4f),
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.75f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            // Title with icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = Color(0xFFFF6B00)
                )
                Text(
                    "Suspicious Alert Schedule",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Week days with check icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val days = listOf("S", "M", "T", "W", "T", "F", "S")
                
                days.forEachIndexed { index, day ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Check icon - green if alert detected, grey otherwise
                        val isAlertDay = alertDays.value.contains(index)
                        
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isAlertDay) 
                                        Color(0xFF4CAF50).copy(alpha = 0.2f)
                                    else 
                                        Color.Transparent
                                )
                                .border(
                                    width = if (isAlertDay) 2.dp else 1.dp,
                                    color = if (isAlertDay) 
                                        Color(0xFF4CAF50) 
                                    else 
                                        Color.Black.copy(alpha = 0.2f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = if (isAlertDay) 
                                    Color(0xFF4CAF50) 
                                else 
                                    Color.Black.copy(alpha = 0.3f)
                            )
                        }
                        
                        // Day letter
                        Text(
                            day,
                            fontSize = 14.sp,
                            fontWeight = if (isAlertDay) FontWeight.Bold else FontWeight.Normal,
                            color = if (isAlertDay) 
                                Color.Black 
                            else 
                                Color.Black.copy(alpha = 0.6f)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Legend/Info text
            Text(
                "Green indicates days with suspicious activity detected",
                fontSize = 11.sp,
                color = Color.Black.copy(alpha = 0.5f),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun DeviceInfoIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean = false
) {
    val backgroundBrush = if (isActive) {
        Brush.radialGradient(
            colors = listOf(Color(0xFF00D4FF), Color(0xFF0099CC))
        )
    } else {
        Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.85f))
        )
    }
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(backgroundBrush)
                .border(
                    width = 1.dp,
                    color = if (isActive) Color.White.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.2f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                modifier = Modifier.size(28.dp),
                tint = if (isActive) Color.White else Color.Black.copy(alpha = 0.6f)
            )
        }
        Text(
            label,
            fontSize = 12.sp,
            color = Color.Black.copy(alpha = 0.6f)
        )
    }
}
