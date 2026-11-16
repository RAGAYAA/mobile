package com.lutfialvarop.ragaya.ui.explore

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.lutfialvarop.ragaya.ui.component.OutfitCard

@Composable
fun ExploreContent(
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        item {
            HeaderSection()
            Spacer(modifier = Modifier.height(16.dp))
        }
        item {
            FilterSection()
            Spacer(modifier = Modifier.height(24.dp))
        }
        item {
            OutfitCard(
                lookNumber = "LOOK 01",
                categoryText = "Smart & Casual",
                categoryColor = MaterialTheme.colorScheme.tertiary,
                additionalInfo = "• 4 items",
                title = "Warm Casual College",
                onSaveClick = { /* TODO */ }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        item {
            OutfitCard(
                lookNumber = "LOOK 02",
                categoryText = "Casual Hangout",
                categoryColor = MaterialTheme.colorScheme.secondary,
                additionalInfo = "• Bold Character",
                title = "Indie Rock Coffee Hangout",
                onSaveClick = { /* TODO */ }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        item {
            OutfitCard(
                lookNumber = "LOOK 03",
                categoryText = "Night Stage",
                categoryColor = MaterialTheme.colorScheme.primary,
                additionalInfo = "• Modern Utility",
                title = "Midnight Concert Vibe",
                onSaveClick = { /* TODO */ }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun HeaderSection() {
    Column {
        Text(
            text = "✦ THIS WEEK'S CURATION",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Find Inspiration",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 28.sp,
            fontWeight = FontWeight.Light
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Browse curated looks and adapt them\neffortlessly to your personal wardrobe.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
    }
}

@Composable
fun FilterSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = "Filter",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Style Category: All",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Dropdown",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Text(
            text = "3 Looks",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}