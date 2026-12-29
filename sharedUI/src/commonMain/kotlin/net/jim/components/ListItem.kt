package net.jim.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import net.jim.theme.current

@Composable
fun ListItem(
    contentAlignment: Alignment = Alignment.TopStart,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth()
            .padding(MaterialTheme.current.spacing.sm)
            .border(
                width = MaterialTheme.current.sizes.borderWidth,
                color = MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.current.extraShapes.compact
            ).then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(MaterialTheme.current.spacing.sm),
            contentAlignment = contentAlignment
        ) {
            content()
        }
    }
}