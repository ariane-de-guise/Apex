package cstjean.mobile2.mobile2_tp1.database

import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.database.entity.SessionEntity

fun SessionEntity.toModel(): Session {
    return Session(
        id = this.id,
        training = this.training,
        completed = this.completed,
        isFavorite = this.isFavorite
    )
}

fun Session.toEntity(): SessionEntity {
    return SessionEntity(
        id = this.id,
        training = this.training,
        completed = this.completed,
        isFavorite = this.isFavorite
    )
}
