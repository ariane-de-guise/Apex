package cstjean.mobile2.mobile2_tp1.data

import androidx.annotation.StringRes
import cstjean.mobile2.mobile2_tp1.R
import kotlinx.serialization.Serializable

/**
 * Types d'activités pouvant être associés à une séance.
 *
 * @property labelRes Ressource du nom du type affiché dans l'interface (traduit selon la langue).
 */
@Serializable
enum class TypeActivity(@param:StringRes val labelRes: Int) {
    MUSCILATION(R.string.type_strength_training),
    COURSE(R.string.type_running),
    VELO(R.string.type_cycling),
    NATATION(R.string.type_swimming)
}
