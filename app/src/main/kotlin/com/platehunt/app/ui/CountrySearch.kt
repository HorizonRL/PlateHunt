package com.platehunt.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.platehunt.app.data.Countries
import com.platehunt.app.data.Country
import com.platehunt.app.ui.components.PlateBadge
import com.platehunt.app.ui.theme.LocalGlass

@Composable
fun GlassTextField(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
  leadingSearch: Boolean = false,
  capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
  onDone: (() -> Unit)? = null,
) {
  val glass = LocalGlass.current
  val shape = RoundedCornerShape(18.dp)
  TextField(
    value = value,
    onValueChange = onValueChange,
    placeholder = { Text(placeholder) },
    singleLine = true,
    leadingIcon = if (leadingSearch) ({ Icon(Icons.Rounded.Search, null) }) else null,
    trailingIcon = if (value.isNotEmpty()) ({
      IconButton(onClick = { onValueChange("") }) { Icon(Icons.Rounded.Close, "Clear") }
    }) else null,
    keyboardOptions = KeyboardOptions(capitalization = capitalization, imeAction = ImeAction.Done),
    keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
    shape = shape,
    colors = TextFieldDefaults.colors(
      focusedContainerColor = glass.card,
      unfocusedContainerColor = glass.card,
      focusedIndicatorColor = Color.Transparent,
      unfocusedIndicatorColor = Color.Transparent,
    ),
    modifier = modifier.fillMaxWidth().border(1.dp, glass.cardBorder, shape),
  )
}

@Composable
fun CountryRow(
  country: Country,
  modifier: Modifier = Modifier,
  trailing: String? = null,
  checked: Boolean = false,
  onClick: () -> Unit,
) {
  Row(
    modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    PlateBadge(country.code, country.flag, height = 36.dp)
    Spacer(Modifier.width(14.dp))
    Text(country.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
    trailing?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    if (checked) Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(start = 8.dp))
  }
}

/** Autocomplete by plate code ("D", "NL") or by name ("germ", "Holland"). */
@Composable
fun CountrySuggestions(
  query: String,
  onPick: (Country) -> Unit,
  modifier: Modifier = Modifier,
  found: Set<String> = emptySet(),
  trailing: (Country) -> String? = { null },
) {
  val results = Countries.search(query)
  if (query.isBlank()) return
  val glass = LocalGlass.current
  Column(
    modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(glass.card)
      .border(1.dp, glass.cardBorder, RoundedCornerShape(20.dp)).padding(6.dp),
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    if (results.isEmpty()) {
      Text(
        "No country matches “$query”", modifier = Modifier.padding(14.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    results.forEach { c ->
      CountryRow(c, trailing = trailing(c), checked = c.code in found) { onPick(c) }
    }
  }
  Spacer(Modifier.height(4.dp))
}
