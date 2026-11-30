package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Barre de recherche d'exercices dans le catalogue MoveBase : champ de
 * mot-clé, indicateur de chargement, message d'erreur et liste des
 * résultats cliquables.
 *
 * @param query Mot-clé saisi.
 * @param isSearching Indique si une requête est en cours.
 * @param error Message d'erreur à afficher, le cas échéant.
 * @param results Exercices trouvés.
 * @param onQueryChange Action à exécuter lorsque le mot-clé change.
 * @param onSearchClick Action à exécuter pour lancer la recherche.
 * @param onExerciseSelected Action à exécuter lors de la sélection d'un exercice.
 * @param modifier Modificateur appliqué à la barre.
 */
@Composable
fun ExerciseSearchBar(
    query: String,
    isSearching: Boolean,
    error: String?,
    results: List<Exercise>,
    onQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onExerciseSelected: (Exercise) -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val search = {
        keyboardController?.hide()
        onSearchClick()
    }

    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text(stringResource(R.string.txt_search_exercise)) },
            trailingIcon = {
                if (isSearching) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(24.dp)
                            .padding(end = 4.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    IconButton(onClick = search, enabled = query.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.txt_search_content_description)
                        )
                    }
                }
            },
            singleLine = true,
            // Touche « Rechercher » du clavier
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { search() }),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        results.forEach { exercise ->
            // Nom de l'exercice et première consigne (dans la langue de l'application)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExerciseSelected(exercise) }
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    text = exercise.title,
                    style = MaterialTheme.typography.bodyLarge
                )
                ExerciseDescription(exercise)
            }
            HorizontalDivider()
        }
    }
}

@Preview
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun ExerciseSearchBarPreview() {
    Mobile2TP1Theme {
        ExerciseSearchBar(
            query = "squat",
            isSearching = false,
            error = null,
            results = listOf(
                Exercise(title = "Squat à la barre", moveBaseId = "0043"),
                Exercise(title = "Squat avant", moveBaseId = "0042"),
            ),
            onQueryChange = {},
            onSearchClick = {},
            onExerciseSelected = {}
        )
    }
}
