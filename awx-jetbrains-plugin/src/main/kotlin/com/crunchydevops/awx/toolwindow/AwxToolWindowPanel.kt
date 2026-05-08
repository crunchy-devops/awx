package com.crunchydevops.awx.toolwindow

import com.crunchydevops.awx.api.AwxApiClient
import com.crunchydevops.awx.config.AwxSettingsState
import com.crunchydevops.awx.icons.AwxIcons
import com.crunchydevops.awx.model.*
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.treeStructure.Tree
import java.awt.BorderLayout
import javax.swing.*
import javax.swing.tree.DefaultMutableTreeNode
import javax.swing.tree.DefaultTreeModel

class AwxToolWindowPanel(private val project: Project) {

    private val tree: Tree
    private val rootNode = DefaultMutableTreeNode("AWX")
    private val treeModel = DefaultTreeModel(rootNode)
    private val statusLabel = JLabel("Not connected")
    private val apiClient = AwxApiClient()

    private val jobsNode = DefaultMutableTreeNode("Jobs")
    private val templatesNode = DefaultMutableTreeNode("Job Templates")
    private val workflowTemplatesNode = DefaultMutableTreeNode("Workflow Templates")
    private val inventoriesNode = DefaultMutableTreeNode("Inventories")
    private val credentialsNode = DefaultMutableTreeNode("Credentials")
    private val projectsNode = DefaultMutableTreeNode("Projects")

    init {
        rootNode.add(jobsNode)
        rootNode.add(templatesNode)
        rootNode.add(workflowTemplatesNode)
        rootNode.add(inventoriesNode)
        rootNode.add(credentialsNode)
        rootNode.add(projectsNode)

        tree = Tree(treeModel)
        tree.isRootVisible = true
        tree.showsRootHandles = true

        tree.addMouseListener(object : java.awt.event.MouseAdapter() {
            override fun mouseClicked(e: java.awt.event.MouseEvent) {
                if (e.clickCount == 2) {
                    val node = tree.lastSelectedPathComponent as? DefaultMutableTreeNode ?: return
                    handleDoubleClick(node)
                }
            }
        })
    }

    fun getContent(): JComponent {
        val panel = JPanel(BorderLayout())

        val toolbar = JPanel(BorderLayout())
        val refreshButton = JButton("Refresh")
        refreshButton.addActionListener { refreshAll() }
        val connectButton = JButton("Connect")
        connectButton.addActionListener { testAndRefresh() }

        val buttonPanel = JPanel()
        buttonPanel.add(connectButton)
        buttonPanel.add(refreshButton)
        toolbar.add(buttonPanel, BorderLayout.WEST)
        toolbar.add(statusLabel, BorderLayout.EAST)

        panel.add(toolbar, BorderLayout.NORTH)
        panel.add(JBScrollPane(tree), BorderLayout.CENTER)

        return panel
    }

    private fun testAndRefresh() {
        val settings = AwxSettingsState.getInstance().state
        if (settings.awxUrl.isEmpty() || settings.token.isEmpty()) {
            statusLabel.text = "Configure AWX URL and token in Settings > Tools > AWX Manager"
            return
        }

        statusLabel.text = "Connecting..."
        ApplicationManager.getApplication().executeOnPooledThread {
            try {
                val connected = apiClient.testConnection()
                SwingUtilities.invokeLater {
                    if (connected) {
                        statusLabel.text = "Connected to ${settings.awxUrl}"
                        refreshAll()
                    } else {
                        statusLabel.text = "Connection failed"
                    }
                }
            } catch (e: Exception) {
                SwingUtilities.invokeLater {
                    statusLabel.text = "Error: ${e.message}"
                }
            }
        }
    }

    private fun refreshAll() {
        statusLabel.text = "Loading..."
        ApplicationManager.getApplication().executeOnPooledThread {
            try {
                val jobs = apiClient.listJobs(15)
                val templates = apiClient.listJobTemplates()
                val workflows = apiClient.listWorkflowJobTemplates()
                val inventories = apiClient.listInventories()
                val credentials = apiClient.listCredentials()
                val projects = apiClient.listProjects()

                SwingUtilities.invokeLater {
                    refreshNode(jobsNode, jobs.results) { job ->
                        "[${job.status}] ${job.name} (#${job.id})"
                    }
                    refreshNode(templatesNode, templates.results) { t ->
                        "${t.name} (${t.playbook ?: "N/A"})"
                    }
                    refreshNode(workflowTemplatesNode, workflows.results) { w ->
                        w.name
                    }
                    refreshNode(inventoriesNode, inventories.results) { inv ->
                        "${inv.name} (${inv.totalHosts ?: 0} hosts)"
                    }
                    refreshNode(credentialsNode, credentials.results) { cred ->
                        cred.name
                    }
                    refreshNode(projectsNode, projects.results) { p ->
                        "${p.name} [${p.status ?: "unknown"}]"
                    }

                    treeModel.reload()
                    tree.expandRow(0)
                    statusLabel.text = "Loaded: ${jobs.count} jobs, ${templates.count} templates, ${inventories.count} inventories"
                }
            } catch (e: Exception) {
                SwingUtilities.invokeLater {
                    statusLabel.text = "Error: ${e.message}"
                }
            }
        }
    }

    private fun <T> refreshNode(
        parentNode: DefaultMutableTreeNode,
        items: List<T>,
        labelFn: (T) -> String
    ) {
        parentNode.removeAllChildren()
        for (item in items) {
            parentNode.add(DefaultMutableTreeNode(AwxTreeItem(labelFn(item), item)))
        }
    }

    private fun handleDoubleClick(node: DefaultMutableTreeNode) {
        val userObject = node.userObject
        if (userObject is AwxTreeItem<*>) {
            when (val item = userObject.data) {
                is AwxJob -> showJobDetails(item)
                is AwxJobTemplate -> showTemplateDetails(item)
                is AwxInventory -> showInventoryDetails(item)
                is AwxCredential -> showCredentialDetails(item)
            }
        }
    }

    private fun showJobDetails(job: AwxJob) {
        val message = buildString {
            appendLine("Job #${job.id}: ${job.name}")
            appendLine("Status: ${job.status}")
            appendLine("Started: ${job.started ?: "N/A"}")
            appendLine("Finished: ${job.finished ?: "N/A"}")
            appendLine("Elapsed: ${job.elapsed ?: 0.0}s")
        }
        JOptionPane.showMessageDialog(null, message, "Job Details", JOptionPane.INFORMATION_MESSAGE)
    }

    private fun showTemplateDetails(template: AwxJobTemplate) {
        val message = buildString {
            appendLine("Template: ${template.name}")
            appendLine("Description: ${template.description ?: "N/A"}")
            appendLine("Playbook: ${template.playbook ?: "N/A"}")
            appendLine("Job Type: ${template.jobType ?: "N/A"}")
            appendLine("Last Run: ${template.lastJobRun ?: "Never"}")
        }
        val result = JOptionPane.showOptionDialog(
            null, message, "Job Template Details",
            JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE,
            null, arrayOf("Launch", "Close"), "Close"
        )
        if (result == JOptionPane.YES_OPTION) {
            launchTemplate(template.id)
        }
    }

    private fun showInventoryDetails(inventory: AwxInventory) {
        ApplicationManager.getApplication().executeOnPooledThread {
            try {
                val hosts = apiClient.listInventoryHosts(inventory.id)
                val groups = apiClient.listInventoryGroups(inventory.id)
                SwingUtilities.invokeLater {
                    val message = buildString {
                        appendLine("Inventory: ${inventory.name}")
                        appendLine("Description: ${inventory.description ?: "N/A"}")
                        appendLine("Total Hosts: ${inventory.totalHosts ?: 0}")
                        appendLine("Total Groups: ${inventory.totalGroups ?: 0}")
                        appendLine()
                        appendLine("--- Hosts ---")
                        hosts.results.forEach { h -> appendLine("  ${h.name} (enabled=${h.enabled})") }
                        appendLine()
                        appendLine("--- Groups ---")
                        groups.results.forEach { g -> appendLine("  ${g.name} (${g.totalHosts ?: 0} hosts)") }
                    }
                    JOptionPane.showMessageDialog(null, message, "Inventory Details", JOptionPane.INFORMATION_MESSAGE)
                }
            } catch (e: Exception) {
                SwingUtilities.invokeLater {
                    JOptionPane.showMessageDialog(null, "Error: ${e.message}", "Error", JOptionPane.ERROR_MESSAGE)
                }
            }
        }
    }

    private fun showCredentialDetails(credential: AwxCredential) {
        val message = buildString {
            appendLine("Credential: ${credential.name}")
            appendLine("Description: ${credential.description ?: "N/A"}")
            appendLine("Type ID: ${credential.credentialType}")
            appendLine("Organization: ${credential.organization ?: "N/A"}")
        }
        JOptionPane.showMessageDialog(null, message, "Credential Details", JOptionPane.INFORMATION_MESSAGE)
    }

    private fun launchTemplate(templateId: Long) {
        ApplicationManager.getApplication().executeOnPooledThread {
            try {
                val response = apiClient.launchJobTemplate(templateId)
                SwingUtilities.invokeLater {
                    val jobId = response.job ?: response.id
                    JOptionPane.showMessageDialog(
                        null,
                        "Job launched successfully! Job ID: $jobId",
                        "Launch Successful",
                        JOptionPane.INFORMATION_MESSAGE
                    )
                    refreshAll()
                }
            } catch (e: Exception) {
                SwingUtilities.invokeLater {
                    JOptionPane.showMessageDialog(
                        null,
                        "Failed to launch: ${e.message}",
                        "Launch Error",
                        JOptionPane.ERROR_MESSAGE
                    )
                }
            }
        }
    }
}

data class AwxTreeItem<T>(val label: String, val data: T) {
    override fun toString(): String = label
}
