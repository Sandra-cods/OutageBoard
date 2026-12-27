package com.sandra.outageboard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState

val places = listOf("Hostel A", "Hostel B", "Hostel C", "Campus")
@Composable
fun ReportForm(modifier: Modifier = Modifier) {
    var type by remember { mutableStateOf("Water") }
    var area by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Report an outage", style = MaterialTheme.typography.headlineSmall)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Water", "Power", "WiFi").forEach { option ->
                FilterChip(
                    selected = type == option,
                    onClick = { type = option },
                    label = { Text(option) }
                )
            }
        }

        Text("Where?")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            places.forEach { place ->
                FilterChip(
                    selected = area == place,
                    onClick = { area = place },
                    label = { Text(place) }
                )
            }
        }

        Button(
            enabled = area.isNotBlank(),
            onClick = {
                message = "Sending..."
                Firebase.firestore.collection("reports")
                    .add(mapOf("type" to type, "area" to area.trim(), "resolved" to false,
                        "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                        "createdBy" to com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid))
                    .addOnSuccessListener {
                        message = "Report sent"
                        area = ""
                    }
                    .addOnFailureListener { message = "Failed: ${it.message}" }
            }
        ) {
            Text("Submit")
        }

        Text(message)
        ReportList()
    }
}