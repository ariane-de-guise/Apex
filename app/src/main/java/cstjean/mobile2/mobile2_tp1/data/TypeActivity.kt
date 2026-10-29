package cstjean.mobile2.mobile2_tp1.data

import kotlinx.serialization.Serializable

/**
 * Types d'activités pouvant être associés à une séance.
 *
 * @property display Nom français du type affiché dans l'interface.
 */
@Serializable
enum class TypeActivity (val display: String) {
    MUSCILATION("Musculation"),
    COURSE("Course"),
    VELO("Vélo"),
    NATATION("Natation")
}