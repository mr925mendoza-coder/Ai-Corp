package com.aicorp.studio.capture.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aicorp.studio.capture.handoff.ExternalAgent
import com.aicorp.studio.capture.pipeline.PipelineTask
import com.aicorp.studio.capture.pipeline.PipelineTaskStatus
import com.aicorp.studio.capture.pipeline.TaskKind

/**
 * Pipeline dashboard.
 *
 * FIX (defect 7): the draft rendered a hardcoded sample task list and ignored
 * the pipeline entirely. This renders the tasks it is GIVEN (the real
 * pipeline's snapshot) and shows an honest empty state when there are none.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PipelineDashboardScreen(
    projectName: String,
    tasks: List<PipelineTask>,
    onDispatchTask: (PipelineTask) -> Unit,
    onReviewTask: (PipelineTask) -> Unit,
) {
    val progress = if (tasks.isEmpty()) {
        0f
    } else {
        tasks.count { it.status == PipelineTaskStatus.COMPLETED }.toFloat() / tasks.size.toFloat()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "MULTI-AGENT PIPELINE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.2.sp,
                                color = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Text(
                            text = projectName,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
        ) {
            PipelineProgressCard(progress = progress)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Execution Chain",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(bottom = 8.dp),
            )

            if (tasks.isEmpty()) {
                Text(
                    text = "No tasks in this pipeline yet. When the coordinator prepares assignments, they will appear here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                ) {
                    itemsIndexed(tasks) { index, task ->
                        PipelineTaskCard(
                            stepIndex = index + 1,
                            task = task,
                            onDispatch = { onDispatchTask(task) },
                            onReview = { onReviewTask(task) },
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PipelineProgressCard(progress: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Overall Pipeline Progress",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

@Composable
private fun PipelineTaskCard(
    stepIndex: Int,
    task: PipelineTask,
    onDispatch: () -> Unit,
    onReview: () -> Unit,
) {
    val borderColor by animateColorAsState(
        targetValue = when (task.status) {
            PipelineTaskStatus.IN_PROGRESS -> MaterialTheme.colorScheme.primary
            PipelineTaskStatus.AWAITING_REVIEW -> Color(0xFFFFA000)
            PipelineTaskStatus.COMPLETED -> Color(0xFF2E7D32).copy(alpha = 0.5f)
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        label = "borderColor",
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusIcon(status = task.status)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$stepIndex · ${task.id} · ${task.title}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                AgentBadge(task = task)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = task.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.weight(1f))
                when (task.status) {
                    PipelineTaskStatus.PENDING -> OutlinedButton(
                        onClick = onDispatch,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Dispatch")
                    }

                    PipelineTaskStatus.IN_PROGRESS -> Button(
                        onClick = onDispatch,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Re-dispatch Assignment")
                    }

                    PipelineTaskStatus.AWAITING_REVIEW -> Button(
                        onClick = onReview,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA000)),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Icon(Icons.Default.HourglassTop, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Review Returned Code")
                    }

                    PipelineTaskStatus.COMPLETED -> Surface(
                        color = Color(0xFF2E7D32).copy(alpha = 0.1f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "Completed",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF2E7D32),
                        )
                    }

                    PipelineTaskStatus.FAILED -> Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "Failed — retry or replace explicitly",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusIcon(status: PipelineTaskStatus) {
    when (status) {
        PipelineTaskStatus.COMPLETED -> Icon(
            Icons.Default.CheckCircle,
            contentDescription = null,
            tint = Color(0xFF2E7D32),
            modifier = Modifier.size(20.dp),
        )

        PipelineTaskStatus.IN_PROGRESS -> CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.primary,
        )

        PipelineTaskStatus.AWAITING_REVIEW -> Icon(
            Icons.Default.HourglassTop,
            contentDescription = null,
            tint = Color(0xFFFFA000),
            modifier = Modifier.size(20.dp),
        )

        PipelineTaskStatus.PENDING -> Icon(
            Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp),
        )

        PipelineTaskStatus.FAILED -> Icon(
            Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun AgentBadge(task: PipelineTask) {
    val (label, bg, fg) = when {
        task.kind == TaskKind.SIFT ->
            Triple("Sifter (conditional)", Color(0xFFFFA000).copy(alpha = 0.15f), Color(0xFFFFA000))

        task.assignedAgent == ExternalAgent.GEMINI ->
            Triple("Gemini", Color(0xFF1E88E5).copy(alpha = 0.15f), Color(0xFF1E88E5))

        task.assignedAgent == ExternalAgent.MUSE ->
            Triple("Muse", Color(0xFF8E24AA).copy(alpha = 0.15f), Color(0xFF8E24AA))

        task.assignedAgent == ExternalAgent.CHATGPT ->
            Triple("ChatGPT", Color(0xFF00897B).copy(alpha = 0.15f), Color(0xFF00897B))

        task.assignedAgent == ExternalAgent.MANUS ->
            Triple("Manus", Color(0xFFD81B60).copy(alpha = 0.15f), Color(0xFFD81B60))

        else ->
            Triple("Unassigned", Color.Gray.copy(alpha = 0.15f), Color.Gray)
    }
    Surface(color = bg, shape = CircleShape) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
        )
    }
}
