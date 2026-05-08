package com.crunchydevops.awx.actions

import com.crunchydevops.awx.api.AwxApiClient
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.Messages
import javax.swing.SwingUtilities

class ListJobsAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        ApplicationManager.getApplication().executeOnPooledThread {
            try {
                val client = AwxApiClient()
                val jobs = client.listJobs(25)
                val message = buildString {
                    appendLine("Recent Jobs (${jobs.count} total):")
                    appendLine("─".repeat(60))
                    jobs.results.forEach { job ->
                        appendLine("#${job.id} | ${job.status.uppercase().padEnd(12)} | ${job.name}")
                    }
                }
                SwingUtilities.invokeLater {
                    Messages.showInfoMessage(e.project, message, "AWX Jobs")
                }
            } catch (ex: Exception) {
                SwingUtilities.invokeLater {
                    Messages.showErrorDialog(e.project, "Failed to list jobs: ${ex.message}", "AWX Error")
                }
            }
        }
    }
}
