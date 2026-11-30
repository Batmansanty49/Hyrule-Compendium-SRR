package com.example.hyrulecompendiumsrr.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.hyrulecompendiumsrr.R
import com.example.hyrulecompendiumsrr.ui.theme.*
import com.example.hyrulecompendiumsrr.viewmodel.CompendiumViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryDetailScreen(
    viewModel: CompendiumViewModel,
    onBackClick: () -> Unit
) {
    val entry by viewModel.selectedEntry.collectAsState()
    val bullet = stringResource(R.string.location_bullet)

    HyruleBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = entry?.name?.formatTitle() ?: "",
                            color = TriforceGold,
                            fontFamily = ZeldaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        MusicToggleButton()
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back_content_desc),
                                tint = TriforceGold
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { paddingValues ->
            entry?.let { item ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, TriforceGold.copy(alpha = 0.5f)),
                        colors = CardDefaults.cardColors(containerColor = TunicSurface.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    ) {
                        AsyncImage(
                            model = item.image,
                            contentDescription = item.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(18.dp))
                                .background(ForestDarkBg)
                        )
                    }

                    Text(
                        text = item.name.formatTitle(),
                        color = TriforceGold,
                        fontFamily = ZeldaFontFamily,
                        fontSize = 30.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold
                    )

                    DetailInfoCard(
                        label = stringResource(R.string.detail_category_label),
                        content = item.category.formatTitle(),
                        accentColor = HeroGreen
                    )

                    DetailInfoCard(
                        label = stringResource(R.string.detail_description_label),
                        content = item.description,
                        accentColor = TriforceGold
                    )

                    val locationsText = if (item.commonLocations.isNullOrEmpty()) {
                        stringResource(R.string.detail_no_locations)
                    } else {
                        item.commonLocations.joinToString("\n") { "$bullet $it" }
                    }

                    DetailInfoCard(
                        label = stringResource(R.string.detail_locations_label),
                        content = locationsText,
                        accentColor = MasterSwordBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailInfoCard(
    label: String,
    content: String,
    accentColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = TunicSurface.copy(alpha = 0.85f)),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = label.uppercase(),
                color = accentColor,
                fontFamily = ZeldaFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = content,
                color = ParchmentWhite,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
        }
    }
}