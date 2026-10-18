package cstjean.mobile2.mobile2_tp1

import android.app.Application
import cstjean.mobile2.mobile2_tp1.database.SessionDatabase
import cstjean.mobile2.mobile2_tp1.repository.RoomSessionRepository
import kotlin.getValue

class Mobile2TP1Application: Application() {
    val database by lazy { SessionDatabase.getInstance(this) }
    val repository by lazy { RoomSessionRepository(database.sessionDao()) }
}