package com.crunchydevops.awx.actions

import com.crunchydevops.awx.api.AwxApiClient
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.Messages
import javax.swing.SwingUtilities

class LaunchJobAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        ApplicationManager.getApplication().executeOnPooledThread {
            try {
                val client = AwxApiClient()
                val templates = client.listJobTemplates()
                val templateNames = templates.results.map { "${it.name} (#${it.id})" }.toTypedArray()

                if (templateNames.isEmpty()) {
                    SwingUtilities.invokeLater {
                        Messages.showInfoMessage(e.project, "No job templates found.", "AWX")
                    }
                    return@executeOnPooledThread
                }

                SwingUtilities.invokeLater {
                    val selected = Messages.showEditableChooseDialog(
                        "Select a job template to launch:",
                        "Launch Job",
                        Messages.getQuestionIcon(),
                        templateNames,
                        templateNames[0],
                        null
                    )

                    if (selected != null) {
                        val selectedTemplate = templates.results.find { "${it.name} (#${it.id})" == selected }
                        if (selectedTemplate != null) {
                            var extraVars: String? = null
                            if (selectedTemplate.askVariablesOnLaunch == true) {
                                extraVars = Messages.showMultilineInputDialog(
                                    e.project,
                                    "Enter extra variables (YAML/JSON):",
                                    "Extra Variables",
                                    "",
                                    Messages.getQuestionIcon(),
                                    null
                                )
                            }

                            ApplicationManager.getApplication().executeOnPooledThread {
                                try {
                                    val response = client.launchJobTemplate(selectedTemplate.id, extraVars)
                                    val jobId = response.job ?: response.id
                                    SwingUtilities.invokeLater {
                                        Messages.showInfoMessage(
                                            e.project,
                                            "Job launched successfully!\nJob ID: $jobId",
                                            "AWX Launch"
                                        )
                                    }
                                } catch (ex: Exception) {
                                    SwingUtilities.invokeLater {
                                        Messages.showErrorDialog(
                                            e.project,
                                            "Failed to launch job: ${ex.message}",
                                            "AWX Error"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (ex: Exception) {
                SwingUtilities.invokeLater {
                    Messages.showErrorDialog(e.project, "Failed to list templates: ${ex.message}", "AWX Error")
                }
            }
        }
    }
}
