package cstjean.mobile2.mobile2_tp1.util

import android.os.SystemClock
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object LockManager : DefaultLifecycleObserver {
    private var nbMillisecondsBackground = 0L
    private val _locked = MutableStateFlow(true)
    val locked: StateFlow<Boolean> = _locked
    override fun onStop(owner: LifecycleOwner) {
        nbMillisecondsBackground = SystemClock.elapsedRealtime()
    }
    override fun onStart(owner: LifecycleOwner) {
        if (nbMillisecondsBackground > 0L
            && (SystemClock.elapsedRealtime() - nbMillisecondsBackground > 30_000L)) {
            _locked.value = true
        }
    }
    fun unlock() {
        _locked.value = false
    }
    fun lock() {
        _locked.value = true
    }
}
