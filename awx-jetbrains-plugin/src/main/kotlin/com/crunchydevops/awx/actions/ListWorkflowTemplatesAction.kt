package com.crunchydevops.awx.actions

import com.crunchydevops.awx.api.AwxApiClient
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.Messages
import javax.swing.SwingUtilities

class ListWorkflowTemplatesAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        ApplicationManager.getApplication().executeOnPooledThread {
            try {
                val client = AwxApiClient()
                val workflows = client.listWorkflowJobTemplates()
                val message = buildString {
                    appendLine("Workflow Templates (${workflows.count} total):")
                    appendLine("─".repeat(60))
                    workflows.results.forEach { w ->
                        appendLine("#${w.id} | ${w.name}")
                        appendLine("       Description: ${w.description ?: "N/A"}")
                        appendLine("       Last Run: ${w.lastJobRun ?: "Never"}")
                        appendLine()
                    }
                }
                SwingUtilities.invokeLater {
                    Messages.showInfoMessage(e.project, message, "AWX Workflow Templates")
                }
            } catch (ex: Exception) {
                SwingUtilities.invokeLater {
                    Messages.showErrorDialog(e.project, "Failed to list workflow templates: ${ex.message}", "AWX Error")
                }
            }
        }
    }
}
