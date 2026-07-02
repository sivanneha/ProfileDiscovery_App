package com.profilediscovery.ui.discovery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val OCCUPATIONS = listOf(
    "Software Engineer", "Graphic Designer", "Product Manager", "Photographer",
    "Teacher", "Marketing Specialist", "Architect", "Chef", "Nurse",
    "Data Analyst", "Entrepreneur", "Musician", "Civil Engineer", "Writer"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    currentFilter: DiscoveryFilter,
    onApply: (DiscoveryFilter) -> Unit,
    onDismiss: () -> Unit
) {
    var ageRange by remember {
        mutableStateOf(currentFilter.minAge.toFloat()..currentFilter.maxAge.toFloat())
    }
    var selectedOccupation by remember { mutableStateOf(currentFilter.occupation) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            Text("Filter Profiles", style = MaterialTheme.typography.titleLarge)

            Text(
                "Age range: ${ageRange.start.toInt()} - ${ageRange.endInclusive.toInt()}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp)
            )
            RangeSlider(
                value = ageRange,
                onValueChange = { ageRange = it },
                valueRange = 18f..90f,
                steps = 71
            )

            Text(
                "Occupation",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedOccupation == null,
                        onClick = { selectedOccupation = null },
                        label = { Text("Any") }
                    )
                }
                items(OCCUPATIONS) { occupation ->
                    FilterChip(
                        selected = selectedOccupation == occupation,
                        onClick = { selectedOccupation = occupation },
                        label = { Text(occupation) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = {
                    ageRange = 18f..90f
                    selectedOccupation = null
                }) { Text("Reset") }
                Button(onClick = {
                    onApply(
                        DiscoveryFilter(
                            minAge = ageRange.start.toInt(),
                            maxAge = ageRange.endInclusive.toInt(),
                            occupation = selectedOccupation
                        )
                    )
                    onDismiss()
                }) { Text("Apply") }
            }
        }
    }
}
