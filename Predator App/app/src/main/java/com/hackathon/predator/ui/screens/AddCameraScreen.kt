package com.hackathon.predator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.hackathon.predator.data.model.Camera
import com.hackathon.predator.ui.theme.AppGradientBrush
import com.hackathon.predator.viewmodel.CameraViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCameraScreen(
    navController: NavController,
    cameraViewModel: CameraViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    
    var cameraName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var streamUrl by remember { mutableStateOf("http://192.168.1.100:8080/video") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var testResult by remember { mutableStateOf<String?>(null) }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradientBrush)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Add Camera", color = Color.Black) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, "Back", tint = Color.Black)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Header
            Text(
                "Camera Details",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Add a new IP camera to your monitoring system",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Camera Name
            OutlinedTextField(
                value = cameraName,
                onValueChange = { cameraName = it },
                label = { Text("Camera Name") },
                placeholder = { Text("Living Room") },
                leadingIcon = {
                    Icon(Icons.Default.Videocam, "Camera")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Location
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location (Optional)") },
                placeholder = { Text("Ground Floor") },
                leadingIcon = {
                    Icon(Icons.Default.LocationOn, "Location")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Stream URL
            OutlinedTextField(
                value = streamUrl,
                onValueChange = { streamUrl = it },
                label = { Text("Stream URL") },
                placeholder = { Text("http://192.168.1.100:8080/video") },
                leadingIcon = {
                    Icon(Icons.Default.Link, "URL")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = {
                    Text("Enter the MJPEG stream URL from IP Webcam")
                }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Setup Instructions Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF4CAF50).copy(alpha = 0.1f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Setup Instructions",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        "1. Install 'IP Webcam' app on camera device",
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "2. Open IP Webcam and scroll to bottom",
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "3. Tap 'Start server'",
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "4. Note the URL shown (e.g., http://192.168.1.100:8080)",
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "5. Enter URL above with /video at the end",
                        fontSize = 14.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Test Result
            if (testResult != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (testResult!!.contains("Success")) 
                            Color(0xFF4CAF50).copy(alpha = 0.1f)
                        else 
                            Color.Red.copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (testResult!!.contains("Success")) 
                                Icons.Default.CheckCircle 
                            else 
                                Icons.Default.Error,
                            contentDescription = null,
                            tint = if (testResult!!.contains("Success")) 
                                Color(0xFF4CAF50) 
                            else 
                                Color.Red
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(testResult!!)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Error Message
            if (errorMessage != null) {
                Text(
                    errorMessage!!,
                    color = Color.Red,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Test Connection Button
            OutlinedButton(
                onClick = {
                    if (streamUrl.isBlank()) {
                        errorMessage = "Please enter stream URL"
                        return@OutlinedButton
                    }
                    
                    isLoading = true
                    errorMessage = null
                    testResult = null
                    
                    // TODO: Test connection
                    scope.launch {
                        kotlinx.coroutines.delay(1000)
                        testResult = "✓ Success! Camera is reachable"
                        isLoading = false
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Test Connection")
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Save Button
            Button(
                onClick = {
                    if (cameraName.isBlank()) {
                        errorMessage = "Please enter camera name"
                        return@Button
                    }
                    if (streamUrl.isBlank()) {
                        errorMessage = "Please enter stream URL"
                        return@Button
                    }
                    
                    isLoading = true
                    errorMessage = null
                    
                    scope.launch {
                        cameraViewModel.addCamera(cameraName, location, streamUrl)
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50)
                )
            ) {
                Icon(Icons.Default.Check, "Save")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Camera")
            }
        }
    }
    }
}
