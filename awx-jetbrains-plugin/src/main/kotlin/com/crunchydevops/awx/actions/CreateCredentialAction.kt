package com.crunchydevops.awx.actions

import com.crunchydevops.awx.api.AwxApiClient
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.Messages
import javax.swing.SwingUtilities

class CreateCredentialAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        ApplicationManager.getApplication().executeOnPooledThread {
            try {
                val client = AwxApiClient()
                val credTypes = client.listCredentialTypes()

                val typeNames = credTypes.results.map { "${it.name} (#${it.id})" }.toTypedArray()
                if (typeNames.isEmpty()) {
                    SwingUtilities.invokeLater {
                        Messages.showInfoMessage(e.project, "No credential types found.", "AWX")
                    }
                    return@executeOnPooledThread
                }

                SwingUtilities.invokeLater {
                    val name = Messages.showInputDialog(
                        e.project,
                        "Credential name:",
                        "Create Credential",
                        Messages.getQuestionIcon()
                    )
                    if (name.isNullOrBlank()) return@invokeLater

                    val selectedType = Messages.showEditableChooseDialog(
                        "Select credential type:",
                        "Credential Type",
                        Messages.getQuestionIcon(),
                        typeNames,
                        typeNames[0],
                        null
                    )
                    if (selectedType == null) return@invokeLater

                    val credType = credTypes.results.find { "${it.name} (#${it.id})" == selectedType }
                        ?: return@invokeLater

                    val inputs = mutableMapOf<String, Any>()
                    credType.inputs?.fields?.forEach { field ->
                        val value = if (field.secret == true) {
                            Messages.showPasswordDialog(
                                "${field.label}:",
                                "Credential Input"
                            )
                        } else {
                            Messages.showInputDialog(
                                e.project,
                                "${field.label}:",
                                "Credential Input",
                                Messages.getQuestionIcon()
                            )
                        }
                        if (!value.isNullOrEmpty()) {
                            inputs[field.id] = value
                        }
                    }

                    ApplicationManager.getApplication().executeOnPooledThread {
                        try {
                            val credential = client.createCredential(
                                name = name,
                                credentialType = credType.id,
                                organization = null,
                                inputs = inputs
                            )
                            SwingUtilities.invokeLater {
                                Messages.showInfoMessage(
                                    e.project,
                                    "Credential '${credential.name}' created (ID: ${credential.id})",
                                    "AWX Success"
                                )
                            }
                        } catch (ex: Exception) {
                            SwingUtilities.invokeLater {
                                Messages.showErrorDialog(
                                    e.project,
                                    "Failed to create credential: ${ex.message}",
                                    "AWX Error"
                                )
                            }
                        }
                    }
                }
            } catch (ex: Exception) {
                SwingUtilities.invokeLater {
                    Messages.showErrorDialog(e.project, "Failed to load credential types: ${ex.message}", "AWX Error")
                }
            }
        }
    }
}
