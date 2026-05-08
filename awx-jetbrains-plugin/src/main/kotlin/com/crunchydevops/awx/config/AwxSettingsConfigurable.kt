package com.crunchydevops.awx.config

import com.intellij.openapi.options.Configurable
import javax.swing.*
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.Insets

class AwxSettingsConfigurable : Configurable {

    private var panel: JPanel? = null
    private var awxUrlField: JTextField? = null
    private var tokenField: JPasswordField? = null
    private var verifySslCheckbox: JCheckBox? = null
    private var timeoutField: JSpinner? = null
    private var grafanaUrlField: JTextField? = null
    private var grafanaApiKeyField: JPasswordField? = null

    override fun getDisplayName(): String = "AWX Manager"

    override fun createComponent(): JComponent {
        panel = JPanel(GridBagLayout())
        val gbc = GridBagConstraints().apply {
            fill = GridBagConstraints.HORIZONTAL
            insets = Insets(5, 5, 5, 5)
            anchor = GridBagConstraints.WEST
        }

        var row = 0

        // Section: AWX Connection
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2
        panel!!.add(JLabel("<html><b>AWX Connection</b></html>"), gbc)
        gbc.gridwidth = 1
        row++

        // AWX URL
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0
        panel!!.add(JLabel("AWX URL:"), gbc)
        awxUrlField = JTextField(30)
        gbc.gridx = 1; gbc.weightx = 1.0
        panel!!.add(awxUrlField, gbc)
        row++

        // Token
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0
        panel!!.add(JLabel("API Token:"), gbc)
        tokenField = JPasswordField(30)
        gbc.gridx = 1; gbc.weightx = 1.0
        panel!!.add(tokenField, gbc)
        row++

        // Verify SSL
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0
        panel!!.add(JLabel("Verify SSL:"), gbc)
        verifySslCheckbox = JCheckBox("", true)
        gbc.gridx = 1; gbc.weightx = 1.0
        panel!!.add(verifySslCheckbox, gbc)
        row++

        // Timeout
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0
        panel!!.add(JLabel("Timeout (sec):"), gbc)
        timeoutField = JSpinner(SpinnerNumberModel(30, 5, 300, 5))
        gbc.gridx = 1; gbc.weightx = 1.0
        panel!!.add(timeoutField, gbc)
        row++

        // Separator
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2
        panel!!.add(JSeparator(), gbc)
        gbc.gridwidth = 1
        row++

        // Section: Grafana
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2
        panel!!.add(JLabel("<html><b>Grafana Monitoring</b></html>"), gbc)
        gbc.gridwidth = 1
        row++

        // Grafana URL
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0
        panel!!.add(JLabel("Grafana URL:"), gbc)
        grafanaUrlField = JTextField(30)
        gbc.gridx = 1; gbc.weightx = 1.0
        panel!!.add(grafanaUrlField, gbc)
        row++

        // Grafana API Key
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0
        panel!!.add(JLabel("Grafana API Key:"), gbc)
        grafanaApiKeyField = JPasswordField(30)
        gbc.gridx = 1; gbc.weightx = 1.0
        panel!!.add(grafanaApiKeyField, gbc)
        row++

        // Filler
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; gbc.weighty = 1.0
        panel!!.add(JPanel(), gbc)

        // Load current settings
        reset()

        return panel!!
    }

    override fun isModified(): Boolean {
        val settings = AwxSettingsState.getInstance().state
        return awxUrlField?.text != settings.awxUrl ||
                String(tokenField?.password ?: charArrayOf()) != settings.token ||
                verifySslCheckbox?.isSelected != settings.verifySsl ||
                (timeoutField?.value as? Int) != settings.connectionTimeout ||
                grafanaUrlField?.text != settings.grafanaUrl ||
                String(grafanaApiKeyField?.password ?: charArrayOf()) != settings.grafanaApiKey
    }

    override fun apply() {
        val settings = AwxSettingsState.getInstance()
        settings.loadState(
            AwxSettingsState.State(
                awxUrl = awxUrlField?.text?.trimEnd('/') ?: "",
                token = String(tokenField?.password ?: charArrayOf()),
                verifySsl = verifySslCheckbox?.isSelected ?: true,
                connectionTimeout = (timeoutField?.value as? Int) ?: 30,
                grafanaUrl = grafanaUrlField?.text?.trimEnd('/') ?: "",
                grafanaApiKey = String(grafanaApiKeyField?.password ?: charArrayOf())
            )
        )
    }

    override fun reset() {
        val settings = AwxSettingsState.getInstance().state
        awxUrlField?.text = settings.awxUrl
        tokenField?.text = settings.token
        verifySslCheckbox?.isSelected = settings.verifySsl
        timeoutField?.value = settings.connectionTimeout
        grafanaUrlField?.text = settings.grafanaUrl
        grafanaApiKeyField?.text = settings.grafanaApiKey
    }

    override fun disposeUIResources() {
        panel = null
    }
}
