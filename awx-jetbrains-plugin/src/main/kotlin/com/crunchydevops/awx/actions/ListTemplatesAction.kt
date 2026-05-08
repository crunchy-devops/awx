package com.crunchydevops.awx.actions

import com.crunchydevops.awx.api.AwxApiClient
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.Messages
import javax.swing.SwingUtilities

class ListTemplatesAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        ApplicationManager.getApplication().executeOnPooledThread {
            try {
                val client = AwxApiClient()
                val templates = client.listJobTemplates()
                val message = buildString {
                    appendLine("Job Templates (${templates.count} total):")
                    appendLine("─".repeat(60))
                    templates.results.forEach { t ->
                        appendLine("#${t.id} | ${t.name}")
                        appendLine("       Playbook: ${t.playbook ?: "N/A"}")
                        appendLine("       Last Run: ${t.lastJobRun ?: "Never"}")
                        appendLine()
                    }
                }
                SwingUtilities.invokeLater {
                    Messages.showInfoMessage(e.project, message, "AWX Job Templates")
                }
            } catch (ex: Exception) {
                SwingUtilities.invokeLater {
                    Messages.showErrorDialog(e.project, "Failed to list templates: ${ex.message}", "AWX Error")
                }
            }
        }
    }
}
