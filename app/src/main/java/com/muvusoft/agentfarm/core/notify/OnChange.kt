package com.muvusoft.agentfarm.core.notify

/**
 * Says yes to a value unlike the last one it took, or when asked [again]. The link's status notification is posted
 * through it: Android drops a package's notification updates past about five a second, and a status posted again on
 * every frame of the farm spent that budget, so a question's reminder or a turn's update could be dropped unseen.
 * A quiet minute posts it [again] once: an update Android dropped is not left standing.
 */
class OnChange<T> {
    private var last: Any? = NONE

    @Synchronized
    fun take(value: T, again: Boolean = false): Boolean {
        if (value == last && !again) return false
        last = value
        return true
    }

    private companion object {
        val NONE = Any()
    }
}
