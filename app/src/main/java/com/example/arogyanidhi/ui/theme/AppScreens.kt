package com.example.arogyanidhi.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.arogyanidhi.viewmodel.ArogyaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppNavigation(viewModel: ArogyaViewModel) {
    var currentScreen by rememberSaveable { mutableStateOf("quiz") }
    val context = LocalContext.current
    val eligibleSchemes by viewModel.eligibleSchemes.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadData(context)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        when(currentScreen) {
                            "quiz" -> "Eligibility Check"
                            "result" -> "Your Benefits"
                            "hospitals" -> "Hospital Search"
                            else -> "ArogyaNidhi"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                navigationIcon = {
                    if (currentScreen == "result") {
                        IconButton(onClick = { 
                            viewModel.quizStep = 5 // Go back to last step
                            currentScreen = "quiz" 
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    } else if (currentScreen == "hospitals" && eligibleSchemes.isNotEmpty()) {
                        IconButton(onClick = { currentScreen = "result" }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentScreen == "quiz" || currentScreen == "result",
                    onClick = { 
                        if (eligibleSchemes.isNotEmpty()) {
                            currentScreen = "result"
                        } else {
                            currentScreen = "quiz"
                        }
                    },
                    icon = { Icon(Icons.Default.Quiz, null) },
                    label = { Text("Eligibility") }
                )
                NavigationBarItem(
                    selected = currentScreen == "hospitals",
                    onClick = { currentScreen = "hospitals" },
                    icon = { Icon(Icons.Default.LocalHospital, null) },
                    label = { Text("Hospitals") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                "quiz" -> EligibilityQuizStepper(
                    viewModel = viewModel,
                    onComplete = { 
                        viewModel.checkEligibility(context)
                        currentScreen = "result"
                    }
                )
                "result" -> ResultScreen(
                    viewModel = viewModel, 
                    onViewHospitals = { 
                        viewModel.toggleEligibleFilter(true)
                        currentScreen = "hospitals" 
                    },
                    onReset = {
                        viewModel.resetQuiz()
                        currentScreen = "quiz"
                    }
                )
                "hospitals" -> HospitalListScreen(viewModel)
            }
        }
    }
}

@Composable
fun EligibilityQuizStepper(viewModel: ArogyaViewModel, onComplete: () -> Unit) {
    val totalSteps = 5

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Step ${viewModel.quizStep} of $totalSteps", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.width(16.dp))
            LinearProgressIndicator(
                progress = { viewModel.quizStep.toFloat() / totalSteps },
                modifier = Modifier.weight(1f).height(8.dp),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(targetState = viewModel.quizStep, label = "stepTransition") { currentStep ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    when (currentStep) {
                        1 -> QuizQuestion(
                            "What is your annual family income?",
                            "Help us find schemes you are eligible for."
                        ) {
                            OutlinedTextField(
                                value = viewModel.incomeInput,
                                onValueChange = { if (it.all { char -> char.isDigit() }) viewModel.incomeInput = it },
                                label = { Text("Income (₹)") },
                                modifier = Modifier.fillMaxWidth(),
                                leadingIcon = { Icon(Icons.Default.Payments, null) }
                            )
                        }
                        2 -> QuizQuestion(
                            "Do you have a BPL/Ration Card?",
                            "Many schemes are priority-based for card holders."
                        ) {
                            YesNoToggle(viewModel.hasBPL) { viewModel.hasBPL = it }
                        }
                        3 -> QuizQuestion(
                            "Is there a Senior Citizen (60+)?",
                            "Special health grants for elderly family members."
                        ) {
                            YesNoToggle(viewModel.hasSenior) { viewModel.hasSenior = it }
                        }
                        4 -> QuizQuestion(
                            "Any family member with disability?",
                            "Ensuring financial protection for special needs."
                        ) {
                            YesNoToggle(viewModel.hasDisability) { viewModel.hasDisability = it }
                        }
                        5 -> QuizQuestion(
                            "What is your primary occupation?",
                            "Specific funds for farmers or laborers."
                        ) {
                            val occupations = listOf("Farmer", "Daily Wage Laborer", "Artisan", "Unemployed", "Other")
                            occupations.forEach { occ ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .selectable(selected = viewModel.occupation == occ, onClick = { viewModel.occupation = occ })
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = viewModel.occupation == occ, onClick = { viewModel.occupation = occ })
                                    Text(occ, modifier = Modifier.padding(start = 16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            if (viewModel.quizStep > 1) {
                OutlinedButton(onClick = { viewModel.quizStep-- }) { Text("Previous") }
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }

            Button(
                onClick = {
                    if (viewModel.quizStep < totalSteps) viewModel.quizStep++
                    else onComplete()
                },
                enabled = if (viewModel.quizStep == 1) viewModel.incomeInput.isNotEmpty() else if (viewModel.quizStep == 5) viewModel.occupation.isNotEmpty() else true
            ) {
                Text(if (viewModel.quizStep == totalSteps) "Show Schemes" else "Next")
            }
        }
    }
}

@Composable
fun QuizQuestion(title: String, subtitle: String, content: @Composable () -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))
        content()
    }
}

@Composable
fun YesNoToggle(selected: Boolean, onSelected: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        FilterChip(
            selected = selected,
            onClick = { onSelected(true) },
            label = { Text("Yes", modifier = Modifier.padding(horizontal = 16.dp)) }
        )
        FilterChip(
            selected = !selected,
            onClick = { onSelected(false) },
            label = { Text("No", modifier = Modifier.padding(horizontal = 16.dp)) }
        )
    }
}

@Composable
fun ResultScreen(viewModel: ArogyaViewModel, onViewHospitals: () -> Unit, onReset: () -> Unit) {
    val schemes by viewModel.eligibleSchemes.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (schemes.isEmpty()) {
            EmptyState(Icons.Default.Info, "No Specific Schemes Found", "Try updating your income details or check with a local office.")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onReset, modifier = Modifier.fillMaxWidth()) {
                Text("Retry Quiz")
            }
        } else {
            Text("Your Eligible Schemes", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Click on 'Find Hospitals' below to see where you can use these.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(schemes) { scheme ->
                    SchemeCard(scheme)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onReset, modifier = Modifier.weight(1f)) {
                    Text("Reset")
                }
                Button(
                    onClick = onViewHospitals,
                    modifier = Modifier.weight(2f),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Icon(Icons.Default.Search, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Find Hospitals")
                }
            }
        }
    }
}

@Composable
fun SchemeCard(scheme: com.example.arogyanidhi.data.Scheme) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(scheme.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(scheme.description, style = MaterialTheme.typography.bodyMedium)
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.Assignment, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Required Documents:", style = MaterialTheme.typography.labelLarge)
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            scheme.documents.forEach { doc ->
                Text("• $doc", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 26.dp))
            }
        }
    }
}

@Composable
fun HospitalListScreen(viewModel: ArogyaViewModel) {
    val hospitals by viewModel.filteredHospitals.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterByEligible by viewModel.filterByEligible.collectAsState()
    val eligibleSchemes by viewModel.eligibleSchemes.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            label = { Text("Search District (e.g. Bangalore)") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Search, null) },
            trailingIcon = { if(searchQuery.isNotEmpty()) IconButton(onClick = { viewModel.updateSearchQuery("") }) { Icon(Icons.Default.Close, null) } }
        )

        Spacer(modifier = Modifier.height(8.dp))
        
        if (eligibleSchemes.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Switch(
                    checked = filterByEligible,
                    onCheckedChange = { viewModel.toggleEligibleFilter(it) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Only show hospitals for my schemes", style = MaterialTheme.typography.labelSmall)
                Spacer(modifier = Modifier.weight(1f))
                if (filterByEligible) {
                    TextButton(onClick = { viewModel.toggleEligibleFilter(false) }) {
                        Text("Show All", fontSize = 10.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (hospitals.isEmpty()) {
            EmptyState(Icons.Default.Search, "No Hospitals Found", "Try searching for a different district like 'Bangalore' or 'Mysore'.")
        } else {
            Text("${hospitals.size} Hospitals Found", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(hospitals) { hospital ->
                    HospitalCard(hospital)
                }
            }
        }
    }
}

@Composable
fun HospitalCard(hospital: com.example.arogyanidhi.data.Hospital) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(hospital.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if(hospital.type == "Government") Color(0xFFE8F5E9) else Color(0xFFE3F2FD)
                ) {
                    Text(
                        hospital.type, 
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if(hospital.type == "Government") Color(0xFF2E7D32) else Color(0xFF1565C0)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Place, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("${hospital.district} - ${hospital.address}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Text("Schemes Accepted:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(modifier = Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                hospital.schemesAccepted.forEach { scheme ->
                    SuggestionChip(onClick = {}, label = { Text(scheme, fontSize = 10.sp) })
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { 
                    val intent = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:${hospital.contact}")
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Call, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Contact Hospital (${hospital.contact})")
            }
        }
    }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, description: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(description, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
