package com.sandra.outageboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState

@Composable
fun ReportList() {
    var reports by remember { mutableStateOf(listOf<Map<String, Any>>()) }

    DisposableEffect(Unit) {
        var registration: ListenerRegistration? = null
        // start listening only once the phone is signed in
        val authListener = FirebaseAuth.AuthStateListener { auth ->
            if (auth.currentUser != null && registration == null) {
                registration = Firebase.firestore.collection("reports")
                    .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING).addSnapshotListener { snapshot, _ ->
                        if (snapshot != null) {
                            reports = snapshot.documents.mapNotNull { doc -> doc.data?.plus("id" to doc.id) }
                        }
                    }
            }
        }
        Firebase.auth.addAuthStateListener(authListener)

        onDispose {
            Firebase.auth.removeAuthStateListener(authListener)
            registration?.remove()
        }
    }

    var showResolved by remember { mutableStateOf(false) }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = !showResolved,
            onClick = { showResolved = false },
            label = { Text("Active") }
        )
        FilterChip(
            selected = showResolved,
            onClick = { showResolved = true },
            label = { Text("Resolved") }
        )
    }
    var placeFilter by remember { mutableStateOf("All") }

    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        (listOf("All") + places).forEach { place ->
            FilterChip(
                selected = placeFilter == place,
                onClick = { placeFilter = place },
                label = { Text(place) }
            )
        }
    }
    val visible = reports.filter {
        (it["resolved"] == true) == showResolved &&
                (placeFilter == "All" || it["area"] == placeFilter)
    }

    if (visible.isEmpty()) {
        Text(if (showResolved) "No resolved outages yet" else "No outages reported")
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(visible) { report ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (report["resolved"] == true)
                        MaterialTheme.colorScheme.tertiaryContainer
                    else
                        MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${report["type"]} outage at ${report["area"]}")
                    val time = report["createdAt"] as? com.google.firebase.Timestamp
                    Text(
                        if (time == null) "Just now"
                        else android.text.format.DateUtils
                            .getRelativeTimeSpanString(time.toDate().time)
                            .toString(),
                        style = MaterialTheme.typography.bodySmall
                    )

                    val meToo = report["meToo"] as? List<*> ?: emptyList<Any>()
                    val uid = Firebase.auth.currentUser?.uid

                    TextButton(
                        enabled = uid != null && uid !in meToo,
                        onClick = {
                            Firebase.firestore.collection("reports")
                                .document(report["id"] as String)
                                .update("meToo", com.google.firebase.firestore.FieldValue.arrayUnion(uid))
                        }
                    ) {
                        Text("Me too (${meToo.size})")
                    }
                    if (report["resolved"] == true) {
                        Text("Resolved ✓")
                    } else if (report["createdBy"] == uid) {
                        TextButton(
                            onClick = {
                                Firebase.firestore.collection("reports")
                                    .document(report["id"] as String)
                                    .update("resolved", true)
                            }
                        ) {
                            Text("Mark resolved")
                        }
                    }
                }
            }
        }
    }
}