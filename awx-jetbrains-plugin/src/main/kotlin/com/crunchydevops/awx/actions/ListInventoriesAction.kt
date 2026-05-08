package com.crunchydevops.awx.actions

import com.crunchydevops.awx.api.AwxApiClient
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.Messages
import javax.swing.SwingUtilities

class ListInventoriesAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        ApplicationManager.getApplication().executeOnPooledThread {
            try {
                val client = AwxApiClient()
                val inventories = client.listInventories()
                val message = buildString {
                    appendLine("Inventories (${inventories.count} total):")
                    appendLine("─".repeat(60))
                    inventories.results.forEach { inv ->
                        appendLine("#${inv.id} | ${inv.name}")
                        appendLine("       Hosts: ${inv.totalHosts ?: 0} | Groups: ${inv.totalGroups ?: 0}")
                        appendLine("       Failures: ${inv.hostsWithActiveFailures ?: 0}")
                        appendLine()
                    }
                }
                SwingUtilities.invokeLater {
                    Messages.showInfoMessage(e.project, message, "AWX Inventories")
                }
            } catch (ex: Exception) {
                SwingUtilities.invokeLater {
                    Messages.showErrorDialog(e.project, "Failed to list inventories: ${ex.message}", "AWX Error")
                }
            }
        }
    }
}
