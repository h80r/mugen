package eu.kanade.presentation.browse.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AuroraCheckboxItem
import eu.kanade.presentation.components.AuroraGlassSheet
import eu.kanade.presentation.theme.AuroraTheme
import eu.kanade.tachiyomi.util.system.LocaleHelper
import kotlinx.collections.immutable.ImmutableSet
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageFilterChip(
    languageFilter: ImmutableSet<String>,
    availableLanguages: ImmutableSet<String>,
    onChangeLanguageFilter: (Set<String>) -> Unit,
) {
    var showSheet by remember { mutableStateOf(false) }

    FilterChip(
        selected = languageFilter.isNotEmpty(),
        onClick = { showSheet = true },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Language,
                contentDescription = null,
                modifier = Modifier.size(FilterChipDefaults.IconSize),
            )
        },
        label = {
            Text(
                text = if (languageFilter.isEmpty()) {
                    stringResource(MR.strings.all_languages)
                } else {
                    languageFilter.joinToString(", ") { LocaleHelper.getLocalizedDisplayName(it) }
                },
            )
        },
    )

    if (showSheet) {
        val colors = AuroraTheme.colors

        AuroraGlassSheet(
            onDismissRequest = { showSheet = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                availableLanguages.sorted().forEach { language ->
                    AuroraCheckboxItem(
                        label = LocaleHelper.getLocalizedDisplayName(language),
                        checked = language in languageFilter,
                        onClick = {
                            onChangeLanguageFilter(
                                if (language in languageFilter) {
                                    languageFilter - language
                                } else {
                                    languageFilter + language
                                },
                            )
                        },
                    )
                }
                Button(
                    // BFEED-27: "Select all" used to write an EXPLICIT set of all currently
                    // available languages - sources in languages discovered later (new
                    // extensions) stayed filtered out forever. An EMPTY set IS the "all
                    // languages" semantics in the search screen models, so select-all = clear.
                    onClick = { onChangeLanguageFilter(emptySet()) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                ) {
                    Text(text = stringResource(MR.strings.action_select_all))
                }
                Button(
                    onClick = { onChangeLanguageFilter(emptySet()) },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                ) {
                    Text(text = stringResource(MR.strings.action_clear))
                }
            }
        }
    }
}
