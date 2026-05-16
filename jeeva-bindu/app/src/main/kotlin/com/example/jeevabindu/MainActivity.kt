package com.example.jeevabindu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jeevabindu.ui.theme.GreenEligible
import com.example.jeevabindu.ui.theme.GreyNotEligible
import com.example.jeevabindu.ui.theme.JeevaBinduTheme
import com.example.jeevabindu.ui.theme.RedEmergency
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val geminiService = GeminiService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JeevaBinduTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(geminiService)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(geminiService: GeminiService) {
    var showRegistration by remember { mutableStateFlowOf(false) }
    var donors by DonorRepository.donors.collectAsState()
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        // Emergency Alert
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = RedEmergency)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "EMERGENCY BLOOD ALERT",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "Urgent O+ needed at City Hospital, Madikeri",
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }

        // Action Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { showRegistration = true },
                modifier = Modifier.weight(1f)
            ) {
                Text("Register Donor")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Donor Search / AI Feature
        var searchQuery by remember { mutableStateOf("") }
        var aiResponse by remember { mutableStateOf("") }
        var isSearching by remember { mutableStateOf(false) }

        Column(modifier = Modifier.padding(16.dp)) {
            Text("AI Donor Search", fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g., Find O+ donors in Madikeri") }
            )
            Button(
                onClick = {
                    scope.launch {
                        isSearching = true
                        aiResponse = geminiService.findDonorsAI(searchQuery, donors)
                        isSearching = false
                    }
                },
                modifier = Modifier.align(Alignment.End).padding(top = 8.dp),
                enabled = searchQuery.isNotBlank() && !isSearching
            ) {
                if (isSearching) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                } else {
                    Text("Ask AI")
                }
            }
            if (aiResponse.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(aiResponse, modifier = Modifier.padding(12.dp), fontSize = 14.sp)
                }
            }
        }

        Divider()

        // Donor List
        Text(
            "Available Donors",
            modifier = Modifier.padding(16.dp),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(donors) { donor ->
                DonorCard(donor)
            }
        }
    }

    if (showRegistration) {
        RegistrationDialog(onDismiss = { showRegistration = false }, onRegister = { name, bg, age, loc ->
            DonorRepository.addDonor(name, bg, age, loc)
            showRegistration = false
        })
    }
}

@Composable
fun DonorCard(donor: Donor) {
    var hasConfirmed by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (donor.isEligible) GreenEligible.copy(alpha = 0.1f) else Color.LightGray.copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(donor.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    donor.bloodGroup,
                    color = RedEmergency,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
            Text("Location: ${donor.location}", fontSize = 14.sp)
            Text("Age: ${donor.age}", fontSize = 14.sp)
            
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                Text(
                    text = if (donor.isEligible) "Eligible" else "Not Eligible",
                    color = if (donor.isEligible) GreenEligible else RedEmergency,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                if (donor.isEligible && !hasConfirmed) {
                    Button(
                        onClick = { hasConfirmed = true },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenEligible)
                    ) {
                        Text("I'm Coming")
                    }
                } else if (hasConfirmed) {
                    Text("Confirmed!", color = GreenEligible, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationDialog(onDismiss: () -> Unit, onRegister: (String, String, Int, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var bg by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Donor Registration") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                OutlinedTextField(value = bg, onValueChange = { bg = it }, label = { Text("Blood Group (e.g. O+)") })
                OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age") })
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") })
            }
        },
        confirmButton = {
            Button(onClick = { 
                onRegister(name, bg, age.toIntOrNull() ?: 0, location)
            }) {
                Text("Register")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

fun <T> mutableStateFlowOf(value: T) = mutableStateOf(value)
