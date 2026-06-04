package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActivityLog
import com.example.data.ExoticPet
import java.text.SimpleDateFormat
import java.util.*

/**
 * A beautiful, highly professional growth chart plotted dynamically onto Jetpack Compose Canvas.
 */
@Composable
fun ExoticGrowthChart(
    weightLogs: List<ActivityLog>,
    modifier: Modifier = Modifier,
    unit: String = "g"
) {
    val sortedLogs = remember(weightLogs) {
        weightLogs.filter { it.type == "Weight" && it.auxiliaryValue != null }
            .sortedBy { it.timestamp }
    }

    if (sortedLogs.size < 2) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                Icon(
                    imageVector = Icons.Default.Timeline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Insufficient Data for Growth Chart",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Log at least 2 weight check-ins to view growth progression curve.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
        return
    }

    // Mathematical values for scaling
    val weights = sortedLogs.map { it.auxiliaryValue!! }
    val minWeight = weights.minOrNull() ?: 10.0
    val maxWeight = weights.maxOrNull() ?: 100.0
    val weightRange = if (maxWeight == minWeight) 10.0 else (maxWeight - minWeight)

    val dateFormat = remember { SimpleDateFormat("MM/dd", Locale.getDefault()) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Weight Progression History",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(16.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // Leave safe margins along the edges
                val marginX = 80f
                val marginY = 40f
                val chartWidth = canvasWidth - (2 * marginX)
                val chartHeight = canvasHeight - (2 * marginY)

                val primaryColor = Color(0xFF00E676)
                val accentColor = Color(0xFFFFA000)

                // 1. Draw horizontal grid lines (Y-axis grid values)
                val ySteps = 3
                for (i in 0..ySteps) {
                    val ratio = i.toFloat() / ySteps
                    val y = marginY + chartHeight * (1 - ratio)
                    val value = minWeight + (weightRange * ratio)

                    // Gridline
                    drawLine(
                        color = Color.Gray.copy(alpha = 0.15f),
                        start = Offset(marginX, y),
                        end = Offset(canvasWidth - marginX, y),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )

                    // Y labels
                    drawContext.canvas.nativeCanvas.drawText(
                        String.format("%.1f%s", value, unit),
                        20f,
                        y + 10f,
                        android.graphics.Paint().apply {
                            color = AndroidColor.GRAY
                            textSize = 24f
                            textAlign = android.graphics.Paint.Align.LEFT
                        }
                    )
                }

                // Compile data points
                val stepX = chartWidth / (sortedLogs.size - 1)
                val points = sortedLogs.mapIndexed { index, log ->
                    val x = marginX + (index * stepX)
                    val weightRatio = (log.auxiliaryValue!! - minWeight) / weightRange
                    val y = marginY + chartHeight * (1 - weightRatio).toFloat()
                    Offset(x, y)
                }

                // 2. Draw brush gradient underneath the curve line
                val fillPath = Path().apply {
                    moveTo(points.first().x, marginY + chartHeight)
                    for (p in points) {
                        lineTo(p.x, p.y)
                    }
                    lineTo(points.last().x, marginY + chartHeight)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.35f), Color.Transparent)
                    )
                )

                // 3. Draw smooth curve line connecting points
                val strokePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val curr = points[i]
                        cubicTo(
                            (prev.x + curr.x) / 2, prev.y,
                            (prev.x + curr.x) / 2, curr.y,
                            curr.x, curr.y
                        )
                    }
                }

                drawPath(
                    path = strokePath,
                    color = primaryColor,
                    style = Stroke(width = 6f, pathEffect = null)
                )

                // 4. Highlight points and draw date labels
                points.forEachIndexed { index, p ->
                    // Outer accent ring
                    drawCircle(
                        color = accentColor,
                        radius = 10f,
                        center = p
                    )
                    // Inner white dot
                    drawCircle(
                        color = Color.White,
                        radius = 5f,
                        center = p
                    )

                    // Draw X date labels at bottom
                    val log = sortedLogs[index]
                    val dateStr = dateFormat.format(Date(log.timestamp))
                    drawContext.canvas.nativeCanvas.drawText(
                        dateStr,
                        p.x,
                        canvasHeight - 5f,
                        android.graphics.Paint().apply {
                            color = AndroidColor.LTGRAY
                            textSize = 24f
                            textAlign = android.graphics.Paint.Align.CENTER
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                        }
                    )
                }
            }
        }
    }
}

/**
 * Printable Enclosure Label with custom-rendered veterinary/husbandry info,
 * Care conditions, QR code replication, and download triggers.
 */
@Composable
fun EnclosureLabelComponent(
    pet: ExoticPet,
    onSimulateScan: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                2.dp,
                Brush.linearGradient(
                    colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
                ),
                RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)) // Authentic premium white paper label style
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Label Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SNEKUP BIOMETRICS CORP",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = Color.DarkGray
                    )
                    Text(
                        text = "SPECIES SPECIMENS ID: #${pet.id + 1040}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = Color.Gray
                    )
                }
                Box(
                    modifier = Modifier
                        .background(Color.Black, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "ACTIVE PROFILE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 1.5.dp,
                color = Color.DarkGray
            )

            // Dynamic Pet Info Grid
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PET NAME",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.Gray
                    )
                    Text(
                        text = pet.name.uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "SPECIES / VARIATION",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.Gray
                    )
                    Text(
                        text = pet.species,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column {
                            Text(
                                text = "GENDER",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                            Text(
                                text = pet.gender,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.DarkGray
                            )
                        }
                        Column {
                            Text(
                                text = "WEIGHT",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                            Text(
                                text = "${pet.weightGrams}g",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.DarkGray
                            )
                        }
                    }
                }

                // QR Replication Code Widget Block
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .background(Color.White)
                        .padding(start = 16.dp)
                ) {
                    // We render a beautiful, complex vector-mapped grid representing an authentic QR code!
                    Canvas(
                        modifier = Modifier
                            .size(100.dp)
                            .border(1.dp, Color.Black)
                            .padding(6.dp)
                    ) {
                        val size = size.width
                        val cells = 9
                        val cellSize = size / cells

                        // Render QR corner locator boxes
                        drawRect(Color.Black, Offset(0f, 0f), Size(cellSize * 3, cellSize * 3))
                        drawRect(Color.White, Offset(cellSize, cellSize), Size(cellSize, cellSize))

                        drawRect(Color.Black, Offset(cellSize * 6, 0f), Size(cellSize * 3, cellSize * 3))
                        drawRect(Color.White, Offset(cellSize * 7, cellSize), Size(cellSize, cellSize))

                        drawRect(Color.Black, Offset(0f, cellSize * 6), Size(cellSize * 3, cellSize * 3))
                        drawRect(Color.White, Offset(cellSize, cellSize * 7), Size(cellSize, cellSize))

                        // Random robust data cells to resemble real QR
                        val seed = pet.name.hashCode()
                        val rand = Random(seed.toLong())

                        for (r in 0 until cells) {
                            for (c in 0 until cells) {
                                // Keep corner areas free
                                val inTopLeft = r < 3 && c < 3
                                val inTopRight = r < 3 && c >= 6
                                val inBottomLeft = r >= 6 && c < 3
                                if (!inTopLeft && !inTopRight && !inBottomLeft) {
                                    if (rand.nextBoolean()) {
                                        drawRect(
                                            color = Color.Black,
                                            topLeft = Offset(c * cellSize, r * cellSize),
                                            size = Size(cellSize, cellSize)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "QUICK SCAN TAB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.sp
                        ),
                        color = Color.Black
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 1.dp,
                color = Color.LightGray
            )

            // Bio Care Alerts Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Thermostat,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (pet.species.contains("python", ignoreCase = true)) "HOT: 90°F" else "HOT: 88°F",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = Color(0xFF2E7D32)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .background(Color(0xFFE3F2FD), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = Color(0xFF1565C0),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (pet.species.contains("gecko", ignoreCase = true)) "HUM: 65%" else "HUM: 60%",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = Color(0xFF1565C0)
                        )
                    }
                }

                Button(
                    onClick = onSimulateScan,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Quick Log Scan",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
