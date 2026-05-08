package com.crunchydevops.awx.actions

import com.crunchydevops.awx.api.AwxApiClient
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.Messages
import javax.swing.SwingUtilities

class ListCredentialsAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        ApplicationManager.getApplication().executeOnPooledThread {
            try {
                val client = AwxApiClient()
                val credentials = client.listCredentials()
                val message = buildString {
                    appendLine("Credentials (${credentials.count} total):")
                    appendLine("─".repeat(60))
                    credentials.results.forEach { cred ->
                        appendLine("#${cred.id} | ${cred.name}")
                        appendLine("       Type ID: ${cred.credentialType}")
                        appendLine("       Description: ${cred.description ?: "N/A"}")
                        appendLine()
                    }
                }
                SwingUtilities.invokeLater {
                    Messages.showInfoMessage(e.project, message, "AWX Credentials")
                }
            } catch (ex: Exception) {
                SwingUtilities.invokeLater {
                    Messages.showErrorDialog(e.project, "Failed to list credentials: ${ex.message}", "AWX Error")
                }
            }
        }
    }
}
