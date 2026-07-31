package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WorkflowStep
import com.example.ui.theme.*

@Composable
fun FlowDashboardCard(
    currentStep: WorkflowStep,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SurfaceHighlightDark))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(YoutubeRed.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.RocketLaunch,
                            contentDescription = "App Flow",
                            tint = YoutubeRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "AI Studio Workflow Flow",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                        )
                        Text(
                            text = "Real-time process status from Input to 99.98% SEO Result",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryDark)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = when (currentStep) {
                        WorkflowStep.COMPLETED -> CtrGreenBg
                        WorkflowStep.AI_ANALYSIS -> YoutubeRed.copy(alpha = 0.2f)
                        else -> SurfaceHighlightDark
                    }
                ) {
                    Text(
                        text = "Step ${currentStep.stepNumber}/4",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = when (currentStep) {
                                WorkflowStep.COMPLETED -> CtrGreen
                                WorkflowStep.AI_ANALYSIS -> YoutubeRedAccent
                                else -> TextSecondaryDark
                            }
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Step Progress Timeline Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WorkflowStepItem(
                    stepNumber = 1,
                    title = "Input",
                    icon = Icons.Default.Edit,
                    isActive = currentStep.stepNumber >= 1,
                    isCurrent = currentStep == WorkflowStep.INPUT,
                    modifier = Modifier.weight(1f)
                )

                StepConnectorLine(isCompleted = currentStep.stepNumber > 1)

                WorkflowStepItem(
                    stepNumber = 2,
                    title = "Analysis",
                    icon = Icons.Default.AutoAwesome,
                    isActive = currentStep.stepNumber >= 2,
                    isCurrent = currentStep == WorkflowStep.AI_ANALYSIS,
                    modifier = Modifier.weight(1f)
                )

                StepConnectorLine(isCompleted = currentStep.stepNumber > 2)

                WorkflowStepItem(
                    stepNumber = 3,
                    title = "Optimize",
                    icon = Icons.Default.RocketLaunch,
                    isActive = currentStep.stepNumber >= 3,
                    isCurrent = currentStep == WorkflowStep.OPTIMIZATION,
                    modifier = Modifier.weight(1f)
                )

                StepConnectorLine(isCompleted = currentStep.stepNumber > 3)

                WorkflowStepItem(
                    stepNumber = 4,
                    title = "Result",
                    icon = Icons.Default.CheckCircle,
                    isActive = currentStep.stepNumber >= 4,
                    isCurrent = currentStep == WorkflowStep.COMPLETED,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WorkflowStepItem(
    stepNumber: Int,
    title: String,
    icon: ImageVector,
    isActive: Boolean,
    isCurrent: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isCurrent -> YoutubeRed
            isActive -> CtrGreen
            else -> SurfaceVariantDark
        },
        label = "bgColor"
    )

    val iconColor by animateColorAsState(
        targetValue = when {
            isActive || isCurrent -> Color.White
            else -> TextMutedDark
        },
        label = "iconColor"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(bgColor)
                .then(
                    if (isCurrent) Modifier.border(2.dp, AiGold, CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                color = if (isActive || isCurrent) TextPrimaryDark else TextMutedDark
            )
        )
    }
}

@Composable
private fun StepConnectorLine(isCompleted: Boolean) {
    Box(
        modifier = Modifier
            .width(16.dp)
            .height(2.dp)
            .background(if (isCompleted) CtrGreen else SurfaceHighlightDark)
    )
}
