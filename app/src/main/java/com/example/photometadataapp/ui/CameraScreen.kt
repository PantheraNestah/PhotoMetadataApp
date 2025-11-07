package com.example.photometadataapp.ui

import android.Manifest
import android.content.Context
import android.graphics.BitmapFactory
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.example.photometadataapp.data.model.PhotoRecord
import com.example.photometadataapp.utils.LocationHelper
import com.example.photometadataapp.viewmodel.PhotoViewModel
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun CameraScreen(viewModel: PhotoViewModel, navController: NavController) {
    val context = LocalContext.current
    val imageCapture = remember { ImageCapture.Builder().build() }
    val locationHelper = remember { LocationHelper(context) }
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    var capturedPhotoFile by remember { mutableStateOf<File?>(null) }

    val permissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    LaunchedEffect(Unit) {
        permissionsLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION))
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        CameraPreview(imageCapture)
        Spacer(Modifier.height(12.dp))
        Button(onClick = {
            capturePhoto(context, imageCapture, cameraExecutor) { file ->
                capturedPhotoFile = file
            }
        }) {
            Text("Capture Photo")
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = { navController.navigate("gallery") }) {
            Text("Go to Gallery")
        }
    }

    capturedPhotoFile?.let { file ->
        DescriptionDialog(
            photoFile = file,
            onSave = { description ->
                locationHelper.getCurrentLocation { lat, lon ->
                    val record = PhotoRecord(
                        imagePath = file.absolutePath,
                        description = description,
                        timestamp = System.currentTimeMillis(),
                        latitude = lat,
                        longitude = lon
                    )
                    viewModel.insertRecord(record)
                    capturedPhotoFile = null
                }
            },
            onDismiss = {
                file.delete()
                capturedPhotoFile = null
            }
        )
    }
}

@Composable
fun DescriptionDialog(photoFile: File, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var description by remember { mutableStateOf("") }
    val bitmap = remember(photoFile) {
        BitmapFactory.decodeFile(photoFile.absolutePath)?.asImageBitmap()
    }

    var isTextFieldFocused by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Description") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                bitmap?.let {
                    val imageModifier = if (isTextFieldFocused) {
                        Modifier.fillMaxWidth().height(100.dp)
                    } else {
                        Modifier.fillMaxWidth().height(200.dp)
                    }
                    Image(
                        bitmap = it,
                        contentDescription = "Captured photo thumbnail",
                        modifier = imageModifier
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                TextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .onFocusChanged { focusState ->
                            isTextFieldFocused = focusState.isFocused
                        },
                    singleLine = false
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(description) }) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CameraPreview(imageCapture: ImageCapture) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    AndroidView(factory = { ctx ->
        val previewView = PreviewView(ctx)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                Log.e("CameraPreview", "Binding failed", e)
            }
        }, ContextCompat.getMainExecutor(context))
        previewView
    }, modifier = Modifier.height(400.dp).fillMaxWidth())
}

fun capturePhoto(
    context: Context,
    imageCapture: ImageCapture,
    cameraExecutor: ExecutorService,
    onPhotoCaptured: (File) -> Unit
) {
    val photoFile = File(context.externalCacheDir, "${System.currentTimeMillis()}.jpg")
    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        cameraExecutor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onError(exc: ImageCaptureException) {
                Log.e("Camera", "Photo capture failed: ${exc.message}", exc)
            }

            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                onPhotoCaptured(photoFile)
            }
        }
    )
}
