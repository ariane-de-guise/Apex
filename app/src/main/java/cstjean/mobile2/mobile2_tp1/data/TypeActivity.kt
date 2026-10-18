package cstjean.mobile2.mobile2_tp1.data

import kotlinx.serialization.Serializable

@Serializable
enum class TypeActivity (val display: String) {
    MUSCILATION("Musculation"),
    COURSE("Course"),
    VELO("Vélo"),
    NATATION("Natation")
}