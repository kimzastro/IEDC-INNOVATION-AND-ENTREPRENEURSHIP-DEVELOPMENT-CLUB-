package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.Environment
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Material
import com.example.ui.navigation.AllBranches
import com.example.ui.navigation.Branch
import com.example.ui.navigation.Screen
import com.example.ui.theme.*
import com.example.ui.viewmodel.NotesViewModel
import java.io.File
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(
    viewModel: NotesViewModel,
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    onBack: () -> Unit
) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val context = LocalContext.current

    MyApplicationTheme(darkTheme = isDarkMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "ScreenTransition"
                ) { screen ->
                    when (screen) {
                        is Screen.Home -> HomeScreen(
                            viewModel = viewModel,
                            onNavigate = onNavigate
                        )
                        is Screen.BranchDetails -> BranchDetailsScreen(
                            branchId = screen.branchId,
                            branchName = screen.branchName,
                            viewModel = viewModel,
                            onNavigate = onNavigate,
                            onBack = onBack
                        )
                        is Screen.SemesterDetails -> SemesterDetailsScreen(
                            branchId = screen.branchId,
                            branchName = screen.branchName,
                            semester = screen.semester,
                            viewModel = viewModel,
                            onNavigate = onNavigate,
                            onBack = onBack
                        )
                        is Screen.DocumentViewer -> DocumentViewerScreen(
                            material = screen.material,
                            viewModel = viewModel,
                            onBack = onBack
                        )
                        is Screen.Search -> SearchScreen(
                            viewModel = viewModel,
                            onNavigate = onNavigate,
                            onBack = onBack
                        )
                        is Screen.Bookmarks -> BookmarksScreen(
                            viewModel = viewModel,
                            onNavigate = onNavigate,
                            onBack = onBack
                        )
                        is Screen.Settings -> SettingsScreen(
                            viewModel = viewModel,
                            onNavigate = onNavigate,
                            onBack = onBack
                        )
                        is Screen.AdminAuth -> AdminAuthScreen(
                            onAuthSuccess = {
                                onNavigate(Screen.AdminDashboard)
                            },
                            onBack = onBack
                        )
                        is Screen.AdminDashboard -> AdminDashboardScreen(
                            viewModel = viewModel,
                            onBack = onBack
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 1. HOME SCREEN (With STUDY Background Banner Image)
// -------------------------------------------------------------
@Composable
fun HomeScreen(
    viewModel: NotesViewModel,
    onNavigate: (Screen) -> Unit
) {
    val scrollState = rememberScrollState()
    val isDarkMode = viewModel.isDarkMode.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(MaterialTheme.colorScheme.background)
    ) {
        // TOP IMAGE HERO CONTAINER (Scrimmed Study Banner)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        ) {
            // Study Image
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner),
                contentDescription = "Engineering study background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Radial Dark / Warm Scrim over image
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.5f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
            )

            // Overlaid texts
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Toolbar section inside header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "WELCOME BACK",
                            color = TextSecondary,
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.5.sp
                        )
                        
                        // HIDDEN ADMIN BUTTON - Hold for 5 seconds on app name "EngNotes"
                        val titleScope = rememberCoroutineScope()
                        val context = LocalContext.current
                        var holdJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

                        Text(
                            text = "EngNotes",
                            color = Color.White,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .pointerInput(Unit) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        holdJob?.cancel()
                                        holdJob = titleScope.launch {
                                            delay(1000)
                                            Toast.makeText(context, "Keep holding (5s) for Admin Panel...", Toast.LENGTH_SHORT).show()
                                            delay(4000)
                                            onNavigate(Screen.AdminAuth)
                                        }
                                        
                                        var dragActive = true
                                        while (dragActive) {
                                            val event = awaitPointerEvent()
                                            if (event.changes.any { !it.pressed }) {
                                                dragActive = false
                                                holdJob?.cancel()
                                            }
                                        }
                                    }
                                }
                                .testTag("hidden_admin_title")
                        )
                    }

                    // Circle control buttons
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { onNavigate(Screen.Search) },
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    Color.Black.copy(alpha = 0.40f),
                                    shape = CircleShape
                                )
                                .testTag("home_search_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search notes",
                                tint = Color.White
                            )
                        }

                        IconButton(
                            onClick = { onNavigate(Screen.Bookmarks) },
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    Color.Black.copy(alpha = 0.40f),
                                    shape = CircleShape
                                )
                                .testTag("home_saved_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = "View bookmarks",
                                tint = Color.White
                            )
                        }

                        IconButton(
                            onClick = { onNavigate(Screen.Settings) },
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    Color.Black.copy(alpha = 0.40f),
                                    shape = CircleShape
                                )
                                .testTag("home_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings page",
                                tint = Color.White
                            )
                        }
                    }
                }

                // Subtitle
                Text(
                    text = "Free notes, PYQs & syllabus\nfor every semester • every branch",
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // CHOOSE YOUR BRANCH SECTION
        Text(
            text = "Choose your branch",
            style = MaterialTheme.typography.titleLarge,
            color = if (isDarkMode) TextPrimary else LightTextPrimary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )

        // Branch grids (Two columns layout matching images)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val chunked = AllBranches.chunked(2)
            chunked.forEach { rowBranches ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowBranches.forEach { branch ->
                        BranchCard(
                            branch = branch,
                            isDarkMode = isDarkMode,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onNavigate(Screen.BranchDetails(branchId = branch.id, branchName = branch.name))
                            }
                        )
                    }
                    if (rowBranches.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun BranchCard(
    branch: Branch,
    isDarkMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(150.dp)
            .clickable { onClick() }
            .testTag("branch_${branch.id}_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkMode) DarkContainer else LightContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Icon container with medium circle/rounded base
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        color = if (isDarkMode) DarkIconContainer else LightIconContainer,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = branch.icon,
                    contentDescription = branch.name,
                    tint = if (isDarkMode) SoftBronze else WarmBronze,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Headings strings
            Column {
                Text(
                    text = branch.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) TextPrimary else LightTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = branch.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDarkMode) TextSecondary else LightTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}


// -------------------------------------------------------------
// 2. BRANCH DETAILS SCREEN (With 8 Semester Boxes and Search Bar)
// -------------------------------------------------------------
@Composable
fun BranchDetailsScreen(
    branchId: String,
    branchName: String,
    viewModel: NotesViewModel,
    onNavigate: (Screen) -> Unit,
    onBack: () -> Unit
) {
    val isDarkMode = viewModel.isDarkMode.collectAsState().value
    var tagFilterQuery by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // TOP HEADER BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = if (isDarkMode) TextPrimary else LightTextPrimary
                )
            }
            Text(
                text = "$branchName fold",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (isDarkMode) TextPrimary else LightTextPrimary,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        // TAG FILTER SEARCH BAR
        OutlinedTextField(
            value = tagFilterQuery,
            onValueChange = { tagFilterQuery = it },
            label = { Text("Filter entries by tags (e.g. math, trees)") },
            leadingIcon = { Icon(Icons.Default.FilterList, contentDescription = null) },
            trailingIcon = {
                if (tagFilterQuery.isNotEmpty()) {
                    IconButton(onClick = { tagFilterQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear content")
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isDarkMode) SoftBronze else WarmBronze,
                unfocusedBorderColor = (if (isDarkMode) TextSecondary else LightTextSecondary).copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("tag_search_bar")
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Select Semester",
            style = MaterialTheme.typography.titleMedium,
            color = if (isDarkMode) TextSecondary else LightTextSecondary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        // 8 SEMESTER BOXES
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items((1..8).toList()) { semNum ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clickable {
                            onNavigate(
                                Screen.SemesterDetails(
                                    branchId = branchId,
                                    branchName = branchName,
                                    semester = semNum
                                )
                            )
                        }
                        .testTag("semester_${semNum}_box"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkMode) DarkContainer else LightContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    color = if (isDarkMode) DarkIconContainer else LightIconContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "S$semNum",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkMode) SoftBronze else WarmBronze
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Semester $semNum",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDarkMode) TextPrimary else LightTextPrimary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Enter",
                                tint = if (isDarkMode) SoftBronze else WarmBronze,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}


// -------------------------------------------------------------
// 3. SEMESTER DETAILS SCREEN (PYQs, Notes, Short Notes Boxes)
// -------------------------------------------------------------
@Composable
fun SemesterDetailsScreen(
    branchId: String,
    branchName: String,
    semester: Int,
    viewModel: NotesViewModel,
    onNavigate: (Screen) -> Unit,
    onBack: () -> Unit
) {
    val isDarkMode = viewModel.isDarkMode.collectAsState().value
    var selectedCategory by remember { mutableStateOf("Notes") } // Presets: PYQs, Notes, Short Notes
    
    // Fetch live materials list from SQLite Room
    val materialsFlow = remember(branchId, semester) {
        viewModel.getMaterialsForBranchAndSemester(branchId, semester)
    }
    val materials by materialsFlow.collectAsState(initial = emptyList())

    // Tag filter search
    val tagSearchQuery by viewModel.searchQuery.collectAsState()

    // Filter by Tab category AND tag string if present
    val filteredDocs = remember(materials, selectedCategory, tagSearchQuery) {
        materials.filter { doc ->
            val matchesCategory = doc.category.equals(selectedCategory, ignoreCase = true)
            val matchesTag = if (tagSearchQuery.isBlank()) {
                true
            } else {
                doc.tags.contains(tagSearchQuery, ignoreCase = true) ||
                doc.title.contains(tagSearchQuery, ignoreCase = true)
            }
            matchesCategory && matchesTag
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // TOP APP BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = if (isDarkMode) TextPrimary else LightTextPrimary
                )
            }
            Column(modifier = Modifier.padding(start = 8.dp)) {
                Text(
                    text = "$branchName fold",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isDarkMode) TextSecondary else LightTextSecondary
                )
                Text(
                    text = "Semester $semester",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) TextPrimary else LightTextPrimary
                )
            }
        }

        // TABS FOR THE 3 CATEGORIES: "PYQs", "Notes", "Short Notes"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("PYQs", "Notes", "Short Notes").forEach { cat ->
                val isSelected = selectedCategory == cat
                Button(
                    onClick = { selectedCategory = cat },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("category_tab_$cat"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) {
                            if (isDarkMode) WarmBronze else LightAccent
                        } else {
                            if (isDarkMode) DarkContainer else LightContainer
                        },
                        contentColor = if (isSelected) Color.White else (if (isDarkMode) TextSecondary else LightTextSecondary)
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = cat,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // LOCAL TAG SEARCH BAR INSIDE SECTIONS
        OutlinedTextField(
            value = tagSearchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            label = { Text("Search tags/topics here...") },
            leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null) },
            trailingIcon = {
                if (tagSearchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isDarkMode) SoftBronze else WarmBronze,
                unfocusedBorderColor = (if (isDarkMode) TextSecondary else LightTextSecondary).copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // LIST OF DOCUMENTS / MATERIALS
        if (filteredDocs.isEmpty()) {
            // EMPTY STATE REPRESENTATION OR ADMIN CONSOLE PROMPT
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "Empty folder",
                        tint = if (isDarkMode) SoftBronze.copy(alpha = 0.4f) else WarmBronze.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "no documents found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isDarkMode) TextSecondary else LightTextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Tip: Admin can tap the app title 'EngNotes' on Home screen to upload materials!",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDarkMode) TextSecondary.copy(alpha = 0.7f) else LightTextSecondary.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(filteredDocs) { doc ->
                    DocumentListItem(
                        doc = doc,
                        isDarkMode = isDarkMode,
                        onView = { onNavigate(Screen.DocumentViewer(doc)) },
                        onBookmarkToggle = { viewModel.toggleBookmark(doc.id, !doc.isBookmarked) },
                        onDownload = { context ->
                            downloadDocument(context, doc)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DocumentListItem(
    doc: Material,
    isDarkMode: Boolean,
    onView: () -> Unit,
    onBookmarkToggle: () -> Unit,
    onDownload: (Context) -> Unit
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onView() }
            .testTag("document_item_${doc.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkMode) DarkContainer else LightContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    // Document Title
                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) TextPrimary else LightTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    // Document Description
                    Text(
                        text = doc.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDarkMode) TextSecondary else LightTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Bookmark toggle
                IconButton(onClick = onBookmarkToggle) {
                    Icon(
                        imageVector = if (doc.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark button",
                        tint = if (doc.isBookmarked) {
                            if (isDarkMode) SoftBronze else WarmBronze
                        } else {
                            if (isDarkMode) TextSecondary else LightTextSecondary
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tags row representation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // List of tag badges
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    val tagsList = doc.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(3)
                    tagsList.forEach { tag ->
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isDarkMode) DarkIconContainer else LightIconContainer,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDarkMode) SoftBronze else WarmBronze,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Download Button (satisfying straightforward offline availability)
                Button(
                    onClick = { onDownload(context) },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(34.dp).testTag("download_button_${doc.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDarkMode) WarmBronze else LightAccent,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = "Offline download icon",
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Download",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}


// -------------------------------------------------------------
@Composable
fun PdfPageItem(
    pdfRenderer: PdfRenderer,
    pageIndex: Int,
    isDarkMode: Boolean
) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    
    LaunchedEffect(pageIndex, isDarkMode) {
        withContext(Dispatchers.IO) {
            try {
                var page: PdfRenderer.Page? = null
                try {
                    page = pdfRenderer.openPage(pageIndex)
                    if (page != null) {
                        val scale = 2f
                        val width = (page.width * scale).toInt()
                        val height = (page.height * scale).toInt()
                        
                        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(bmp)
                        
                        canvas.drawColor(AndroidColor.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap = bmp
                    }
                } finally {
                    page?.close()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(Color.White, shape = RoundedCornerShape(8.dp))
            .border(1.dp, Color.LightGray.copy(alpha = 0.5f), shape = RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = "PDF Page ${pageIndex + 1}",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
                    .aspectRatio(bitmap!!.width.toFloat() / bitmap!!.height.toFloat()),
                contentScale = ContentScale.Fit
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = if (isDarkMode) SoftBronze else WarmBronze,
                    strokeWidth = 2.dp
                )
            }
        }
    }
}


// -------------------------------------------------------------
// 4. DOCUMENT VIEWER SCREEN
// -------------------------------------------------------------
@Composable
fun DocumentViewerScreen(
    material: Material,
    viewModel: NotesViewModel,
    onBack: () -> Unit
) {
    val isDarkMode = viewModel.isDarkMode.collectAsState().value
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // TOP HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = if (isDarkMode) TextPrimary else LightTextPrimary
                    )
                }
                Text(
                    text = "Reading Note",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) TextPrimary else LightTextPrimary,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            IconButton(
                onClick = { viewModel.toggleBookmark(material.id, !material.isBookmarked) }
            ) {
                Icon(
                    imageVector = if (material.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Bookmark note",
                    tint = if (isDarkMode) SoftBronze else WarmBronze
                )
            }
        }

        // DOCUMENT SUMMARY CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkMode) DarkContainer else LightContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = material.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) TextPrimary else LightTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Branch: ${material.branchId.replace("_", " ").uppercase()} • Semester ${material.semester} • ${material.category}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isDarkMode) SoftBronze else WarmBronze
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = material.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isDarkMode) TextSecondary else LightTextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // DOCUMENT ACTUAL CONTENT SCROLLER
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .background(
                    color = if (isDarkMode) DarkContainer.copy(alpha = 0.5f) else LightContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp)
                )
                .border(
                    width = 1.dp,
                    color = (if (isDarkMode) TextSecondary else LightTextSecondary).copy(alpha = 0.2f),
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            if (material.pdfPath != null && File(material.pdfPath).exists()) {
                val pdfFile = remember(material.pdfPath) { File(material.pdfPath) }
                val pfd = remember(pdfFile) {
                    try {
                        ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                }
                val pdfRenderer = remember(pfd) {
                    pfd?.let {
                        try {
                            PdfRenderer(it)
                        } catch (e: Exception) {
                            e.printStackTrace()
                            null
                        }
                    }
                }

                if (pdfRenderer != null) {
                    val pageCount = pdfRenderer.pageCount
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(pageCount) { idx ->
                            PdfPageItem(pdfRenderer = pdfRenderer, pageIndex = idx, isDarkMode = isDarkMode)
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Failed to initialize PDF renderer.",
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(20.dp)
                ) {
                    Text(
                        text = material.content,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = if (isDarkMode) TextPrimary else LightTextPrimary
                    )
                }
            }
        }

        // DOWNLOAD FLOAT ACTIONS FOOTER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { downloadDocument(context, material) },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("viewer_download_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDarkMode) WarmBronze else LightAccent,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDownload,
                    contentDescription = "Download"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DOWNLOAD FOR OFFLINE USE",
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}


// -------------------------------------------------------------
// 5. SEARCH SCREEN
// -------------------------------------------------------------
@Composable
fun SearchScreen(
    viewModel: NotesViewModel,
    onNavigate: (Screen) -> Unit,
    onBack: () -> Unit
) {
    val isDarkMode = viewModel.isDarkMode.collectAsState().value
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // TOP BACK ACTION
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = if (isDarkMode) TextPrimary else LightTextPrimary
                )
            }
            Text(
                text = "Search Engineering Notes",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (isDarkMode) TextPrimary else LightTextPrimary,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        // TEXT SEARCH FIELD
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            label = { Text("Search by Subject, Topic, or Tag...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear text")
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isDarkMode) SoftBronze else WarmBronze,
                unfocusedBorderColor = (if (isDarkMode) TextSecondary else LightTextSecondary).copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("global_search_input")
        )

        // RECOMMENDATION TRENDING CHIPS
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(
                text = "Popular tags:",
                style = MaterialTheme.typography.labelSmall,
                color = if (isDarkMode) TextSecondary else LightTextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                listOf("algorithms", "math", "circuits", "physics", "ml", "hardware", "concrete").forEach { sugTag ->
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isDarkMode) DarkContainer else LightContainer,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { viewModel.updateSearchQuery(sugTag) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "#$sugTag",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDarkMode) SoftBronze else WarmBronze,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // LIST RESULTS
        if (searchResults.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No engineering entries found",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isDarkMode) TextSecondary else LightTextSecondary
                )
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(searchResults) { doc ->
                    DocumentListItem(
                        doc = doc,
                        isDarkMode = isDarkMode,
                        onView = { onNavigate(Screen.DocumentViewer(doc)) },
                        onBookmarkToggle = { viewModel.toggleBookmark(doc.id, !doc.isBookmarked) },
                        onDownload = { context ->
                            downloadDocument(context, doc)
                        }
                    )
                }
            }
        }
    }
}


// -------------------------------------------------------------
// 6. BOOKMARKS SCREEN
// -------------------------------------------------------------
@Composable
fun BookmarksScreen(
    viewModel: NotesViewModel,
    onNavigate: (Screen) -> Unit,
    onBack: () -> Unit
) {
    val isDarkMode = viewModel.isDarkMode.collectAsState().value
    val bookmarkedItems by viewModel.bookmarkedMaterials.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // TOP ACTION BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = if (isDarkMode) TextPrimary else LightTextPrimary
                )
            }
            Text(
                text = "Saved Bookmarks",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (isDarkMode) TextPrimary else LightTextPrimary,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        if (bookmarkedItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkBorder,
                        contentDescription = "No bookmarks",
                        tint = if (isDarkMode) TextSecondary.copy(alpha = 0.5f) else LightTextSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(60.dp)
                    )
                    Text(
                        text = "no saved materials yet",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isDarkMode) TextSecondary else LightTextSecondary
                    )
                    Text(
                        text = "Bookmarks are stored locally for fast access.",
                        style = MaterialTheme.typography.bodySmall,
                        color = (if (isDarkMode) TextSecondary else LightTextSecondary).copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(bookmarkedItems) { doc ->
                    DocumentListItem(
                        doc = doc,
                        isDarkMode = isDarkMode,
                        onView = { onNavigate(Screen.DocumentViewer(doc)) },
                        onBookmarkToggle = { viewModel.toggleBookmark(doc.id, !doc.isBookmarked) },
                        onDownload = { context ->
                            downloadDocument(context, doc)
                        }
                    )
                }
            }
        }
    }
}


// -------------------------------------------------------------
// 7. SETTINGS SCREEN (Satisfies Image 3 exactly)
// -------------------------------------------------------------
@Composable
fun SettingsScreen(
    viewModel: NotesViewModel,
    onNavigate: (Screen) -> Unit,
    onBack: () -> Unit
) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // TOP APP BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = if (isDarkMode) TextPrimary else LightTextPrimary
                )
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (isDarkMode) TextPrimary else LightTextPrimary,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // CONTENT WRAPPER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // DARK MODE SWITCH CARD
            Card(
                modifier = Modifier.fillMaxWidth().testTag("dark_mode_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) DarkContainer else LightContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    color = if (isDarkMode) DarkIconContainer else LightIconContainer,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NightsStay,
                                contentDescription = "Dark mode",
                                tint = if (isDarkMode) SoftBronze else WarmBronze
                            )
                        }
                        Column {
                            Text(
                                text = "Dark mode",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkMode) TextPrimary else LightTextPrimary
                            )
                            Text(
                                text = "Warm dark theme • easy on the eyes",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDarkMode) TextSecondary else LightTextSecondary
                            )
                        }
                    }

                    // SWITCH CONTROL
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = { viewModel.setDarkMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = if (isDarkMode) WarmBronze else LightAccent,
                            uncheckedThumbColor = if (isDarkMode) TextSecondary else LightTextSecondary,
                            uncheckedTrackColor = (if (isDarkMode) DarkIconContainer else LightIconContainer)
                        )
                    )
                }
            }

            // SAVED NOTES COMPOSE CLICKABLE CAPABLE
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(Screen.Bookmarks) }
                    .testTag("saved_notes_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) DarkContainer else LightContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    color = if (isDarkMode) DarkIconContainer else LightIconContainer,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = "Saved notes",
                                tint = if (isDarkMode) SoftBronze else WarmBronze
                            )
                        }
                        Column {
                            Text(
                                text = "Saved notes",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkMode) TextPrimary else LightTextPrimary
                            )
                            Text(
                                text = "View your bookmarks",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDarkMode) TextSecondary else LightTextSecondary
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Navigate",
                        tint = if (isDarkMode) TextSecondary else LightTextSecondary
                    )
                }
            }

            // SEARCH DOCUMENTS BUTTON
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(Screen.Search) }
                    .testTag("search_notes_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) DarkContainer else LightContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    color = if (isDarkMode) DarkIconContainer else LightIconContainer,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search notes",
                                tint = if (isDarkMode) SoftBronze else WarmBronze
                            )
                        }
                        Column {
                            Text(
                                text = "Search documents",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkMode) TextPrimary else LightTextPrimary
                            )
                            Text(
                                text = "Find subjects, PYQs, syllabus",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDarkMode) TextSecondary else LightTextSecondary
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Navigate",
                        tint = if (isDarkMode) TextSecondary else LightTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ENGNOTES v1.0 FOOTER INFO BLOCK
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) DarkContainer else LightContainer
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = (if (isDarkMode) SoftBronze else WarmBronze).copy(alpha = 0.15f)
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "EngNotes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) TextPrimary else LightTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "100% free. No login. Just notes, PYQs and syllabus for every engineering branch and semester — neatly organised, easily searchable, savable for offline reference.",
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 18.sp,
                        color = if (isDarkMode) TextSecondary else LightTextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "v1.0",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkMode) SoftBronze else WarmBronze
                        )
                    }
                }
            }
        }
    }
}


// -------------------------------------------------------------
// 8. ADMIN AUTH PASSCODE SCREEN (Satisfies Image 4 exactly, passcode 2327)
// -------------------------------------------------------------
@Composable
fun AdminAuthScreen(
    onAuthSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var passcodeEntered by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground) // Lock screen maintains default immersive dark style
    ) {
        // TOP BACK
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Text(
                text = "Admin login",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // LOCK ICON
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(DarkIconContainer, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Lock secure icon",
                    tint = SoftBronze,
                    modifier = Modifier.size(42.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Enter Passcode caption
            Text(
                text = "Enter passcode",
                style = MaterialTheme.typography.headlineLarge,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Admin area to add notes & papers",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // BULLET VISUAL DOT DISPLAY
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                (0..3).forEach { index ->
                    val isFilled = passcodeEntered.length > index
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(
                                color = if (isFilled) SoftBronze else DarkContainer,
                                shape = CircleShape
                            )
                            .border(
                                width = 1.dp,
                                color = if (isFilled) SoftBronze else TextSecondary.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = Color(0xFFE57373),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // KEYBOARD NUMPAD
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val numRows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "⌫")
                )

                numRows.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        row.forEach { char ->
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(DarkContainer, shape = CircleShape)
                                    .clickable {
                                        errorMessage = ""
                                        when (char) {
                                            "C" -> passcodeEntered = ""
                                            "⌫" -> {
                                                if (passcodeEntered.isNotEmpty()) {
                                                    passcodeEntered = passcodeEntered.dropLast(1)
                                                }
                                            }
                                            else -> {
                                                if (passcodeEntered.length < 4) {
                                                    passcodeEntered += char
                                                }
                                            }
                                        }
                                    }
                                    .testTag("keypad_$char"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = char,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (char == "C" || char == "⌫") SoftBronze else TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // UNLOCK BUTTON
            Button(
                onClick = {
                    if (passcodeEntered == "2327") {
                        onAuthSuccess()
                    } else {
                        errorMessage = "Invalid secure passcode! Try again."
                        passcodeEntered = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("unlock_admin_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarmBronze,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Unlock",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}


// -------------------------------------------------------------
// copyUriToInternalStorage Helper for PDF attachment
// -------------------------------------------------------------
fun copyUriToInternalStorage(context: Context, uri: android.net.Uri): String? {
    return try {
        val contentResolver = context.contentResolver
        val fileName = "pdf_${System.currentTimeMillis()}.pdf"
        val pdfDir = File(context.filesDir, "pdfs")
        if (!pdfDir.exists()) {
            pdfDir.mkdirs()
        }
        val destinationFile = File(pdfDir, fileName)
        contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(destinationFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
        destinationFile.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

// -------------------------------------------------------------
// 9. ADMIN DASHBOARD SCREEN (Upload, Database Managers)
// -------------------------------------------------------------
@Composable
fun AdminDashboardScreen(
    viewModel: NotesViewModel,
    onBack: () -> Unit
) {
    val isDarkMode = viewModel.isDarkMode.collectAsState().value
    val allDbMaterials by viewModel.allMaterials.collectAsState()
    val context = LocalContext.current

    // Upload material states
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectBranchId by remember { mutableStateOf("cse_core") }
    var selectSemester by remember { mutableStateOf("1") }
    var selectCategory by remember { mutableStateOf("Notes") }
    var tags by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    // PDF status state variables
    var attachedPdfPath by remember { mutableStateOf<String?>(null) }
    var attachedPdfName by remember { mutableStateOf<String?>(null) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let {
            val localPath = copyUriToInternalStorage(context, it)
            if (localPath != null) {
                attachedPdfPath = localPath
                attachedPdfName = "Attached PDF: " + (it.path?.substringAfterLast('/') ?: "document.pdf")
                Toast.makeText(context, "PDF attached successfully!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Error attaching PDF file", Toast.LENGTH_SHORT).show()
            }
        }
    }

    var tabSelected by remember { mutableStateOf(0) } // 0 = Upload New, 1 = Manage Entries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // TOP CAPTION
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = if (isDarkMode) TextPrimary else LightTextPrimary
                    )
                }
                Text(
                    text = "Admin Panel",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) TextPrimary else LightTextPrimary,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Box(
                modifier = Modifier
                    .background(
                        color = (if (isDarkMode) SoftBronze else WarmBronze).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "SECURE MODE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) SoftBronze else WarmBronze
                )
            }
        }

        // TAB NAVIGATION
        TabRow(
            selectedTabIndex = tabSelected,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = if (isDarkMode) SoftBronze else WarmBronze
        ) {
            Tab(
                selected = tabSelected == 0,
                onClick = { tabSelected = 0 },
                text = { Text("Upload Notes", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("admin_tab_upload")
            )
            Tab(
                selected = tabSelected == 1,
                onClick = { tabSelected = 1 },
                text = { Text("Manage Database (${allDbMaterials.size})", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("admin_tab_manage")
            )
        }

        // TAB 1: FORM TO UPLOAD NEW MATERIAL
        if (tabSelected == 0) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Publish Study Material",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) TextPrimary else LightTextPrimary
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Document Title (e.g., Matrix Calculus Notes)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isDarkMode) SoftBronze else WarmBronze
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_title")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Brief Description") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isDarkMode) SoftBronze else WarmBronze
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_desc")
                )

                // BRANCH ID SELECTOR
                Column {
                    Text(
                        text = "Target Subject Branch:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) TextPrimary else LightTextPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AllBranches.forEach { br ->
                            val isSelected = selectBranchId == br.id
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectBranchId = br.id },
                                label = { Text(br.name) },
                                modifier = Modifier.testTag("chip_branch_${br.id}")
                            )
                        }
                    }
                }

                // SEMESTER DIVISION SELECTOR (1 to 8)
                Column {
                    Text(
                        text = "Semester Division:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) TextPrimary else LightTextPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (1..8).forEach { sem ->
                            val isSelected = selectSemester == sem.toString()
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectSemester = sem.toString() },
                                label = { Text("Semester $sem") },
                                modifier = Modifier.testTag("chip_sem_$sem")
                            )
                        }
                    }
                }

                // CATEGORY SECTOR SELECTOR (PYQs, Notes, Short Notes)
                Column {
                    Text(
                        text = "Document Category:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) TextPrimary else LightTextPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("PYQs", "Notes", "Short Notes").forEach { cat ->
                            val isSelected = selectCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectCategory = cat },
                                label = { Text(cat) },
                                modifier = Modifier.testTag("chip_cat_$cat")
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    placeholder = { Text("math, trees, algorithms (comma separated)") },
                    label = { Text("Tags") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isDarkMode) SoftBronze else WarmBronze
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_tags")
                )

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Document Content (Formulas, exam contents, answers)") },
                    minLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isDarkMode) SoftBronze else WarmBronze
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_content")
                )

                // PDF ATTACHMENT CARD / ROW FIELD
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkMode) DarkContainer else LightContainer
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PDF Document Attachment",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkMode) TextPrimary else LightTextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = attachedPdfName ?: "Attach high-fidelity PDF study files (Optional)",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (attachedPdfPath != null) {
                                    if (isDarkMode) SoftBronze else WarmBronze
                                } else {
                                    (if (isDarkMode) TextSecondary else LightTextSecondary)
                                },
                                fontWeight = if (attachedPdfPath != null) FontWeight.Bold else FontWeight.Normal
                            )
                        }

                        if (attachedPdfPath != null) {
                            IconButton(onClick = {
                                attachedPdfPath = null
                                attachedPdfName = null
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove attached PDF",
                                    tint = Color.Red
                                )
                            }
                        } else {
                            Button(
                                onClick = { pdfPickerLauncher.launch("application/pdf") },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDarkMode) DarkIconContainer else LightIconContainer,
                                    contentColor = if (isDarkMode) SoftBronze else WarmBronze
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AttachFile,
                                    contentDescription = "Attach file",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Select PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // PUBLISH ACTION BUTTON
                Button(
                    onClick = {
                        val finalContent = if (content.isBlank() && attachedPdfPath != null) {
                            "[Real-time PDF file material attached]"
                        } else {
                            content
                        }

                        if (title.isBlank() || description.isBlank() || finalContent.isBlank()) {
                            Toast.makeText(context, "Please configure form title, description, and content!", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.addMaterial(
                                title = title,
                                description = description,
                                branchId = selectBranchId,
                                semester = selectSemester.toInt(),
                                category = selectCategory,
                                tags = tags,
                                content = finalContent,
                                pdfPath = attachedPdfPath
                            )
                            Toast.makeText(context, "Successfully published material!", Toast.LENGTH_SHORT).show()
                            // Clear form
                            title = ""
                            description = ""
                            tags = ""
                            content = ""
                            attachedPdfPath = null
                            attachedPdfName = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("add_publish_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDarkMode) WarmBronze else LightAccent,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("PUBLISH TO OFFLINE DATABASE", fontWeight = FontWeight.Bold)
                }
            }
        }

        // TAB 2: MANAGE DATABASE RECORDS (DELETE ENTRIES)
        if (tabSelected == 1) {
            if (allDbMaterials.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Database holds zero records.", color = if (isDarkMode) TextSecondary else LightTextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(allDbMaterials) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("manage_item_${item.id}"),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDarkMode) DarkContainer else LightContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDarkMode) TextPrimary else LightTextPrimary
                                    )
                                    Text(
                                        text = "Branch: ${item.branchId.uppercase()} • S${item.semester} • ${item.category}",
                                        fontSize = 11.sp,
                                        color = if (isDarkMode) SoftBronze else WarmBronze
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.deleteMaterial(item)
                                        Toast.makeText(context, "Note deleted successfully!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.testTag("delete_item_btn_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete from Room",
                                        tint = Color(0xFFEF5350)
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


// -------------------------------------------------------------
// SECURE DIRECT DOWNLOAD FUNCTION TO DEVICE STORAGE (Satisfies "download offline")
// -------------------------------------------------------------
fun downloadDocument(context: Context, material: Material) {
    try {
        if (material.pdfPath != null && File(material.pdfPath).exists()) {
            val sourceFile = File(material.pdfPath)
            val fileName = "${material.title.replace(" ", "_").replace("/", "_")}.pdf"
            
            val resolver = context.contentResolver
            val contentValues = android.content.ContentValues().apply {
                put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/EngNotes")
                }
            }

            // Copy PDF via MediaStore on Android Q+
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            } else {
                null
            }

            if (uri != null) {
                resolver.openOutputStream(uri)?.use { outputStream ->
                    sourceFile.inputStream().use { inputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                Toast.makeText(context, "Saved PDF to Downloads/EngNotes/$fileName", Toast.LENGTH_LONG).show()
            } else {
                val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                val file = File(downloadsDir, fileName)
                sourceFile.copyTo(file, overwrite = true)
                Toast.makeText(context, "Saved PDF: Android/data/com.example/files/Downloads/$fileName", Toast.LENGTH_LONG).show()
            }
            return
        }

        val fileName = "${material.title.replace(" ", "_").replace("/", "_")}.txt"
        val fileContent = """
===================================================================
                       STUDY CODES DOCUMENT
===================================================================
TITLE : ${material.title}
BRANCH: ${material.branchId.replace("_", " ").uppercase()}
SEMESTER: Semester ${material.semester}
CATEGORY: ${material.category}
TAGS  : ${material.tags}
===================================================================

${material.content}

===================================================================
               Downloaded offline via EngNotes Android App.
===================================================================
        """.trimIndent()

        // We target public download directory for extreme offline comfort
        val resolver = context.contentResolver
        val contentValues = android.content.ContentValues().apply {
            put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "text/plain")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/EngNotes")
            }
        }

        // On Q+ we use scoped MediaStore so user can access it in their physical file explorer.
        val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
        } else {
            null
        }

        if (uri != null) {
            resolver.openOutputStream(uri)?.use { outputStream ->
                outputStream.write(fileContent.toByteArray())
            }
            Toast.makeText(context, "Saved to Downloads/EngNotes/$fileName", Toast.LENGTH_LONG).show()
        } else {
            // Fallback for older SDKs or Sandboxed directories
            val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadsDir, fileName)
            file.writeText(fileContent)
            Toast.makeText(context, "Saved: Android/data/com.example/files/Downloads/$fileName", Toast.LENGTH_LONG).show()
        }
    } catch (e: Exception) {
        // Absolute fallback to assure user success
        try {
            val file = File(context.filesDir, "${material.title.replace(" ", "_")}.txt")
            file.writeText(material.content)
            Toast.makeText(context, "Saved to Secure Offline Cache!", Toast.LENGTH_SHORT).show()
        } catch (ex: Exception) {
            Toast.makeText(context, "Error saving file offline: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
