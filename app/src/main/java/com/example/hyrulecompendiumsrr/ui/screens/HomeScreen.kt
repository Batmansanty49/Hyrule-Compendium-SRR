package com.example.hyrulecompendiumsrr.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.hyrulecompendiumsrr.R
import com.example.hyrulecompendiumsrr.data.model.CompendiumEntry
import com.example.hyrulecompendiumsrr.data.remote.UiState
import com.example.hyrulecompendiumsrr.ui.theme.*
import com.example.hyrulecompendiumsrr.viewmodel.CompendiumViewModel
import com.example.hyrulecompendiumsrr.viewmodel.QuizState
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import com.example.hyrulecompendiumsrr.viewmodel.MusicManager

data class CategoryBoxItem(
    val apiSlug: String,
    @StringRes val titleResId: Int,
    @StringRes val symbolResId: Int,
    val accentColor: Color
)

fun getCompendiumCategories(): List<CategoryBoxItem> = listOf(
    CategoryBoxItem("creatures", R.string.cat_creatures, R.string.symbol_creatures, HeroGreen),
    CategoryBoxItem("equipment", R.string.cat_equipment, R.string.symbol_equipment, MasterSwordBlue),
    CategoryBoxItem("materials", R.string.cat_materials, R.string.symbol_materials, HeroGreen),
    CategoryBoxItem("monsters", R.string.cat_monsters, R.string.symbol_monsters, HeartRubyRed),
    CategoryBoxItem("treasure", R.string.cat_treasure, R.string.symbol_treasure, TriforceGold)
)

@Composable
fun HyruleBackground(
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondo_zelda2),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .blur(8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ForestDarkBg.copy(alpha = 0.84f))
        )
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: CompendiumViewModel,
    onEntryClick: (CompendiumEntry) -> Unit,
    onShowMoreClick: () -> Unit
) {
    val allEntriesState by viewModel.allEntriesState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val filteredEntries by viewModel.filteredEntries.collectAsState()
    val randomCarousel by viewModel.randomCarousel.collectAsState()
    val quizState by viewModel.quizState.collectAsState()

    val categories = remember { getCompendiumCategories() }
    val hasActiveFilters = searchQuery.isNotBlank() || selectedCategory != null

    HyruleBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_zelda_sinfondo),
                                contentDescription = stringResource(R.string.app_logo_desc),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Text(
                                text = stringResource(R.string.app_name),
                                color = TriforceGold,
                                fontFamily = ZeldaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            )
                        }
                    },
                    actions = {
                        MusicToggleButton()
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when (val state = allEntriesState) {
                    is UiState.Loading -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = TriforceGold)
                            Text(
                                text = stringResource(R.string.loading_message),
                                color = MossMuted
                            )
                        }
                    }

                    is UiState.Error -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WifiOff,
                                contentDescription = null,
                                tint = HeartRubyRed,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = stringResource(state.messageResId),
                                color = ParchmentWhite,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { viewModel.loadAllCompendium() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TriforceGold,
                                    contentColor = ForestDarkBg
                                )
                            ) {
                                Text(
                                    text = stringResource(R.string.retry_button),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    is UiState.Success -> {
                        val previewList = filteredEntries.take(10)

                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .imePadding()
                        ) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = stringResource(R.string.home_featured_title),
                                            color = TriforceGold,
                                            fontFamily = ZeldaFontFamily,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(onClick = { viewModel.shuffleCarousel() }) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = stringResource(R.string.shuffle_content_desc),
                                                tint = MasterSwordBlue
                                            )
                                        }
                                    }

                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 20.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        items(randomCarousel, key = { "carousel_${it.id}" }) { entry ->
                                            RandomCarouselCard(
                                                entry = entry,
                                                onClick = { onEntryClick(entry) }
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                CompendiumSearchBar(
                                    query = searchQuery,
                                    onQueryChange = { viewModel.onSearchQueryChange(it) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp)
                                )
                            }

                            item {
                                CategoryFilterSection(
                                    categories = categories,
                                    selectedCategory = selectedCategory,
                                    hasActiveFilters = hasActiveFilters,
                                    onCategoryClick = { viewModel.onCategoryClick(it) },
                                    onClearFilters = { viewModel.clearFilters() }
                                )
                            }

                            item {
                                Text(
                                    text = stringResource(R.string.results_section_title, filteredEntries.size),
                                    color = MossMuted,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }

                            if (previewList.isEmpty()) {
                                item {
                                    Text(
                                        text = stringResource(R.string.no_results_found),
                                        color = MossMuted,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 24.dp, horizontal = 20.dp)
                                    )
                                }
                            } else {
                                items(previewList, key = { it.id }) { entry ->
                                    HomeEntryRow(
                                        entry = entry,
                                        onClick = { onEntryClick(entry) },
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                }

                                if (filteredEntries.size > 10) {
                                    item {
                                        OutlinedButton(
                                            onClick = onShowMoreClick,
                                            border = BorderStroke(1.dp, TriforceGold),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = TunicSurface.copy(alpha = 0.65f),
                                                contentColor = TriforceGold
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.view_all_button, filteredEntries.size),
                                                fontFamily = ZeldaFontFamily,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            quizState?.let { quiz ->
                                item {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    HyruleTriviaSection(
                                        quiz = quiz,
                                        onOptionSelected = { viewModel.submitQuizAnswer(it) },
                                        onNextClick = { viewModel.nextQuizRound() },
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompendiumSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = stringResource(R.string.search_placeholder),
                color = MossMuted
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = TriforceGold
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.clear_search_desc),
                        tint = HeartRubyRed
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = TriforceGold,
            unfocusedBorderColor = HeroGreen.copy(alpha = 0.5f),
            focusedContainerColor = TunicSurface.copy(alpha = 0.88f),
            unfocusedContainerColor = TunicSurface.copy(alpha = 0.78f),
            focusedTextColor = ParchmentWhite,
            unfocusedTextColor = ParchmentWhite
        ),
        modifier = modifier
    )
}

@Composable
fun CategoryFilterSection(
    categories: List<CategoryBoxItem>,
    selectedCategory: String?,
    hasActiveFilters: Boolean,
    onCategoryClick: (String) -> Unit,
    onClearFilters: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.categories_section_title),
                color = ParchmentWhite,
                fontFamily = ZeldaFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (hasActiveFilters) {
                TextButton(
                    onClick = onClearFilters,
                    colors = ButtonDefaults.textButtonColors(contentColor = HeartRubyRed)
                ) {
                    Icon(
                        imageVector = Icons.Default.ClearAll,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.clear_filters_button),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory == category.apiSlug
                CategoryFilterBox(
                    category = category,
                    isSelected = isSelected,
                    onClick = { onCategoryClick(category.apiSlug) }
                )
            }
        }
    }
}

@Composable
private fun RandomCarouselCard(
    entry: CompendiumEntry,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(155.dp)
            .height(175.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TunicSurface.copy(alpha = 0.88f)),
        border = BorderStroke(1.dp, TriforceGold.copy(alpha = 0.5f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = entry.image,
                contentDescription = entry.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ForestDarkBg.copy(alpha = 0.92f))
                        )
                    )
                    .padding(10.dp)
            ) {
                Text(
                    text = entry.name.formatTitle(),
                    color = ParchmentWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CategoryFilterBox(
    category: CategoryBoxItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(114.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) TunicSelected.copy(alpha = 0.92f) else TunicSurface.copy(alpha = 0.82f)
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) TriforceGold else category.accentColor.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(category.symbolResId),
                fontFamily = HylianSymbolsFontFamily,
                color = if (isSelected) TriforceGold else category.accentColor,
                fontSize = 30.sp,
                lineHeight = 32.sp
            )
            Text(
                text = stringResource(category.titleResId),
                color = if (isSelected) TriforceGold else ParchmentWhite,
                fontFamily = ZeldaFontFamily,
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun HomeEntryRow(
    entry: CompendiumEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = TunicSurface.copy(alpha = 0.85f)),
        border = BorderStroke(1.dp, HeroGreen.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = entry.image,
                contentDescription = entry.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ForestDarkBg)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.name.formatTitle(),
                    color = ParchmentWhite,
                    fontFamily = ZeldaFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = entry.category.formatTitle(),
                    color = MasterSwordBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TriforceGold
            )
        }
    }
}

@Composable
private fun HyruleTriviaSection(
    quiz: QuizState,
    onOptionSelected: (Int) -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val answered = quiz.selectedOptionId != null
    val isCorrect = quiz.selectedOptionId == quiz.targetEntry.id

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = TunicSurface.copy(alpha = 0.88f)),
        border = BorderStroke(1.5.dp, TriforceGold.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.quiz_section_title),
                    color = TriforceGold,
                    fontFamily = ZeldaFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = ForestDarkBg.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MasterSwordBlue)
                ) {
                    Text(
                        text = stringResource(R.string.quiz_streak_label, quiz.streak),
                        color = MasterSwordBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = stringResource(R.string.quiz_subtitle),
                color = MossMuted,
                fontSize = 14.sp
            )

            AsyncImage(
                model = quiz.targetEntry.image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(160.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ForestDarkBg)
            )

            quiz.options.forEach { option ->
                val btnColor = when {
                    !answered -> ForestDarkBg.copy(alpha = 0.85f)
                    option.id == quiz.targetEntry.id -> HeroGreen
                    option.id == quiz.selectedOptionId -> HeartRubyRed
                    else -> ForestDarkBg.copy(alpha = 0.5f)
                }
                val textColor = when {
                    answered && (option.id == quiz.targetEntry.id || option.id == quiz.selectedOptionId) -> ForestDarkBg
                    else -> ParchmentWhite
                }

                Button(
                    onClick = { onOptionSelected(option.id) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = btnColor,
                        contentColor = textColor
                    ),
                    border = BorderStroke(1.dp, HeroGreen.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = option.name.formatTitle(),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (answered) {
                Text(
                    text = if (isCorrect) {
                        stringResource(R.string.quiz_correct_msg)
                    } else {
                        stringResource(R.string.quiz_wrong_msg, quiz.targetEntry.name.formatTitle())
                    },
                    color = if (isCorrect) HeroGreen else HeartRubyRed,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onNextClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TriforceGold,
                        contentColor = ForestDarkBg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.quiz_next_button),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
fun String.formatTitle(): String =
    split(" ").joinToString(" ") { word ->
        word.replaceFirstChar { it.uppercase() }
    }
@Composable
fun MusicToggleButton() {
    val isMuted by MusicManager.isMuted.collectAsState()

    IconButton(onClick = { MusicManager.toggleMute() }) {
        Icon(
            imageVector = if (isMuted) {
                Icons.AutoMirrored.Filled.VolumeOff
            } else {
                Icons.AutoMirrored.Filled.VolumeUp
            },
            contentDescription = stringResource(
                if (isMuted) R.string.unmute_music_desc else R.string.mute_music_desc
            ),
            tint = if (isMuted) HeartRubyRed else TriforceGold
        )
    }
}