package com.example.kaproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kaproject.ui.theme.*
import kotlinx.coroutines.launch
import java.io.Serializable
import java.text.SimpleDateFormat
import java.util.*

// Data models
data class Team(
    val name: String,
    val village: String,
    val captain: String,
    val contact: String
) : Serializable

data class Challenge(
    val id: Long = System.currentTimeMillis(),
    val teamName: String,
    val village: String,
    val captain: String = "N/A",
    val sport: String,
    val date: String,
    val time: String,
    val amount: String = "0",
    val isHighStakes: Boolean = false,
    val isAccepted: Boolean = false,
    val isPaid: Boolean = false,
    val matchType: String = "Friendly Match",
    val opponentTeam: Team? = null
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KaprojectTheme {
                var isLoggedIn by remember { mutableStateOf(false) }
                
                if (isLoggedIn) {
                    MainScreen(onLogout = { isLoggedIn = false })
                } else {
                    LoginScreen(onLoginSuccess = { isLoggedIn = true })
                }
            }
        }
    }
}

sealed class Screen(val label: String, val icon: ImageVector) {
    object Home : Screen("HOME", Icons.Default.Home)
    object Booking : Screen("BOOKING", Icons.Default.DateRange)
    object Challenges : Screen("CHALLENGES", Icons.Default.Star)
    object Scores : Screen("SCORES", Icons.AutoMirrored.Filled.List)
    object Profile : Screen("PROFILE", Icons.Default.Person)
    object Payment : Screen("PAYMENT", Icons.Default.Payments)
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(LightBackground).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("KREEDA-ANKANA", fontWeight = FontWeight.Black, fontSize = 36.sp, color = BrandOrange, letterSpacing = 2.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Your Ultimate Sports Arena", color = Color.Gray, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(48.dp))
        var phone by remember { mutableStateOf("") }
        OutlinedTextField(
            value = phone, onValueChange = { phone = it },
            label = { Text("Mobile Number", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = BrandOrange,
                unfocusedBorderColor = Color.Gray,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onLoginSuccess, modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("GET STARTED", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(onLogout: () -> Unit) {
    var userTeam by remember { mutableStateOf<Team?>(null) }
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var challenges by remember { mutableStateOf(listOf(
        Challenge(id = 1007, teamName = "Shikaripur Kings", village = "Shikaripur", captain = "Kiran", sport = "CRICKET", date = "2024-12-07", time = "04:00 PM", amount = "250", isPaid = true, isAccepted = false),
        Challenge(id = 1006, teamName = "Theerthahalli Boys", village = "Thirthahalli", captain = "Vikram", sport = "KABADDI", date = "2024-12-05", time = "06:00 PM", amount = "100", isPaid = true, isAccepted = false),
        Challenge(id = 1005, teamName = "Shimoga FC", village = "Shimoga", captain = "Prabhu", sport = "FOOTBALL", date = "2024-12-03", time = "04:30 PM", amount = "250", isPaid = true, isAccepted = false),
        Challenge(id = 1004, teamName = "Sagara Lians", village = "Sagara Town", captain = "Anand", sport = "CRICKET", date = "2024-12-01", time = "03:30 PM", amount = "250", isPaid = true, isAccepted = false),
        Challenge(id = 1003, teamName = "Coastal Spikers", village = "Kundapura", captain = "Suresh", sport = "VOLLEYBALL", date = "2024-11-28", time = "05:00 PM", amount = "150", isPaid = true, isAccepted = false),
        Challenge(id = 1002, teamName = "Shimoga Slayers", village = "Shimoga City", captain = "Deepak", sport = "CRICKET", date = "2024-11-26", time = "04:00 PM", amount = "250", isPaid = true, isAccepted = false),
        Challenge(id = 1001, teamName = "Malnad Strikers", village = "Thirthahalli", captain = "Rajesh", sport = "KABADDI", date = "2024-11-24", time = "04:00 PM", amount = "100", isHighStakes = true, isPaid = true, isAccepted = false)
    )) }
    var challengeToPay by remember { mutableStateOf<Challenge?>(null) }

    val items = listOf(Screen.Home, Screen.Booking, Screen.Challenges, Screen.Scores, Screen.Profile)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("KREEDA-ANKANA", fontWeight = FontWeight.Black, color = BrandOrange, letterSpacing = 1.sp, fontSize = 20.sp) },
                navigationIcon = { IconButton(onClick = { }) { Icon(Icons.Default.Menu, contentDescription = "Menu") } },
                actions = {
                    IconButton(onClick = { currentScreen = Screen.Profile }) {
                        Box(
                            modifier = Modifier.size(32.dp).clip(CircleShape).background(if (userTeam != null) BrandYellow else Color.Gray),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (userTeam != null) Icons.Default.Check else Icons.Default.Person, 
                                contentDescription = "Profile", 
                                tint = if (userTeam != null) Color.Black else Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label, fontSize = 9.sp, fontWeight = FontWeight.Bold) },
                        selected = currentScreen == screen,
                        onClick = { currentScreen = screen },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = BrandOrange, selectedTextColor = BrandOrange, unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray, indicatorColor = BrandOrange.copy(alpha = 0.1f))
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            userTeam?.let { team ->
                Surface(color = BrandYellow, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "TEAM: ${team.name.uppercase()} • ${team.village.uppercase()}", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                }
            }
            
            when (currentScreen) {
                is Screen.Home -> HomeScreen(userTeam, onNavigate = { currentScreen = it })
                is Screen.Booking -> BookingScreen(
                    userTeam = userTeam,
                    bookedChallenges = challenges,
                    onConfirm = { sport, date, time, amt, type ->
                        val newChallenge = Challenge(
                            teamName = userTeam?.name ?: "Guest Team",
                            village = userTeam?.village ?: "Local Arena",
                            captain = userTeam?.captain ?: "Guest",
                            sport = sport,
                            date = date,
                            time = time,
                            amount = amt,
                            matchType = type,
                            isPaid = false
                        )
                        challengeToPay = newChallenge
                        currentScreen = Screen.Payment
                    },
                    onRegisterTeam = { currentScreen = Screen.Profile }
                )
                is Screen.Challenges -> ChallengesScreen(
                    userTeam = userTeam,
                    challenges = challenges.filter { !it.isAccepted },
                    onPostChallenge = { currentScreen = Screen.Booking },
                    onAcceptChallenge = { challenge ->
                        if (userTeam == null) {
                            scope.launch { snackbarHostState.showSnackbar("You need a team to accept challenges!") }
                            currentScreen = Screen.Profile
                        } else {
                            challengeToPay = challenge.copy(opponentTeam = userTeam, isAccepted = true)
                            currentScreen = Screen.Payment
                        }
                    },
                    onPay = { challenge ->
                        challengeToPay = challenge
                        currentScreen = Screen.Payment
                    }
                )
                is Screen.Scores -> ScoresScreen(challenges)
                is Screen.Profile -> RegistrationScreen(userTeam = userTeam, onTeamCreated = { userTeam = it; scope.launch { snackbarHostState.showSnackbar("Team ${it.name} Created!") } }, onLogout = onLogout)
                is Screen.Payment -> PaymentScreen(
                    challenge = challengeToPay!!,
                    onPaymentSuccess = {
                        val updatedChallenge = challengeToPay!!.copy(isPaid = true)
                        val mutableList = challenges.toMutableList()
                        val index = mutableList.indexOfFirst { it.id == updatedChallenge.id }
                        if (index != -1) {
                            mutableList.removeAt(index)
                        }
                        challenges = listOf(updatedChallenge) + mutableList
                        
                        scope.launch { snackbarHostState.showSnackbar("Match confirmed! Check Upcoming Matches.") }
                        currentScreen = if (updatedChallenge.isAccepted) Screen.Scores else Screen.Challenges
                        challengeToPay = null
                    },
                    onCancel = { 
                        currentScreen = Screen.Challenges
                        challengeToPay = null
                    }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(userTeam: Team?, onNavigate: (Screen) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(LightBackground), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (userTeam != null) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Face, contentDescription = null, tint = Color(0xFF1976D2))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Welcome back, Captain ${userTeam.captain}!", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.ic_stadium),
                        contentDescription = "Arena",
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = Color(0xFF4CAF50), shape = RoundedCornerShape(4.dp)) { Text("LIVE: OPEN", color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontWeight = FontWeight.Bold) }
                            Spacer(modifier = Modifier.width(8.dp)); Text("8:00 AM - 10:00 PM", fontSize = 11.sp, color = Color.Gray)
                        }
                        Text("VILLAGE CENTRAL ARENA", fontWeight = FontWeight.Black, fontSize = 20.sp)
                        Text("Current Activity: Sports Practice.", fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { onNavigate(Screen.Booking) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = BrandOrange), shape = RoundedCornerShape(8.dp)) { Text("CHECK AVAILABILITY", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HomeActionCard("BOOK GROUND", Icons.Default.DateRange, Modifier.weight(1f)) { onNavigate(Screen.Booking) }
                HomeActionCard("POST CHALLENGE", Icons.Default.Add, Modifier.weight(1f)) { onNavigate(Screen.Booking) }
            }
        }
    }
}

@Composable
fun HomeActionCard(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.height(100.dp).clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(1.dp), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp)); Text(label, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(userTeam: Team?, bookedChallenges: List<Challenge>, onConfirm: (sport: String, date: String, time: String, amount: String, matchType: String) -> Unit, onRegisterTeam: () -> Unit) {
    var selectedSport by remember { mutableStateOf("CRICKET") }
    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }
    var startTime by remember { mutableStateOf("04:00 PM") }
    var endTime by remember { mutableStateOf("06:00 PM") }
    var amount by remember { mutableStateOf("250") }
    var matchType by remember { mutableStateOf("Friendly Match") }

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val selectedDateText = datePickerState.selectedDateMillis?.let { 
        sdf.format(Date(it))
    } ?: "Select Date"

    val isSlotAlreadyBooked = bookedChallenges.any { it.date == selectedDateText && it.sport == selectedSport }

    LazyColumn(modifier = Modifier.fillMaxSize().background(LightBackground), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("CALENDAR BOOKING", fontWeight = FontWeight.Black, fontSize = 24.sp, color = BrandOrange)
            Text("Select a date and sport to reserve the arena.", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true },
                colors = CardDefaults.cardColors(containerColor = if (isSlotAlreadyBooked) Color(0xFFFFEBEE) else Color.White),
                shape = RoundedCornerShape(12.dp),
                border = if (isSlotAlreadyBooked) androidx.compose.foundation.BorderStroke(1.dp, Color.Red) else null
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = BrandOrange)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(if (isSlotAlreadyBooked) "SPORT ALREADY BOOKED ON THIS DATE" else "SELECTED DATE", color = if (isSlotAlreadyBooked) Color.Red else Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(selectedDateText, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                }
            }
        }

        item {
            val isCricketBooked = bookedChallenges.any { it.date == selectedDateText && it.sport == "CRICKET" }
            val isFootballBooked = bookedChallenges.any { it.date == selectedDateText && it.sport == "FOOTBALL" }
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SportCard("CRICKET", painterResource(id = R.drawable.ic_wicket), selectedSport == "CRICKET", isCricketBooked, Modifier.weight(1f)) { 
                    selectedSport = "CRICKET"
                    amount = "250"
                }
                SportCard("FOOTBALL", rememberVectorPainter(Icons.Default.SportsBasketball), selectedSport == "FOOTBALL", isFootballBooked, Modifier.weight(1f)) {
                    selectedSport = "FOOTBALL"
                    amount = "250"
                }
            }
        }
        item {
            val isVolleyballBooked = bookedChallenges.any { it.date == selectedDateText && it.sport == "VOLLEYBALL" }
            val isKabaddiBooked = bookedChallenges.any { it.date == selectedDateText && it.sport == "KABADDI" }
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SportCard("VOLLEYBALL", rememberVectorPainter(Icons.Default.SportsVolleyball), selectedSport == "VOLLEYBALL", isVolleyballBooked, Modifier.weight(1f)) { 
                    selectedSport = "VOLLEYBALL"
                    amount = "150"
                }
                SportCard("KABADDI", rememberVectorPainter(Icons.Default.Groups), selectedSport == "KABADDI", isKabaddiBooked, Modifier.weight(1f)) { 
                    selectedSport = "KABADDI"
                    amount = "100"
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.AccessTime, contentDescription = null, tint = BrandOrange); Text(" TIME SLOTS", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp)) }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(value = startTime, onValueChange = { startTime = it }, label = { Text("START") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = endTime, onValueChange = { endTime = it }, label = { Text("END") }, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = amount, 
                        onValueChange = { }, 
                        label = { Text("MATCH STAKE (₹)") }, 
                        modifier = Modifier.fillMaxWidth(), 
                        prefix = { Text("₹ ") },
                        readOnly = true
                    )
                }
            }
        }

        item {
            if (userTeam == null) {
                Button(onClick = onRegisterTeam, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)) { Text("REGISTER TEAM TO BOOK", color = Color.White, fontWeight = FontWeight.Bold) }
            } else if (isSlotAlreadyBooked) {
                Button(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)) { Text("SPORT UNAVAILABLE", fontWeight = FontWeight.Black) }
            } else if (datePickerState.selectedDateMillis == null) {
                Button(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)) { Text("SELECT A DATE", fontWeight = FontWeight.Black) }
            } else {
                Button(onClick = { onConfirm(selectedSport, selectedDateText, "$startTime - $endTime", amount, matchType) }, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)) { Text("CONFIRM RESERVATION", fontWeight = FontWeight.Black, fontSize = 18.sp) }
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("CANCEL") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun SportCard(name: String, icon: Painter, selected: Boolean, isBooked: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.height(100.dp).clickable(onClick = onClick), 
        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, BrandOrange) else if (isBooked) androidx.compose.foundation.BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f)) else null, 
        colors = CardDefaults.cardColors(containerColor = if (isBooked) Color(0xFFFFEBEE) else Color.White), 
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (selected) { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrandOrange, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) }
            if (isBooked) { Surface(color = Color.Red, shape = RoundedCornerShape(4.dp), modifier = Modifier.align(Alignment.TopStart).padding(4.dp)) { Text("BOOKED", color = Color.White, fontSize = 8.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontWeight = FontWeight.Bold) } }
            Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) { 
                Icon(icon, contentDescription = null, modifier = Modifier.size(36.dp), tint = if (selected) BrandOrange else if (isBooked) Color.Red.copy(alpha = 0.5f) else Color.Gray)
                Text(name, fontWeight = FontWeight.Black, color = if (selected) Color.Black else if (isBooked) Color.Red.copy(alpha = 0.5f) else Color.Gray, fontSize = 12.sp) 
            }
        }
    }
}

@Composable
fun ChallengesScreen(userTeam: Team?, challenges: List<Challenge>, onPostChallenge: () -> Unit, onAcceptChallenge: (Challenge) -> Unit, onPay: (Challenge) -> Unit) {
    var selectedChallengeForDetails by remember { mutableStateOf<Challenge?>(null) }

    LazyColumn(modifier = Modifier.fillMaxSize().background(LightBackground), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        item { 
            Text("ACTIVE CHALLENGES", fontWeight = FontWeight.Black, fontSize = 22.sp)
            Text("Find your next opponent.", color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Button(onClick = onPostChallenge, modifier = Modifier.fillMaxWidth().height(40.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722)), shape = RoundedCornerShape(6.dp)) { 
                Text("POST NEW CHALLENGE", fontWeight = FontWeight.Bold, fontSize = 13.sp) 
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        items(challenges) { challenge -> 
            val isMyChallenge = userTeam != null && challenge.teamName == userTeam.name
            ChallengeItem(
                challenge = challenge, 
                isMyChallenge = isMyChallenge, 
                onAccept = { onAcceptChallenge(challenge) }, 
                onPay = { onPay(challenge) },
                onViewDetails = { selectedChallengeForDetails = challenge }
            ) 
        }
    }

    if (selectedChallengeForDetails != null) {
        val ch = selectedChallengeForDetails!!
        AlertDialog(
            onDismissRequest = { selectedChallengeForDetails = null },
            title = { Text("MATCH DETAILS", fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailSection("CHALLENGER TEAM", ch.teamName, ch.village, ch.captain)
                    if (ch.opponentTeam != null) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        DetailSection("OPPONENT TEAM", ch.opponentTeam.name, ch.opponentTeam.village, ch.opponentTeam.captain)
                    } else if (ch.isAccepted) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text("Opponent Team: Accepting...", color = Color.Gray, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("SPORT: ${ch.sport}", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("DATE: ${ch.date}", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("STAKE: ₹${ch.amount}", color = BrandOrange, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                Button(onClick = { selectedChallengeForDetails = null }) { Text("CLOSE") }
            }
        )
    }
}

@Composable
fun DetailSection(title: String, name: String, village: String, captain: String) {
    Column {
        Text(title, fontSize = 9.sp, color = BrandOrange, fontWeight = FontWeight.Bold)
        Text("NAME: $name", fontWeight = FontWeight.Black, color = TextPrimary, fontSize = 15.sp)
        Text("VILLAGE: $village", fontSize = 13.sp, color = TextSecondary)
        Text("CAPTAIN: $captain", fontSize = 14.sp, color = TextSecondary)
    }
}

@Composable
fun ChallengeItem(challenge: Challenge, isMyChallenge: Boolean, onAccept: () -> Unit, onPay: () -> Unit, onViewDetails: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(8.dp), elevation = CardDefaults.cardElevation(1.dp)) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = when { challenge.isPaid && challenge.isAccepted -> Color(0xFF2E7D32); challenge.isAccepted -> Color(0xFF1976D2); isMyChallenge -> Color(0xFFFFA000); else -> BrandOrange }, shape = RoundedCornerShape(4.dp)) { 
                    Text(text = when { challenge.isPaid && challenge.isAccepted -> "MATCH CONFIRMED"; challenge.isAccepted -> "ACCEPTED"; isMyChallenge -> "WAITING FOR OPPONENT"; else -> "OPEN CHALLENGE" }, color = Color.White, fontSize = 8.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp), fontWeight = FontWeight.Bold) 
                }
                Spacer(modifier = Modifier.weight(1f))
                Text("Stake: ₹${challenge.amount}", color = BrandOrange, fontWeight = FontWeight.Black, fontSize = 11.sp)
            }
            Text(challenge.teamName, fontWeight = FontWeight.Black, fontSize = 15.sp, color = BrandOrange)
            Text(challenge.village, fontSize = 10.sp, color = Color.Gray); 
            
            Row(modifier = Modifier.padding(top = 4.dp)) {
                Column(modifier = Modifier.weight(1f)) { Text("SPORT", fontSize = 8.sp, color = Color.Gray); Text(challenge.sport, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                Column(modifier = Modifier.weight(1f)) { Text("DATE", fontSize = 8.sp, color = Color.Gray); Text(challenge.date, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
            }
            
            Row(modifier = Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (challenge.isAccepted || challenge.isPaid) {
                    OutlinedButton(onClick = onViewDetails, modifier = Modifier.weight(1f).height(32.dp), shape = RoundedCornerShape(4.dp), contentPadding = PaddingValues(0.dp)) { Text("VIEW DETAILS", fontWeight = FontWeight.Bold, fontSize = 10.sp) }
                }
                
                when {
                    challenge.isPaid && challenge.isAccepted -> { /* No more actions */ }
                    challenge.isAccepted -> { Button(onClick = onPay, modifier = Modifier.weight(1f).height(32.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)), shape = RoundedCornerShape(4.dp), contentPadding = PaddingValues(0.0.dp)) { Text("PAY & GO", fontWeight = FontWeight.Bold, fontSize = 10.sp) } }
                    isMyChallenge -> { Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().height(32.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Gray), shape = RoundedCornerShape(4.dp), contentPadding = PaddingValues(0.dp)) { Text("WAITING...", fontWeight = FontWeight.Bold, fontSize = 11.sp) } }
                    else -> { Button(onClick = onAccept, modifier = Modifier.fillMaxWidth().height(32.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Black), shape = RoundedCornerShape(4.dp), contentPadding = PaddingValues(0.dp)) { Text("ACCEPT CHALLENGE", fontWeight = FontWeight.Bold, fontSize = 11.sp) } }
                }
            }
        }
    }
}

@Composable
fun PaymentScreen(challenge: Challenge, onPaymentSuccess: () -> Unit, onCancel: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(LightBackground).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("CONFIRM PAYMENT", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(32.dp))
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Match with ${challenge.teamName}", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(challenge.sport, color = BrandOrange, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(16.dp)); HorizontalDivider(color = Color.LightGray); Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Stake Amount", color = TextSecondary); Text("₹ ${challenge.amount}", color = TextPrimary, fontWeight = FontWeight.Bold) }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Platform Fee", color = TextSecondary); Text("₹ 20", color = TextPrimary, fontWeight = FontWeight.Bold) }
                Spacer(modifier = Modifier.height(16.dp)); HorizontalDivider(color = Color.LightGray); Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Total Payable", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp); Text("₹ ${challenge.amount.toIntOrNull()?.plus(20) ?: challenge.amount}", color = BrandOrange, fontWeight = FontWeight.Black, fontSize = 18.sp) }
            }
        }
        Spacer(modifier = Modifier.height(48.dp))
        Button(onClick = onPaymentSuccess, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)) {
            Text("PAY NOW", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
        }
        TextButton(onClick = onCancel) { Text("Cancel Payment", color = TextSecondary) }
    }
}

@Composable
fun ScoresScreen(allChallenges: List<Challenge>) {
    val upcomingMatches = allChallenges.filter { it.isAccepted }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(LightBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("UPCOMING MATCHES", fontWeight = FontWeight.Black, fontSize = 24.sp, color = BrandOrange)
            Spacer(modifier = Modifier.height(4.dp))
        }

        if (upcomingMatches.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                    Text("No upcoming matches confirmed yet.", color = Color.Gray, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                }
            }
        } else {
            items(upcomingMatches) { match ->
                UpcomingMatchCard(match)
            }
        }
    }
}

@Composable
fun UpcomingMatchCard(match: Challenge) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Event, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "DATE: ${match.date}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BrandOrange)
                Spacer(modifier = Modifier.weight(1f))
                Surface(color = BrandYellow, shape = RoundedCornerShape(4.dp)) {
                    Text(match.sport, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontWeight = FontWeight.Black, fontSize = 10.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(match.teamName, fontWeight = FontWeight.Black, fontSize = 15.sp, textAlign = TextAlign.Center)
                    Text("Village: ${match.village}", fontSize = 11.sp, color = Color.Gray)
                    Text("Capt: ${match.captain}", fontSize = 12.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                }
                
                Text("VS", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.LightGray, modifier = Modifier.padding(horizontal = 8.dp))
                
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    val oppName = match.opponentTeam?.name ?: "Opponent"
                    val oppVillage = match.opponentTeam?.village ?: "TBA"
                    val oppCapt = match.opponentTeam?.captain ?: "TBA"
                    Text(oppName, fontWeight = FontWeight.Black, fontSize = 15.sp, textAlign = TextAlign.Center)
                    Text("Village: $oppVillage", fontSize = 11.sp, color = Color.Gray)
                    Text("Capt: $oppCapt", fontSize = 12.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp, color = Color.LightGray)
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(match.time, fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.weight(1f))
                Text("Stake: ₹${match.amount}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
            }
        }
    }
}

@Composable
fun RegistrationScreen(userTeam: Team?, onTeamCreated: (Team) -> Unit, onLogout: () -> Unit) {
    if (userTeam != null) { TeamProfileScreen(userTeam, onLogout) } else {
        var teamName by remember { mutableStateOf("") }; var village by remember { mutableStateOf("") }
        var captainName by remember { mutableStateOf("") }; var contact by remember { mutableStateOf("") }
        Column(modifier = Modifier.fillMaxSize().background(LightBackground).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("TEAM REGISTRATION", color = TextPrimary, fontSize = 32.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(4.dp)); HorizontalDivider(modifier = Modifier.width(80.dp), thickness = 4.dp, color = BrandYellow)
            Spacer(modifier = Modifier.height(32.dp))
            RegistrationInputField("TEAM NAME", "e.g. Malnad Strikers", teamName) { teamName = it }
            RegistrationInputField("VILLAGE / LOCALITY", "Enter village name", village) { village = it }
            RegistrationInputField("CAPTAIN NAME", "Full name", captainName) { captainName = it }
            RegistrationInputField("CONTACT NUMBER", "+91 10-digit mobile", contact) { contact = it }
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = { if (teamName.isNotBlank() && village.isNotBlank() && captainName.isNotBlank() && contact.isNotBlank()) { onTeamCreated(Team(teamName, village, captainName, contact)) } }, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = BrandOrange), shape = RoundedCornerShape(4.dp)) {
                Text("CREATE TEAM", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(24.dp)); TextButton(onClick = onLogout) { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = TextSecondary); Spacer(modifier = Modifier.width(8.dp)); Text("LOGOUT", color = TextSecondary, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun TeamProfileScreen(team: Team, onLogout: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(LightBackground).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(BrandYellow), contentAlignment = Alignment.Center) { Icon(Icons.Default.AccountBox, contentDescription = null, modifier = Modifier.size(60.dp), tint = Color.Black) }
        Spacer(modifier = Modifier.height(16.dp))
        Text(team.name.uppercase(), color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Text(team.village, color = BrandOrange, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(32.dp)); TeamInfoCard("Captain", team.captain); TeamInfoCard("Contact", team.contact)
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("LOGOUT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun TeamInfoCard(label: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(1.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column { Text(label, color = TextSecondary, fontSize = 12.sp); Text(value, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun RegistrationInputField(label: String, placeholder: String, value: String, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row { Text(label, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold); Text("*", color = BrandOrange) }
        Spacer(modifier = Modifier.height(4.dp)); OutlinedTextField(value = value, onValueChange = onValueChange, placeholder = { Text(placeholder, color = Color.Gray) }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, focusedBorderColor = BrandOrange, unfocusedBorderColor = Color.Gray, focusedContainerColor = Color.White, unfocusedContainerColor = Color.White))
    }
}
