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
enum class TypeActivity(@StringRes val labelRes: Int) {
    MUSCILATION(R.string.type_musculation),
    COURSE(R.string.type_course),
    VELO(R.string.type_velo),
    NATATION(R.string.type_natation)
}
