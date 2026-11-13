package com.aicorp.studio.capture.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.YuvImage
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.UseCase
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.aicorp.studio.core.CredentialStore
import com.aicorp.studio.core.GeminiNativeAgentClient
import com.aicorp.studio.core.TepeuIdentity
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

private data class SuperVizLiveFrame(val jpegBytes: ByteArray, val capturedAtElapsedMs: Long)

@Composable
fun SchematicCameraDialog(
    onCaptured: (File) -> Unit,
    onDismiss: () -> Unit,
    visionMode: Boolean = false,
    credentials: CredentialStore? = null,
    systemPromptProvider: () -> String = { TepeuIdentity.systemPrompt() },
    historyProvider: () -> List<Pair<String, String>> = { emptyList() },
    onVisionExchange: ((String, String, File?) -> Unit)? = null,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val handler = remember { Handler(Looper.getMainLooper()) }
    val cameraExecutor: Executor = remember(context) { ContextCompat.getMainExecutor(context) }
    val analysisExecutor = remember(context) { Executors.newSingleThreadExecutor() }
    val latestLiveFrame = remember { AtomicReference<SuperVizLiveFrame?>(null) }
    val lastSampledFrameAt = remember { AtomicLong(0L) }
    val galleryDirectory = remember(context, visionMode) {
        if (visionMode) superVizGalleryDirectory(context).apply { mkdirs() } else null
    }

    var granted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    var microphoneGranted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) }
    var capture by remember { mutableStateOf<ImageCapture?>(null) }
    var pendingCapturedPhotoForVision by remember { mutableStateOf<File?>(null) }
    var galleryFiles by remember(galleryDirectory) { mutableStateOf(galleryDirectory?.let(::loadGalleryFiles).orEmpty()) }
    var selectedGalleryPhoto by remember { mutableStateOf<File?>(null) }
    var showPrivateGallery by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var isCapturing by remember { mutableStateOf(false) }
    var voiceStatus by remember { mutableStateOf(if (visionMode) "Tepeu camera ready when microphone permission is granted" else "") }
    val requestPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    val requestMicrophonePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { microphoneGranted = it }

    DisposableEffect(context, analysisExecutor) {
        onDispose {
            latestLiveFrame.set(null)
            runCatching { ProcessCameraProvider.getInstance(context).get().unbindAll() }
            analysisExecutor.shutdownNow()
        }
    }

    DisposableEffect(visionMode, granted, microphoneGranted, credentials) {
        if (!visionMode || !granted || !microphoneGranted) return@DisposableEffect onDispose { }
        var recognizer: SpeechRecognizer? = null
        var speaking = false
        var processing = false
        var closed = false
        lateinit var listen: () -> Unit
        lateinit var tts: TextToSpeech
        fun speak(message: String, resumeListening: Boolean) {
            speaking = true
            voiceStatus = "Tepeu is speaking…"
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "tepeu-camera-${System.currentTimeMillis()}")
            if (!resumeListening) closed = true
        }
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) speak("Tepeu camera is ready. I can inspect a recent live view when you ask, or look at a picture you snap.", true)
        }
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) {
                handler.post {
                    speaking = false
                    if (!closed && !processing) listen()
                }
            }
            override fun onError(utteranceId: String?) { handler.post { speaking = false; if (!closed && !processing) listen() } }
        })
        listen = fun() {
            if (closed || speaking || processing || !SpeechRecognizer.isRecognitionAvailable(context)) return
            recognizer?.destroy()
            recognizer = SpeechRecognizer.createSpeechRecognizer(context).also { speech ->
                speech.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) { voiceStatus = "Listening — finish speaking when you are ready" }
                    override fun onBeginningOfSpeech() { voiceStatus = "Listening to you…" }
                    override fun onRmsChanged(rmsdB: Float) = Unit
                    override fun onBufferReceived(buffer: ByteArray?) = Unit
                    override fun onEndOfSpeech() { voiceStatus = "Processing your request…" }
                    override fun onPartialResults(partialResults: Bundle?) = Unit
                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                    override fun onResults(results: Bundle?) {
                        recognizer?.cancel()
                        val heard = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim().orEmpty()
                        if (heard.isBlank()) { handler.postDelayed({ listen() }, 700); return }
                        if (heard.contains("close camera", true) || heard.equals("close", true)) {
                            speak("Closing Tepeu camera.", false)
                            handler.postDelayed(onDismiss, 500)
                            return
                        }
                        processing = true
                        voiceStatus = "Tepeu is checking the current camera view…"
                        val snappedPhoto = pendingCapturedPhotoForVision
                        pendingCapturedPhotoForVision = null
                        val freshFrame = latestLiveFrame.get()?.takeIf {
                            SystemClock.elapsedRealtime() - it.capturedAtElapsedMs <= LIVE_FRAME_MAX_AGE_MS
                        }
                        val snappedBytes = snappedPhoto?.takeIf { it.isFile }?.let { runCatching { it.readBytes() }.getOrNull() }
                        val usedPhoto = snappedPhoto?.takeIf { snappedBytes != null }
                        val imageBytes = snappedBytes ?: freshFrame?.jpegBytes
                        val history = historyProvider()
                        scope.launch {
                            val result = credentials?.let {
                                GeminiNativeAgentClient(it).sendVision(
                                    persona = TepeuIdentity.PERSONA_NAME,
                                    systemPrompt = systemPromptProvider(),
                                    history = history,
                                    userText = heard,
                                    imageBytes = imageBytes,
                                )
                            } ?: Result.failure(IllegalStateException("Shared Gemini API key is not connected"))
                            val reply = result.getOrElse { "Tepeu could not answer: ${it.message ?: "Gemini request failed"}" }
                            handler.post {
                                processing = false
                                onVisionExchange?.invoke(heard, reply, usedPhoto)
                                speak(reply, true)
                            }
                        }
                    }
                    override fun onError(error: Int) { if (!closed && !speaking && !processing) handler.postDelayed({ listen() }, 700) }
                })
                speech.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                })
            }
        }
        if (SpeechRecognizer.isRecognitionAvailable(context)) handler.postDelayed({ listen() }, 900)
        else voiceStatus = "Android speech recognition is unavailable"
        onDispose {
            closed = true
            recognizer?.cancel(); recognizer?.destroy()
            tts.stop(); tts.shutdown(); handler.removeCallbacksAndMessages(null)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(if (visionMode) "TEPEU · LIVE CAMERA / SUPERVIZ VISION" else "SCHEMATIC CAMERA", style = MaterialTheme.typography.titleLarge)
                Text(
                    if (visionMode) "Tepeu can answer using a recent sampled frame from the live preview—no photo is required, and continuous video is not sent. Snap a picture to save it in AI Corp's private camera gallery. Camera and microphone permissions are requested separately."
                    else "Photograph your drawing. The image will be attached to the agent handoff.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (visionMode && granted) Text(if (microphoneGranted) voiceStatus else "Allow microphone access to ask Tepeu questions by voice.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                if (!granted) {
                    Text("Camera permission is needed to take a photo.", style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = { requestPermission.launch(Manifest.permission.CAMERA) }, modifier = Modifier.fillMaxWidth()) { Text("Allow camera") }
                } else {
                    AndroidView(modifier = Modifier.fillMaxWidth().height(400.dp), factory = { ctx ->
                        PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FIT_CENTER
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            val providerFuture = ProcessCameraProvider.getInstance(ctx)
                            providerFuture.addListener({
                                try {
                                    val provider = providerFuture.get()
                                    val preview = Preview.Builder().build().also { it.surfaceProvider = surfaceProvider }
                                    val imageCapture = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
                                    val useCases = arrayListOf<UseCase>(preview, imageCapture)
                                    if (visionMode) {
                                        val analysis = ImageAnalysis.Builder()
                                            .setTargetResolution(Size(640, 480))
                                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                            .build()
                                        analysis.setAnalyzer(analysisExecutor) { frame ->
                                            try {
                                                val now = SystemClock.elapsedRealtime()
                                                if (now - lastSampledFrameAt.get() >= LIVE_FRAME_SAMPLE_INTERVAL_MS) {
                                                    lastSampledFrameAt.set(now)
                                                    val jpeg = frame.toSuperVizJpeg()
                                                    if (jpeg != null) {
                                                        latestLiveFrame.set(SuperVizLiveFrame(jpeg, now))
                                                    }
                                                }
                                            } catch (_: Exception) {
                                                // A dropped/unsupported frame must not stop the camera or voice flow.
                                            } finally {
                                                frame.close()
                                            }
                                        }
                                        useCases += analysis
                                    }
                                    provider.unbindAll()
                                    provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, *useCases.toTypedArray())
                                    capture = imageCapture
                                } catch (e: Exception) {
                                    cameraError = e.localizedMessage ?: "Could not start the camera."
                                }
                            }, cameraExecutor)
                        }
                    })
                    if (visionMode && !microphoneGranted) {
                        Button(onClick = { requestMicrophonePermission.launch(Manifest.permission.RECORD_AUDIO) }, modifier = Modifier.fillMaxWidth()) { Text("Allow microphone for Tepeu voice") }
                    }
                    cameraError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Close camera") }
                    if (granted) Button(enabled = capture != null && !isCapturing, onClick = {
                        val target = capture ?: return@Button
                        isCapturing = true
                        cameraError = null
                        val photo = File(context.cacheDir, "superviz-${System.currentTimeMillis()}.jpg")
                        target.takePicture(ImageCapture.OutputFileOptions.Builder(photo).build(), cameraExecutor, object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                val prepared = runCatching {
                                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                                    BitmapFactory.decodeFile(photo.absolutePath, bounds)
                                    var sample = 1
                                    while (bounds.outWidth / sample > 1280 || bounds.outHeight / sample > 1280) sample *= 2
                                    val bitmap = BitmapFactory.decodeFile(photo.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
                                        ?: error("Could not process image")
                                    try {
                                        photo.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 76, it) }
                                    } finally {
                                        bitmap.recycle()
                                    }
                                }
                                if (prepared.isFailure) {
                                    photo.delete()
                                    cameraError = prepared.exceptionOrNull()?.localizedMessage ?: "Could not prepare image."
                                    isCapturing = false
                                    return
                                }
                                val savedPhoto = if (visionMode) {
                                    runCatching {
                                        val gallery = galleryDirectory ?: error("Private gallery is unavailable")
                                        gallery.mkdirs()
                                        val destination = File(gallery, "superviz-${System.currentTimeMillis()}.jpg")
                                        photo.copyTo(destination, overwrite = false)
                                        photo.delete()
                                        destination
                                    }.getOrElse { error ->
                                        photo.delete()
                                        cameraError = "Picture captured, but it could not be saved to AI Corp's private gallery: ${error.localizedMessage ?: "storage error"}"
                                        null
                                    }
                                } else photo
                                if (savedPhoto != null) {
                                    pendingCapturedPhotoForVision = savedPhoto.takeIf { visionMode }
                                    if (visionMode) {
                                        galleryFiles = galleryDirectory?.let(::loadGalleryFiles).orEmpty()
                                        selectedGalleryPhoto = savedPhoto
                                    }
                                    onCaptured(savedPhoto)
                                }
                                isCapturing = false
                            }
                            override fun onError(exception: ImageCaptureException) {
                                isCapturing = false
                                cameraError = exception.localizedMessage ?: "Photo capture failed."
                            }
                        })
                    }, modifier = Modifier.weight(1f)) { if (isCapturing) CircularProgressIndicator() else Text("Snap picture") }
                }
                if (visionMode && granted) {
                    OutlinedButton(
                        onClick = {
                            galleryFiles = galleryDirectory?.let(::loadGalleryFiles).orEmpty()
                            selectedGalleryPhoto = galleryFiles.firstOrNull()
                            showPrivateGallery = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Open AI Corp private gallery (${galleryFiles.size})") }
                }
            }
        }
    }

    if (visionMode && showPrivateGallery) {
        PrivateCameraGalleryDialog(
            files = galleryFiles,
            selectedFile = selectedGalleryPhoto,
            onSelect = { selectedGalleryPhoto = it },
            onDismiss = { showPrivateGallery = false },
        )
    }
}

@Composable
private fun PrivateCameraGalleryDialog(
    files: List<File>,
    selectedFile: File?,
    onSelect: (File) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("AI CORP PRIVATE CAMERA GALLERY", style = MaterialTheme.typography.titleMedium)
                Text("Photos are stored only in AI Corp's private app storage—not in the device's shared Photos/Gallery.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (files.isEmpty()) {
                    Text("No SuperViz pictures saved yet. Use Snap picture in the camera to add one.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    val selected = selectedFile?.takeIf { it.isFile } ?: files.firstOrNull()
                    selected?.let { GalleryPhotoImage(file = it, maxDimension = 960, modifier = Modifier.fillMaxWidth().height(240.dp)) }
                    selected?.let { Text(it.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    LazyColumn(Modifier.fillMaxWidth().height(220.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(files, key = { it.name }) { file ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onSelect(file) }.padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                GalleryPhotoImage(file = file, maxDimension = 144, modifier = Modifier.height(64.dp).weight(1f))
                                Text(file.name, modifier = Modifier.weight(2f), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Done") }
            }
        }
    }
}

@Composable
fun SuperVizGalleryPicker(
    onPhotosSelected: (List<File>) -> Unit,
    onDismiss: () -> Unit,
    allowMultiple: Boolean = false,
) {
    val context = LocalContext.current
    val directory = remember(context) { superVizGalleryDirectory(context) }
    val scope = rememberCoroutineScope()
    var files by remember { mutableStateOf<List<File>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var readError by remember { mutableStateOf<String?>(null) }
    var selectedPaths by remember(files) { mutableStateOf<Set<String>>(emptySet()) }

    suspend fun refreshGallery() {
        loading = true
        readError = null
        val result = runCatching {
            withContext(Dispatchers.IO) {
                if (!directory.exists() && !directory.mkdirs()) error("Could not create the private gallery folder")
                if (!directory.isDirectory || !directory.canRead()) error("The private gallery folder is not readable")
                val entries = directory.listFiles() ?: error("Android could not list the private gallery folder")
                entries.filter { it.isFile && it.length() > 0L && it.extension.lowercase() in setOf("jpg", "jpeg", "png", "webp") }
                    .sortedByDescending { it.lastModified() }
                    .take(MAX_GALLERY_ITEMS)
            }
        }
        result.onSuccess { files = it }.onFailure { readError = it.localizedMessage ?: "Could not read the private gallery folder" }
        loading = false
    }

    LaunchedEffect(directory) { refreshGallery() }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SUPERVIZ PRIVATE PHOTO GALLERY", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (allowMultiple) "Select one or more saved photos to attach. Originals remain in app storage."
                    else "Select a saved photo. The original remains in app storage.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (loading) {
                    Text("Checking AI Corp's private camera gallery…", style = MaterialTheme.typography.bodyMedium)
                } else if (readError != null) {
                    Text("Could not open the private SuperViz gallery: $readError\n${directory.absolutePath}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = { scope.launch { refreshGallery() } }, modifier = Modifier.fillMaxWidth()) { Text("Retry gallery scan") }
                } else if (files.isEmpty()) {
                    Text("No SuperViz photos found in AI Corp's private gallery yet.\n${directory.absolutePath}", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = { scope.launch { refreshGallery() } }, modifier = Modifier.fillMaxWidth()) { Text("Refresh gallery") }
                } else {
                    files.firstOrNull { it.absolutePath in selectedPaths }?.let { GalleryPhotoImage(file = it, maxDimension = 800, modifier = Modifier.fillMaxWidth().height(200.dp)) }
                    LazyColumn(Modifier.fillMaxWidth().height(220.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(files, key = { it.name }) { file ->
                            val isSelected = file.absolutePath in selectedPaths
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    selectedPaths = when {
                                        allowMultiple && isSelected -> selectedPaths - file.absolutePath
                                        allowMultiple -> selectedPaths + file.absolutePath
                                        else -> setOf(file.absolutePath)
                                    }
                                }.padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                GalleryPhotoImage(file = file, maxDimension = 144, modifier = Modifier.height(60.dp).weight(1f))
                                Column(Modifier.weight(2f)) {
                                    Text(file.name, style = MaterialTheme.typography.bodySmall)
                                    Text(if (isSelected) "Selected" else "Tap to select", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(
                        onClick = {
                            onPhotosSelected(files.filter { it.absolutePath in selectedPaths && it.isFile })
                            onDismiss()
                        },
                        enabled = !loading && selectedPaths.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                    ) { Text(if (allowMultiple) "Attach ${selectedPaths.size} photo(s)" else "Attach selected photo") }
                }
            }
        }
    }
}

@Composable
private fun GalleryPhotoImage(file: File, maxDimension: Int, modifier: Modifier = Modifier) {
    val bitmap = remember(file.absolutePath, file.lastModified(), maxDimension) { decodeGalleryBitmap(file, maxDimension) }
    DisposableEffect(bitmap) {
        onDispose { bitmap?.recycle() }
    }
    if (bitmap != null) {
        Image(bitmap = bitmap.asImageBitmap(), contentDescription = "Saved SuperViz camera photo", contentScale = ContentScale.Fit, modifier = modifier)
    } else {
        Surface(modifier = modifier, color = MaterialTheme.colorScheme.surfaceVariant) { }
    }
}

private fun decodeGalleryBitmap(file: File, maxDimension: Int): Bitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
    var sample = 1
    while (bounds.outWidth / sample > maxDimension || bounds.outHeight / sample > maxDimension) sample *= 2
    BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
}.getOrNull()

internal fun superVizGalleryDirectory(context: Context): File = File(context.filesDir, "superviz-gallery")

private fun loadGalleryFiles(directory: File): List<File> = runCatching {
    directory.listFiles { file -> file.isFile && file.length() > 0L && file.extension.lowercase() in setOf("jpg", "jpeg", "png", "webp") }
        .orEmpty()
        .sortedByDescending { it.lastModified() }
        .take(MAX_GALLERY_ITEMS)
}.getOrDefault(emptyList())

@SuppressLint("UnsafeOptInUsageError")
private fun ImageProxy.toSuperVizJpeg(): ByteArray? {
    val source = image ?: return null
    val width = source.width and -2
    val height = source.height and -2
    if (width <= 0 || height <= 0) return null
    val ySize = width * height
    val nv21 = ByteArray(ySize + ySize / 2)
    val yPlane = planes[0]
    val yBuffer = yPlane.buffer
    for (row in 0 until height) {
        val sourceRow = row * yPlane.rowStride
        val destinationRow = row * width
        for (column in 0 until width) nv21[destinationRow + column] = yBuffer.get(sourceRow + column)
    }
    val uPlane = planes[1]
    val vPlane = planes[2]
    val uBuffer = uPlane.buffer
    val vBuffer = vPlane.buffer
    var destination = ySize
    for (row in 0 until height / 2) {
        val uRow = row * uPlane.rowStride
        val vRow = row * vPlane.rowStride
        for (column in 0 until width / 2) {
            nv21[destination++] = vBuffer.get(vRow + column * vPlane.pixelStride)
            nv21[destination++] = uBuffer.get(uRow + column * uPlane.pixelStride)
        }
    }
    val compressed = ByteArrayOutputStream()
    if (!YuvImage(nv21, ImageFormat.NV21, width, height, null).compressToJpeg(Rect(0, 0, width, height), LIVE_FRAME_JPEG_QUALITY, compressed)) return null
    val raw = BitmapFactory.decodeByteArray(compressed.toByteArray(), 0, compressed.size()) ?: return null
    val rotation = imageInfo.rotationDegrees
    val oriented = if (rotation != 0) {
        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
        Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true).also { if (it !== raw) raw.recycle() }
    } else raw
    val longestSide = maxOf(oriented.width, oriented.height)
    val outputBitmap = if (longestSide > LIVE_FRAME_MAX_DIMENSION) {
        val scale = LIVE_FRAME_MAX_DIMENSION.toFloat() / longestSide
        Bitmap.createScaledBitmap(oriented, (oriented.width * scale).toInt().coerceAtLeast(1), (oriented.height * scale).toInt().coerceAtLeast(1), true)
            .also { if (it !== oriented) oriented.recycle() }
    } else oriented
    return try {
        ByteArrayOutputStream().use { output ->
            outputBitmap.compress(Bitmap.CompressFormat.JPEG, LIVE_FRAME_JPEG_QUALITY, output)
            output.toByteArray()
        }
    } finally {
        outputBitmap.recycle()
    }
}

private const val LIVE_FRAME_SAMPLE_INTERVAL_MS = 1_000L
private const val LIVE_FRAME_MAX_AGE_MS = 3_000L
private const val LIVE_FRAME_MAX_DIMENSION = 640
private const val LIVE_FRAME_JPEG_QUALITY = 58
private const val MAX_GALLERY_ITEMS = 300
