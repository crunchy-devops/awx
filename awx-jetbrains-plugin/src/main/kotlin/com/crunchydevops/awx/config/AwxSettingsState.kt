package com.crunchydevops.awx.config

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@State(
    name = "com.crunchydevops.awx.config.AwxSettingsState",
    storages = [Storage("AwxManagerPlugin.xml")]
)
class AwxSettingsState : PersistentStateComponent<AwxSettingsState.State> {

    data class State(
        var awxUrl: String = "",
        var token: String = "",
        var verifySsl: Boolean = true,
        var connectionTimeout: Int = 30,
        var grafanaUrl: String = "",
        var grafanaApiKey: String = ""
    )

    private var myState = State()

    override fun getState(): State = myState

    override fun loadState(state: State) {
        myState = state
    }

    companion object {
        fun getInstance(): AwxSettingsState {
            return ApplicationManager.getApplication().getService(AwxSettingsState::class.java)
        }
    }
}
