package com.aicorp.studio.capture.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aicorp.studio.R
import com.aicorp.studio.capture.handoff.ExternalAgent
import com.aicorp.studio.core.CredentialStore
import com.aicorp.studio.core.TepeuMemoryStore
import java.io.File

private val Navy = Color(0xFF06152B)
private val Panel = Color(0xFF0B1D38)
private val Cyan = Color(0xFF00E5FF)
private val Blue = Color(0xFF168DFF)

@Composable
fun AiCorpDashboard(
    onPrepareNext: () -> Unit,
    onDispatchTepeu: (String, List<File>, String) -> Unit = { _, _, _ -> },
    onOpenSettings: () -> Unit,
    outstandingHandoff: String? = null,
    onOpenCapture: () -> Unit = {},
    onOpenCamera: () -> Unit = {},
    onSelectAgent: (ExternalAgent) -> Unit = {},
    onStartSift: () -> Unit = {},
    releasesDirectory: File,
    workspaceLocation: String = "Private app workspace",
    liveStage: String = "idle",
    floodgates: List<String> = emptyList(),
    onChooseWorkspace: () -> Unit = {},
    onImportPrivateContent: () -> Unit = {},
    nativeCredentials: CredentialStore? = null,
    releaseRefreshToken: Int = 0,
    onImportTepeuFiles: () -> Unit = {},
    tepeuImportedFileCount: Int = 0,
    tepeuMemoryStore: TepeuMemoryStore? = null,
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF061226), Navy, Color(0xFF020A18))))
            .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BrandHeader(onOpenSettings)
        Spacer(Modifier.height(12.dp))
        Spacer(Modifier.height(6.dp))
        Text("PRODUCTION PIPELINE", color = Cyan, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(12.dp))
        nativeCredentials?.let { credentials -> tepeuMemoryStore?.let { memoryStore ->
            TepeuArchitectOffice(credentials = credentials, memoryStore = memoryStore, onDispatch = onDispatchTepeu, onOpenCamera = onOpenCamera, onImportFiles = onImportTepeuFiles, importedFileCount = tepeuImportedFileCount)
            Spacer(Modifier.height(12.dp))
        } }
        Surface(modifier = Modifier.fillMaxWidth().border(1.dp, Cyan.copy(alpha = .55f), RoundedCornerShape(16.dp)), color = Panel, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("LIVE WORKSPACE STATE", color = Cyan, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onChooseWorkspace) { Text("Choose folder") }
                }
                TextButton(onClick = onImportPrivateContent, modifier = Modifier.fillMaxWidth()) { Text("Offer import of private project and finished products") }
                Text("Stage: $liveStage", color = Color.White, fontSize = 14.sp)
                Text("Floodgates: ${floodgates.ifEmpty { listOf("1:open", "2:open", "3:open", "4:open") }.joinToString(" · ")}", color = Color(0xFFB7C8E1), fontSize = 12.sp)
                Text(workspaceLocation, color = Color(0xFF849AB8), fontSize = 11.sp, maxLines = 2)
                Text("Returns advance the river automatically; file safety still offers accept or discard.", color = Color(0xFF849AB8), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        PipelineNode("Gemini — Intake", "Frame the raw idea into the intake brief · dispatch", Icons.Default.Hub, false, onClick = { onSelectAgent(ExternalAgent.GEMINI) })
        FlowArrow()
        PipelineNode("ChatGPT — Architect", "Shape the raw idea · tap to dispatch", Icons.Default.AutoAwesome, false, onClick = { onSelectAgent(ExternalAgent.CHATGPT) })
        FlowArrow()
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            PipelineNode("Gemini — Mill", "Mill implementation · dispatch", Icons.Default.Hub, false, Modifier.weight(1f), onClick = { onSelectAgent(ExternalAgent.GEMINI) })
            Icon(Icons.Default.Sync, contentDescription = "Gemini and Muse mill", tint = Cyan, modifier = Modifier.size(32.dp))
            PipelineNode("Muse — Mill", "Refine mill output · dispatch", Icons.Default.AutoAwesome, false, Modifier.weight(1f), onClick = { onSelectAgent(ExternalAgent.MUSE) })
        }
        FlowArrow()
        PipelineNode("Sift Floodgate 2", "Choose real Claude, Gemini, or Muse dispatch", Icons.Default.FilterAlt, false, onClick = onStartSift)
        FlowArrow()
        PipelineNode("Muse — Check", "Pre-build check · tap to dispatch", Icons.Default.AutoAwesome, false, onClick = { onSelectAgent(ExternalAgent.MUSE) })
        FlowArrow()
        PipelineNode("Manus — Builder", "Build and package · tap to dispatch", Icons.Default.Build, false, onClick = { onSelectAgent(ExternalAgent.MANUS) })
        FlowArrow()
        PipelineNode("Floodgate 4 · Finished Product Shelf", "Post-build validation and automatic rework if needed", Icons.Default.Build, false, onClick = { onSelectAgent(ExternalAgent.MANUS) })
        Spacer(Modifier.height(14.dp))
        FinishedProductShelf(releasesDirectory, releaseRefreshToken)
        Spacer(Modifier.height(12.dp))
        Surface(modifier = Modifier.fillMaxWidth().border(1.dp, Blue.copy(alpha = .5f), RoundedCornerShape(16.dp)).clickable(enabled = outstandingHandoff != null) { onOpenCapture() }, shape = RoundedCornerShape(16.dp), color = Panel) {
            Column(Modifier.padding(14.dp)) {
                Text("HANDOFF QUEUE", color = Cyan, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(7.dp))
                if (outstandingHandoff == null) {
                    Text("Queue is empty", color = Color(0xFFB7C8E1), fontSize = 14.sp)
                    Text("Prepare an assignment to begin. AI lanes are not live-connected in this build.", color = Color(0xFF849AB8), fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 4.dp))
                } else {
                    Text("AWAITING RETURN", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(outstandingHandoff, color = Color(0xFFB7C8E1), fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                    Text("Sent using Android share flow; return capture and file-safety actions are available.", color = Color(0xFF849AB8), fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 4.dp))
                    Text("Tap here to capture the return — or discard this handoff.", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Button(onClick = onPrepareNext, modifier = Modifier.fillMaxWidth().height(62.dp), shape = RoundedCornerShape(32.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00CFF2), contentColor = Color.White)) {
            Text("PREPARE NEXT AGENT", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = .4.sp)
        }
        Text("The machine carries and self-advances; you can inspect and intervene.", color = Color(0xFF7993B5), fontSize = 12.sp, modifier = Modifier.padding(top = 9.dp, bottom = 10.dp))
    }
}

@Composable
private fun BrandHeader(onOpenSettings: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().border(1.dp, Blue.copy(alpha = .32f), RoundedCornerShape(20.dp)), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF091A33))) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ai_corp_mark), contentDescription = "AI CORP hexagonal orbital logo", contentScale = ContentScale.Crop, modifier = Modifier.size(66.dp).clip(CircleShape))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("AI CORP", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = .8.sp)
                Text("Master Workspace Studio", color = Cyan, fontSize = 14.sp)
            }
            IconButton(onClick = onOpenSettings) { Icon(Icons.Default.Settings, contentDescription = "Open provider and persona settings", tint = Cyan) }
        }
    }
}

@Composable
private fun PipelineNode(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val glow = if (active) Cyan else Blue
    Surface(modifier = modifier.fillMaxWidth().border(1.dp, glow.copy(alpha = .8f), RoundedCornerShape(16.dp)).then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier), color = Panel, shape = RoundedCornerShape(16.dp)) {
        Row(modifier = Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(31.dp)); Spacer(Modifier.width(12.dp))
            Column { Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold); Text(subtitle, color = Color(0xFF9AB1D2), fontSize = 11.sp, lineHeight = 15.sp) }
        }
    }
}

@Composable
private fun FlowArrow() {
    Box(Modifier.height(22.dp), contentAlignment = Alignment.Center) { Spacer(Modifier.width(2.dp).height(18.dp).background(Brush.verticalGradient(listOf(Cyan, Blue)))) }
}
